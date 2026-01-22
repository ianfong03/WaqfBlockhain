package com.example.waqfblockchain.ui.trustee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.blockchain.TransactionChain
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.AssetType
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.data.model.BenefitRequest
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.DistributionStatus
import com.example.waqfblockchain.data.model.DistributionType
import com.example.waqfblockchain.data.model.RequestStatus
import com.example.waqfblockchain.data.model.TransactionType
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.BenefitRequestRepository
import com.example.waqfblockchain.data.repository.DistributionRepository
import com.example.waqfblockchain.data.repository.UserRepository
import com.example.waqfblockchain.data.repository.WaqfAssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "TrusteeViewModel"

data class TrusteeDashboardState(
    val currentUser: User? = null,
    val assets: List<WaqfAsset> = emptyList(),
    val recentDistributions: List<Distribution> = emptyList(),
    val totalAssets: Int = 0,
    val totalDistributed: Double = 0.0,
    val pendingRequests: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class TrusteeAssetsState(
    val assets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class TrusteeAssetDetailState(
    val asset: WaqfAsset? = null,
    val distributions: List<Distribution> = emptyList(),
    val pendingRequests: List<BenefitRequest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class TrusteeDistributionsState(
    val distributions: List<Distribution> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class CreateAssetState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class CreateDistributionState(
    val asset: WaqfAsset? = null,
    val beneficiaries: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class BenefitRequestsState(
    val requests: List<BenefitRequest> = emptyList(),
    val asset: WaqfAsset? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionSuccess: Boolean = false
)

data class DistributionDetailState(
    val distribution: Distribution? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class DeleteAssetState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TrusteeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val waqfAssetRepository: WaqfAssetRepository,
    private val distributionRepository: DistributionRepository,
    private val benefitRequestRepository: BenefitRequestRepository,
    private val transactionChain: TransactionChain
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(TrusteeDashboardState())
    val dashboardState: StateFlow<TrusteeDashboardState> = _dashboardState.asStateFlow()

    private val _assetsState = MutableStateFlow(TrusteeAssetsState())
    val assetsState: StateFlow<TrusteeAssetsState> = _assetsState.asStateFlow()

    private val _assetDetailState = MutableStateFlow(TrusteeAssetDetailState())
    val assetDetailState: StateFlow<TrusteeAssetDetailState> = _assetDetailState.asStateFlow()

    private val _distributionsState = MutableStateFlow(TrusteeDistributionsState())
    val distributionsState: StateFlow<TrusteeDistributionsState> = _distributionsState.asStateFlow()

    private val _createAssetState = MutableStateFlow(CreateAssetState())
    val createAssetState: StateFlow<CreateAssetState> = _createAssetState.asStateFlow()

    private val _createDistributionState = MutableStateFlow(CreateDistributionState())
    val createDistributionState: StateFlow<CreateDistributionState> = _createDistributionState.asStateFlow()

    private val _benefitRequestsState = MutableStateFlow(BenefitRequestsState())
    val benefitRequestsState: StateFlow<BenefitRequestsState> = _benefitRequestsState.asStateFlow()

    private val _distributionDetailState = MutableStateFlow(DistributionDetailState())
    val distributionDetailState: StateFlow<DistributionDetailState> = _distributionDetailState.asStateFlow()

    private val _deleteAssetState = MutableStateFlow(DeleteAssetState())
    val deleteAssetState: StateFlow<DeleteAssetState> = _deleteAssetState.asStateFlow()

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

            // Refresh current user data from Firebase to get updated totalDistributed
            val userResult = authRepository.getCurrentUser()
            val user = (userResult as? Resource.Success)?.data
            if (user != null) {
                currentUser = user
            }

            val assetsResult = waqfAssetRepository.getAssetsByTrustee(userId)
            val distributionsResult = distributionRepository.getDistributionsByTrustee(userId)

            val assets = (assetsResult as? Resource.Success)?.data ?: emptyList()
            val distributions = (distributionsResult as? Resource.Success)?.data ?: emptyList()

            var pendingRequests = 0
            assets.forEach { asset ->
                val requestsResult = benefitRequestRepository.getPendingRequestsByAsset(asset.id)
                pendingRequests += (requestsResult as? Resource.Success)?.data?.size ?: 0
            }

            // Use totalDistributed from user profile (stored in Firebase) if available,
            // otherwise calculate from distributions
            val totalDistributed = if ((currentUser?.totalDistributed ?: 0.0) > 0) {
                currentUser?.totalDistributed ?: 0.0
            } else {
                distributions.filter { it.status == DistributionStatus.COMPLETED }
                    .sumOf { it.amount }
            }

            _dashboardState.value = TrusteeDashboardState(
                currentUser = currentUser,
                assets = assets,
                recentDistributions = distributions.take(5),
                totalAssets = assets.size,
                totalDistributed = totalDistributed,
                pendingRequests = pendingRequests,
                isLoading = false
            )
        }
    }

    fun loadMyAssets() {
        viewModelScope.launch {
            _assetsState.value = _assetsState.value.copy(isLoading = true)
            val userId = currentUser?.id ?: authRepository.currentUserId ?: return@launch

            when (val result = waqfAssetRepository.getAssetsByTrustee(userId)) {
                is Resource.Success -> {
                    _assetsState.value = TrusteeAssetsState(assets = result.data)
                }
                is Resource.Error -> {
                    _assetsState.value = _assetsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadAssetDetail(assetId: String) {
        viewModelScope.launch {
            _assetDetailState.value = _assetDetailState.value.copy(isLoading = true)

            val assetResult = waqfAssetRepository.getAssetById(assetId)
            val distributionsResult = distributionRepository.getDistributionsByAsset(assetId)
            val requestsResult = benefitRequestRepository.getPendingRequestsByAsset(assetId)

            _assetDetailState.value = TrusteeAssetDetailState(
                asset = (assetResult as? Resource.Success)?.data,
                distributions = (distributionsResult as? Resource.Success)?.data ?: emptyList(),
                pendingRequests = (requestsResult as? Resource.Success)?.data ?: emptyList(),
                isLoading = false
            )
        }
    }

    fun loadDistributions() {
        viewModelScope.launch {
            _distributionsState.value = _distributionsState.value.copy(isLoading = true, error = null)

            // Ensure we have the current user
            if (currentUser == null) {
                val userResult = authRepository.getCurrentUser()
                if (userResult is Resource.Success) {
                    currentUser = userResult.data
                }
            }

            val userId = currentUser?.id ?: authRepository.currentUserId
            if (userId == null) {
                _distributionsState.value = TrusteeDistributionsState(
                    isLoading = false,
                    error = "Unable to get user ID. Please try again."
                )
                return@launch
            }

            when (val result = distributionRepository.getDistributionsByTrustee(userId)) {
                is Resource.Success -> {
                    _distributionsState.value = TrusteeDistributionsState(distributions = result.data)
                }
                is Resource.Error -> {
                    _distributionsState.value = TrusteeDistributionsState(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun createAsset(
        name: String,
        description: String,
        type: AssetType,
        location: String,
        estimatedValue: Double,
        beneficiaryCategories: List<BeneficiaryCategory>
    ) {
        viewModelScope.launch {
            Log.d(TAG, "=== CREATE ASSET STARTED ===")
            Log.d(TAG, "Asset name: $name")
            Log.d(TAG, "Asset type: $type")
            Log.d(TAG, "Beneficiary categories: $beneficiaryCategories")

            _createAssetState.value = _createAssetState.value.copy(isLoading = true)
            val user = currentUser
            if (user == null) {
                Log.e(TAG, "CREATE ASSET FAILED: currentUser is null")
                _createAssetState.value = CreateAssetState(error = "User not logged in")
                return@launch
            }
            Log.d(TAG, "Trustee ID: ${user.id}, Name: ${user.displayName}")

            val asset = WaqfAsset(
                name = name,
                description = description,
                type = type,
                location = location,
                estimatedValue = estimatedValue,
                trusteeId = user.id,
                trusteeName = user.displayName,
                beneficiaryCategories = beneficiaryCategories
            )
            Log.d(TAG, "WaqfAsset object created: $asset")

            when (val result = waqfAssetRepository.createAsset(asset)) {
                is Resource.Success -> {
                    Log.d(TAG, "CREATE ASSET SUCCESS: Asset saved with ID = ${result.data}")
                    // Create blockchain transaction
                    transactionChain.createTransaction(
                        transactionType = TransactionType.ASSET_CREATION,
                        referenceId = result.data,
                        fromUserId = user.id,
                        fromUserName = user.displayName,
                        toUserId = "",
                        toUserName = "",
                        amount = estimatedValue,
                        description = "Created waqf asset: $name"
                    )
                    // Reload data and trigger refresh
                    loadDashboard()
                    loadMyAssets()
                    _refreshTrigger.value = _refreshTrigger.value + 1
                    _createAssetState.value = CreateAssetState(isSuccess = true)
                }
                is Resource.Error -> {
                    Log.e(TAG, "CREATE ASSET FAILED: ${result.message}")
                    _createAssetState.value = CreateAssetState(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateAsset(asset: WaqfAsset) {
        viewModelScope.launch {
            _createAssetState.value = _createAssetState.value.copy(isLoading = true)
            val user = currentUser ?: return@launch

            when (val result = waqfAssetRepository.updateAsset(asset)) {
                is Resource.Success -> {
                    transactionChain.createTransaction(
                        transactionType = TransactionType.ASSET_UPDATE,
                        referenceId = asset.id,
                        fromUserId = user.id,
                        fromUserName = user.displayName,
                        toUserId = "",
                        toUserName = "",
                        amount = 0.0,
                        description = "Updated waqf asset: ${asset.name}"
                    )
                    _createAssetState.value = CreateAssetState(isSuccess = true)
                }
                is Resource.Error -> {
                    _createAssetState.value = CreateAssetState(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadCreateDistributionData(assetId: String) {
        viewModelScope.launch {
            _createDistributionState.value = _createDistributionState.value.copy(isLoading = true)

            val assetResult = waqfAssetRepository.getAssetById(assetId)
            val beneficiariesResult = userRepository.getUsersByRole(UserRole.BENEFICIARY)

            _createDistributionState.value = CreateDistributionState(
                asset = (assetResult as? Resource.Success)?.data,
                beneficiaries = (beneficiariesResult as? Resource.Success)?.data?.filter { it.isActive } ?: emptyList(),
                isLoading = false
            )
        }
    }

    fun createDistribution(
        assetId: String,
        beneficiaryId: String,
        beneficiaryName: String,
        amount: Double,
        distributionType: DistributionType,
        description: String,
        benefitRequestId: String? = null
    ) {
        viewModelScope.launch {
            _createDistributionState.value = _createDistributionState.value.copy(isLoading = true)
            val user = currentUser ?: return@launch
            val asset = _createDistributionState.value.asset ?: return@launch

            if (amount > asset.availableBalance) {
                _createDistributionState.value = _createDistributionState.value.copy(
                    isLoading = false,
                    error = "Insufficient funds. Available: ${asset.availableBalance}"
                )
                return@launch
            }

            val distribution = Distribution(
                waqfAssetId = assetId,
                waqfAssetName = asset.name,
                trusteeId = user.id,
                trusteeName = user.displayName,
                beneficiaryId = beneficiaryId,
                beneficiaryName = beneficiaryName,
                amount = amount,
                distributionType = distributionType,
                description = description,
                status = DistributionStatus.COMPLETED,
                benefitRequestId = benefitRequestId
            )

            when (val result = distributionRepository.createDistribution(distribution)) {
                is Resource.Success -> {
                    // Update asset totals
                    waqfAssetRepository.updateDistributionTotal(assetId, amount)

                    // Update beneficiary balance
                    userRepository.updateBeneficiaryBalance(beneficiaryId, amount)

                    // Update trustee's total distributed in Firebase
                    userRepository.updateTrusteeTotalDistributed(user.id, amount)

                    // Update benefit request if applicable
                    benefitRequestId?.let { requestId ->
                        benefitRequestRepository.updateRequestStatus(
                            requestId = requestId,
                            status = RequestStatus.FULFILLED,
                            reviewedBy = user.id,
                            reviewerName = user.displayName,
                            reviewNotes = "Distribution created",
                            distributionId = result.data
                        )
                    }

                    // Create blockchain transaction
                    val txResult = transactionChain.createTransaction(
                        transactionType = TransactionType.DISTRIBUTION,
                        referenceId = result.data,
                        fromUserId = user.id,
                        fromUserName = user.displayName,
                        toUserId = beneficiaryId,
                        toUserName = beneficiaryName,
                        amount = amount,
                        description = "Distribution from ${asset.name}"
                    )

                    if (txResult is Resource.Success) {
                        distributionRepository.updateDistribution(
                            distribution.copy(
                                id = result.data,
                                transactionId = txResult.data.id
                            )
                        )
                    }

                    // Reload data and trigger refresh
                    loadDashboard()
                    loadDistributions()
                    _refreshTrigger.value = _refreshTrigger.value + 1
                    _createDistributionState.value = CreateDistributionState(isSuccess = true)
                }
                is Resource.Error -> {
                    _createDistributionState.value = _createDistributionState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadBenefitRequests(assetId: String) {
        viewModelScope.launch {
            _benefitRequestsState.value = _benefitRequestsState.value.copy(isLoading = true)

            val assetResult = waqfAssetRepository.getAssetById(assetId)
            val requestsResult = benefitRequestRepository.getRequestsByAsset(assetId)

            _benefitRequestsState.value = BenefitRequestsState(
                requests = (requestsResult as? Resource.Success)?.data ?: emptyList(),
                asset = (assetResult as? Resource.Success)?.data,
                isLoading = false
            )
        }
    }

    fun approveRequest(request: BenefitRequest) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch

            benefitRequestRepository.updateRequestStatus(
                requestId = request.id,
                status = RequestStatus.APPROVED,
                reviewedBy = user.id,
                reviewerName = user.displayName,
                reviewNotes = "Approved",
                distributionId = null
            )
            _benefitRequestsState.value = _benefitRequestsState.value.copy(actionSuccess = true)
            loadBenefitRequests(request.waqfAssetId)
        }
    }

    fun rejectRequest(request: BenefitRequest, reason: String) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch

            benefitRequestRepository.updateRequestStatus(
                requestId = request.id,
                status = RequestStatus.REJECTED,
                reviewedBy = user.id,
                reviewerName = user.displayName,
                reviewNotes = reason,
                distributionId = null
            )
            _benefitRequestsState.value = _benefitRequestsState.value.copy(actionSuccess = true)
            loadBenefitRequests(request.waqfAssetId)
        }
    }

    fun resetCreateAssetState() {
        _createAssetState.value = CreateAssetState()
    }

    fun resetCreateDistributionState() {
        _createDistributionState.value = CreateDistributionState()
    }

    fun clearActionSuccess() {
        _benefitRequestsState.value = _benefitRequestsState.value.copy(actionSuccess = false)
    }

    fun loadDistributionDetail(distributionId: String) {
        viewModelScope.launch {
            _distributionDetailState.value = _distributionDetailState.value.copy(isLoading = true)

            when (val result = distributionRepository.getDistributionById(distributionId)) {
                is Resource.Success -> {
                    _distributionDetailState.value = DistributionDetailState(
                        distribution = result.data,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _distributionDetailState.value = DistributionDetailState(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    /**
     * Delete a waqf asset. Only allowed if the asset has no donations or distributions.
     */
    fun deleteAsset(asset: WaqfAsset) {
        viewModelScope.launch {
            _deleteAssetState.value = DeleteAssetState(isLoading = true)

            // Check if asset has any donations or distributions
            if (asset.totalDonationsReceived > 0 || asset.totalDistributed > 0) {
                _deleteAssetState.value = DeleteAssetState(
                    error = "Cannot delete asset with existing donations or distributions"
                )
                return@launch
            }

            when (val result = waqfAssetRepository.deleteAsset(asset.id)) {
                is Resource.Success -> {
                    Log.d(TAG, "Asset deleted successfully: ${asset.id}")
                    // Reload data and trigger refresh
                    loadDashboard()
                    loadMyAssets()
                    _refreshTrigger.value = _refreshTrigger.value + 1
                    _deleteAssetState.value = DeleteAssetState(isSuccess = true)
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to delete asset: ${result.message}")
                    _deleteAssetState.value = DeleteAssetState(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetDeleteAssetState() {
        _deleteAssetState.value = DeleteAssetState()
    }
}
