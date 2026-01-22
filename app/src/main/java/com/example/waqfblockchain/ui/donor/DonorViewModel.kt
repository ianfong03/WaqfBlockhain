package com.example.waqfblockchain.ui.donor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.blockchain.TransactionChain
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Donation
import com.example.waqfblockchain.data.model.DonationStatus
import com.example.waqfblockchain.data.model.PaymentMethod
import com.example.waqfblockchain.data.model.TransactionType
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.DonationRepository
import com.example.waqfblockchain.data.repository.UserRepository
import com.example.waqfblockchain.data.repository.WaqfAssetRepository
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "DonorViewModel"

data class DonorDashboardState(
    val currentUser: User? = null,
    val totalDonated: Double = 0.0,
    val donationCount: Int = 0,
    val recentDonations: List<Donation> = emptyList(),
    val featuredAssets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class DonorProjectsState(
    val assets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class DonorProjectDetailState(
    val asset: WaqfAsset? = null,
    val recentDonations: List<Donation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class MakeDonationState(
    val asset: WaqfAsset? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class DonorHistoryState(
    val donations: List<Donation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DonorViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val waqfAssetRepository: WaqfAssetRepository,
    private val donationRepository: DonationRepository,
    private val transactionChain: TransactionChain
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(DonorDashboardState())
    val dashboardState: StateFlow<DonorDashboardState> = _dashboardState.asStateFlow()

    private val _projectsState = MutableStateFlow(DonorProjectsState())
    val projectsState: StateFlow<DonorProjectsState> = _projectsState.asStateFlow()

    private val _projectDetailState = MutableStateFlow(DonorProjectDetailState())
    val projectDetailState: StateFlow<DonorProjectDetailState> = _projectDetailState.asStateFlow()

    private val _makeDonationState = MutableStateFlow(MakeDonationState())
    val makeDonationState: StateFlow<MakeDonationState> = _makeDonationState.asStateFlow()

    private val _historyState = MutableStateFlow(DonorHistoryState())
    val historyState: StateFlow<DonorHistoryState> = _historyState.asStateFlow()

    // Refresh trigger to force UI updates
    private val _refreshTrigger = MutableStateFlow(0)
    val refreshTrigger: StateFlow<Int> = _refreshTrigger.asStateFlow()

    private var currentUser: User? = null

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = authRepository.getCurrentUser()) {
                is Resource.Success -> {
                    currentUser = result.data
                    _dashboardState.value = _dashboardState.value.copy(currentUser = result.data)
                }
                else -> {}
            }
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = _dashboardState.value.copy(isLoading = true)
            val userId = currentUser?.id ?: authRepository.currentUserId ?: return@launch

            // Refresh current user data from Firebase to get updated totalDonated
            val userResult = authRepository.getCurrentUser()
            val user = (userResult as? Resource.Success)?.data
            if (user != null) {
                currentUser = user
            }

            val donationsResult = donationRepository.getDonationsByDonor(userId)
            val assetsResult = waqfAssetRepository.getActiveAssets()

            val donations = (donationsResult as? Resource.Success)?.data ?: emptyList()
            val confirmedDonations = donations.filter { it.status == DonationStatus.CONFIRMED }

            // Use totalDonated from user profile (stored in Firebase) if available,
            // otherwise calculate from donations
            val totalDonated = if ((currentUser?.totalDonated ?: 0.0) > 0) {
                currentUser?.totalDonated ?: 0.0
            } else {
                confirmedDonations.sumOf { it.amount }
            }

            val donationCount = if ((currentUser?.donationCount ?: 0) > 0) {
                currentUser?.donationCount ?: 0
            } else {
                confirmedDonations.size
            }

            _dashboardState.value = DonorDashboardState(
                currentUser = currentUser,
                totalDonated = totalDonated,
                donationCount = donationCount,
                recentDonations = donations.take(3),
                featuredAssets = (assetsResult as? Resource.Success)?.data?.take(3) ?: emptyList(),
                isLoading = false
            )
        }
    }

    fun loadProjects() {
        viewModelScope.launch {
            _projectsState.value = _projectsState.value.copy(isLoading = true)

            when (val result = waqfAssetRepository.getActiveAssets()) {
                is Resource.Success -> {
                    _projectsState.value = DonorProjectsState(assets = result.data)
                }
                is Resource.Error -> {
                    _projectsState.value = _projectsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadProjectDetail(assetId: String) {
        viewModelScope.launch {
            _projectDetailState.value = _projectDetailState.value.copy(isLoading = true)

            val assetResult = waqfAssetRepository.getAssetById(assetId)
            val donationsResult = donationRepository.getDonationsByAsset(assetId)

            _projectDetailState.value = DonorProjectDetailState(
                asset = (assetResult as? Resource.Success)?.data,
                recentDonations = (donationsResult as? Resource.Success)?.data
                    ?.filter { !it.isAnonymous }
                    ?.take(10) ?: emptyList(),
                isLoading = false
            )
        }
    }

    fun loadDonationData(assetId: String) {
        viewModelScope.launch {
            _makeDonationState.value = _makeDonationState.value.copy(isLoading = true)

            when (val result = waqfAssetRepository.getAssetById(assetId)) {
                is Resource.Success -> {
                    _makeDonationState.value = MakeDonationState(asset = result.data)
                }
                is Resource.Error -> {
                    _makeDonationState.value = _makeDonationState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun makeDonation(
        assetId: String,
        amount: Double,
        paymentMethod: PaymentMethod,
        isAnonymous: Boolean,
        message: String
    ) {
        viewModelScope.launch {
            _makeDonationState.value = _makeDonationState.value.copy(isLoading = true)
            val user = currentUser ?: return@launch
            val asset = _makeDonationState.value.asset ?: return@launch

            val donation = Donation(
                donorId = user.id,
                donorName = if (isAnonymous) "Anonymous" else user.displayName,
                waqfAssetId = assetId,
                waqfAssetName = asset.name,
                amount = amount,
                paymentMethod = paymentMethod,
                status = DonationStatus.CONFIRMED,
                isAnonymous = isAnonymous,
                message = message,
                confirmedAt = System.currentTimeMillis()
            )

            when (val result = donationRepository.createDonation(donation)) {
                is Resource.Success -> {
                    // Update asset donation total
                    waqfAssetRepository.updateDonationTotal(assetId, amount)

                    // Update donor's total donated in Firebase
                    userRepository.updateDonorTotalDonated(user.id, amount)

                    // Create blockchain transaction
                    val txResult = transactionChain.createTransaction(
                        transactionType = TransactionType.DONATION,
                        referenceId = result.data,
                        fromUserId = user.id,
                        fromUserName = if (isAnonymous) "Anonymous" else user.displayName,
                        toUserId = asset.trusteeId,
                        toUserName = asset.trusteeName,
                        amount = amount,
                        description = "Donation to ${asset.name}"
                    )

                    if (txResult is Resource.Success) {
                        donationRepository.updateDonationStatus(
                            donationId = result.data,
                            status = DonationStatus.CONFIRMED,
                            transactionId = txResult.data.id
                        )
                    }

                    // Reload dashboard data to reflect new donation
                    loadDashboard()
                    loadDonationHistory()
                    // Increment refresh trigger to notify UI
                    _refreshTrigger.value = _refreshTrigger.value + 1

                    _makeDonationState.value = MakeDonationState(isSuccess = true)
                }
                is Resource.Error -> {
                    _makeDonationState.value = _makeDonationState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadDonationHistory() {
        viewModelScope.launch {
            _historyState.value = _historyState.value.copy(isLoading = true, error = null)

            // Ensure we have the current user
            if (currentUser == null) {
                val userResult = authRepository.getCurrentUser()
                if (userResult is Resource.Success) {
                    currentUser = userResult.data
                }
            }

            val userId = currentUser?.id ?: authRepository.currentUserId
            if (userId == null) {
                _historyState.value = DonorHistoryState(
                    isLoading = false,
                    error = "Unable to get user ID. Please try again."
                )
                return@launch
            }

            when (val result = donationRepository.getDonationsByDonor(userId)) {
                is Resource.Success -> {
                    _historyState.value = DonorHistoryState(donations = result.data)
                }
                is Resource.Error -> {
                    _historyState.value = DonorHistoryState(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetDonationState() {
        _makeDonationState.value = MakeDonationState()
    }

    /**
     * Delete/cancel a pending donation.
     * Only PENDING donations can be deleted.
     */
    fun deleteDonation(donation: Donation, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            // Only allow deletion of pending donations
            if (donation.status != DonationStatus.PENDING) {
                onError("Only pending donations can be cancelled")
                return@launch
            }

            when (val result = donationRepository.deleteDonation(donation.id)) {
                is Resource.Success -> {
                    Log.d(TAG, "Donation deleted successfully: ${donation.id}")
                    // Reload data to reflect deletion
                    loadDashboard()
                    loadDonationHistory()
                    _refreshTrigger.value = _refreshTrigger.value + 1
                    onSuccess()
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to delete donation: ${result.message}")
                    onError(result.message ?: "Failed to cancel donation")
                }
                is Resource.Loading -> {}
            }
        }
    }
}
