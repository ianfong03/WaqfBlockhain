package com.example.waqfblockchain.ui.beneficiary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.BenefitRequest
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.DistributionType
import com.example.waqfblockchain.data.model.RequestStatus
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.BenefitRequestRepository
import com.example.waqfblockchain.data.repository.DistributionRepository
import com.example.waqfblockchain.data.repository.WaqfAssetRepository
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "BeneficiaryViewModel"

data class BeneficiaryDashboardState(
    val currentUser: User? = null,
    val totalReceived: Double = 0.0,
    val pendingRequests: Int = 0,
    val recentDistributions: List<Distribution> = emptyList(),
    val eligibleAssets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class EligibleBenefitsState(
    val assets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class RequestAssistanceState(
    val asset: WaqfAsset? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class MyRequestsState(
    val requests: List<BenefitRequest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ReceivedDistributionsState(
    val distributions: List<Distribution> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class BeneficiaryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val waqfAssetRepository: WaqfAssetRepository,
    private val benefitRequestRepository: BenefitRequestRepository,
    private val distributionRepository: DistributionRepository
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(BeneficiaryDashboardState())
    val dashboardState: StateFlow<BeneficiaryDashboardState> = _dashboardState.asStateFlow()

    private val _eligibleBenefitsState = MutableStateFlow(EligibleBenefitsState())
    val eligibleBenefitsState: StateFlow<EligibleBenefitsState> = _eligibleBenefitsState.asStateFlow()

    private val _requestAssistanceState = MutableStateFlow(RequestAssistanceState())
    val requestAssistanceState: StateFlow<RequestAssistanceState> = _requestAssistanceState.asStateFlow()

    private val _myRequestsState = MutableStateFlow(MyRequestsState())
    val myRequestsState: StateFlow<MyRequestsState> = _myRequestsState.asStateFlow()

    private val _receivedDistributionsState = MutableStateFlow(ReceivedDistributionsState())
    val receivedDistributionsState: StateFlow<ReceivedDistributionsState> = _receivedDistributionsState.asStateFlow()

    // Refresh trigger to force UI updates
    private val _refreshTrigger = MutableStateFlow(0)
    val refreshTrigger: StateFlow<Int> = _refreshTrigger.asStateFlow()

    private var currentUser: User? = null
    private var eligibleBenefitsObserverJob: Job? = null
    private var myRequestsObserverJob: Job? = null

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

            // Refresh current user to get updated balance
            val userResult = authRepository.getCurrentUser()
            val user = (userResult as? Resource.Success)?.data
            if (user != null) {
                currentUser = user
            }

            val distributionsResult = distributionRepository.getDistributionsByBeneficiary(userId)
            val requestsResult = benefitRequestRepository.getRequestsByBeneficiary(userId)
            val assetsResult = waqfAssetRepository.getActiveAssets()

            val distributions = (distributionsResult as? Resource.Success)?.data ?: emptyList()
            val requests = (requestsResult as? Resource.Success)?.data ?: emptyList()
            val allAssets = (assetsResult as? Resource.Success)?.data ?: emptyList()

            // Filter eligible assets based on beneficiary category
            val eligibleAssets = allAssets.filter { asset ->
                asset.beneficiaryCategories.isEmpty() ||
                currentUser?.beneficiaryCategory == null ||
                currentUser?.beneficiaryCategory in asset.beneficiaryCategories
            }.take(3) // Take top 3 for quick access

            val pendingRequests = requests.count { it.status == com.example.waqfblockchain.data.model.RequestStatus.PENDING }

            _dashboardState.value = BeneficiaryDashboardState(
                currentUser = currentUser,
                totalReceived = currentUser?.balance ?: 0.0,
                pendingRequests = pendingRequests,
                recentDistributions = distributions.take(3),
                eligibleAssets = eligibleAssets,
                isLoading = false
            )
        }
    }

    /**
     * One-shot load of eligible benefits (legacy method, kept for compatibility)
     */
    fun loadEligibleBenefits() {
        viewModelScope.launch {
            Log.d(TAG, "=== LOAD ELIGIBLE BENEFITS STARTED ===")
            _eligibleBenefitsState.value = _eligibleBenefitsState.value.copy(isLoading = true)

            // Ensure user is loaded
            var user = currentUser
            if (user == null) {
                Log.d(TAG, "currentUser is null, fetching from auth...")
                val userResult = authRepository.getCurrentUser()
                user = (userResult as? Resource.Success)?.data
                if (user != null) {
                    currentUser = user
                    Log.d(TAG, "User loaded: id=${user.id}, category=${user.beneficiaryCategory}")
                } else {
                    Log.w(TAG, "Failed to load user from auth")
                }
            } else {
                Log.d(TAG, "User already loaded: id=${user.id}, category=${user.beneficiaryCategory}")
            }

            Log.d(TAG, "Fetching active assets from Firebase...")
            when (val result = waqfAssetRepository.getActiveAssets()) {
                is Resource.Success -> {
                    Log.d(TAG, "Received ${result.data.size} active assets from Firebase")
                    result.data.forEach { asset ->
                        Log.d(TAG, "Asset: id=${asset.id}, name=${asset.name}, categories=${asset.beneficiaryCategories}")
                    }

                    val eligibleAssets = result.data.filter { asset ->
                        val isEligible = asset.beneficiaryCategories.isEmpty() ||
                            user?.beneficiaryCategory == null ||
                            user?.beneficiaryCategory in asset.beneficiaryCategories
                        Log.d(TAG, "Asset '${asset.name}' eligible=$isEligible (assetCategories=${asset.beneficiaryCategories}, userCategory=${user?.beneficiaryCategory})")
                        isEligible
                    }
                    Log.d(TAG, "After filtering: ${eligibleAssets.size} eligible assets")
                    _eligibleBenefitsState.value = EligibleBenefitsState(assets = eligibleAssets)
                }
                is Resource.Error -> {
                    Log.e(TAG, "LOAD ELIGIBLE BENEFITS FAILED: ${result.message}")
                    _eligibleBenefitsState.value = _eligibleBenefitsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    /**
     * Start real-time observation of eligible benefits.
     * This will automatically update the UI when new assets are created.
     */
    fun startObservingEligibleBenefits() {
        // Cancel any existing observation
        eligibleBenefitsObserverJob?.cancel()

        eligibleBenefitsObserverJob = viewModelScope.launch {
            Log.d(TAG, "=== START OBSERVING ELIGIBLE BENEFITS (Real-time) ===")
            _eligibleBenefitsState.value = _eligibleBenefitsState.value.copy(isLoading = true)

            // Ensure user is loaded
            var user = currentUser
            if (user == null) {
                Log.d(TAG, "currentUser is null, fetching from auth...")
                val userResult = authRepository.getCurrentUser()
                user = (userResult as? Resource.Success)?.data
                if (user != null) {
                    currentUser = user
                    Log.d(TAG, "User loaded: id=${user.id}, category=${user.beneficiaryCategory}")
                } else {
                    Log.w(TAG, "Failed to load user from auth")
                }
            }

            // Observe active assets in real-time
            waqfAssetRepository.observeActiveAssets()
                .catch { e ->
                    Log.e(TAG, "Real-time observation error: ${e.message}")
                    _eligibleBenefitsState.value = _eligibleBenefitsState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to observe assets"
                    )
                }
                .collect { allAssets ->
                    Log.d(TAG, "Real-time update: Received ${allAssets.size} active assets")

                    // Re-fetch user in case category changed
                    val currentUserCategory = currentUser?.beneficiaryCategory

                    val eligibleAssets = allAssets.filter { asset ->
                        val isEligible = asset.beneficiaryCategories.isEmpty() ||
                            currentUserCategory == null ||
                            currentUserCategory in asset.beneficiaryCategories
                        Log.d(TAG, "Asset '${asset.name}' eligible=$isEligible")
                        isEligible
                    }

                    Log.d(TAG, "Real-time update: ${eligibleAssets.size} eligible assets after filtering")
                    _eligibleBenefitsState.value = EligibleBenefitsState(assets = eligibleAssets)
                }
        }
    }

    /**
     * Stop real-time observation of eligible benefits.
     * Call this when the screen is disposed.
     */
    fun stopObservingEligibleBenefits() {
        Log.d(TAG, "=== STOP OBSERVING ELIGIBLE BENEFITS ===")
        eligibleBenefitsObserverJob?.cancel()
        eligibleBenefitsObserverJob = null
    }

    fun loadAssetForRequest(assetId: String) {
        viewModelScope.launch {
            _requestAssistanceState.value = _requestAssistanceState.value.copy(isLoading = true)

            when (val result = waqfAssetRepository.getAssetById(assetId)) {
                is Resource.Success -> {
                    _requestAssistanceState.value = RequestAssistanceState(asset = result.data)
                }
                is Resource.Error -> {
                    _requestAssistanceState.value = _requestAssistanceState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun submitRequest(
        assetId: String,
        requestType: DistributionType,
        requestedAmount: Double,
        reason: String
    ) {
        viewModelScope.launch {
            _requestAssistanceState.value = _requestAssistanceState.value.copy(isLoading = true)
            val user = currentUser ?: return@launch
            val asset = _requestAssistanceState.value.asset ?: return@launch

            val request = BenefitRequest(
                beneficiaryId = user.id,
                beneficiaryName = user.displayName,
                waqfAssetId = assetId,
                waqfAssetName = asset.name,
                requestType = requestType,
                requestedAmount = requestedAmount,
                reason = reason
            )

            when (val result = benefitRequestRepository.createRequest(request)) {
                is Resource.Success -> {
                    // Immediately reload requests data
                    loadMyRequests()
                    loadDashboard()
                    // Increment refresh trigger to notify UI
                    _refreshTrigger.value = _refreshTrigger.value + 1
                    _requestAssistanceState.value = RequestAssistanceState(isSuccess = true)
                }
                is Resource.Error -> {
                    _requestAssistanceState.value = _requestAssistanceState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadMyRequests() {
        viewModelScope.launch {
            _myRequestsState.value = _myRequestsState.value.copy(isLoading = true)
            val userId = currentUser?.id ?: authRepository.currentUserId ?: return@launch

            when (val result = benefitRequestRepository.getRequestsByBeneficiary(userId)) {
                is Resource.Success -> {
                    _myRequestsState.value = MyRequestsState(requests = result.data)
                }
                is Resource.Error -> {
                    _myRequestsState.value = _myRequestsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    /**
     * Start real-time observation of beneficiary's requests.
     * This will automatically update the UI when requests are created or updated.
     */
    fun startObservingMyRequests() {
        // Cancel any existing observation
        myRequestsObserverJob?.cancel()

        myRequestsObserverJob = viewModelScope.launch {
            Log.d(TAG, "=== START OBSERVING MY REQUESTS (Real-time) ===")
            _myRequestsState.value = _myRequestsState.value.copy(isLoading = true)

            // Ensure user is loaded
            var userId = currentUser?.id
            if (userId == null) {
                val userResult = authRepository.getCurrentUser()
                val user = (userResult as? Resource.Success)?.data
                if (user != null) {
                    currentUser = user
                    userId = user.id
                    Log.d(TAG, "User loaded for requests observation: id=$userId")
                } else {
                    Log.e(TAG, "Failed to load user for requests observation")
                    _myRequestsState.value = _myRequestsState.value.copy(
                        isLoading = false,
                        error = "Failed to load user"
                    )
                    return@launch
                }
            }

            // Observe requests in real-time
            benefitRequestRepository.observeRequestsByBeneficiary(userId)
                .catch { e ->
                    Log.e(TAG, "Real-time requests observation error: ${e.message}")
                    _myRequestsState.value = _myRequestsState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to observe requests"
                    )
                }
                .collect { requests ->
                    Log.d(TAG, "Real-time update: Received ${requests.size} requests")
                    _myRequestsState.value = MyRequestsState(requests = requests)
                }
        }
    }

    /**
     * Stop real-time observation of beneficiary's requests.
     * Call this when the screen is disposed.
     */
    fun stopObservingMyRequests() {
        Log.d(TAG, "=== STOP OBSERVING MY REQUESTS ===")
        myRequestsObserverJob?.cancel()
        myRequestsObserverJob = null
    }

    fun loadReceivedDistributions() {
        viewModelScope.launch {
            _receivedDistributionsState.value = _receivedDistributionsState.value.copy(isLoading = true)
            val userId = currentUser?.id ?: authRepository.currentUserId ?: return@launch

            when (val result = distributionRepository.getDistributionsByBeneficiary(userId)) {
                is Resource.Success -> {
                    _receivedDistributionsState.value = ReceivedDistributionsState(distributions = result.data)
                }
                is Resource.Error -> {
                    _receivedDistributionsState.value = _receivedDistributionsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetRequestState() {
        _requestAssistanceState.value = RequestAssistanceState()
    }

    /**
     * Delete/cancel a pending benefit request.
     * Only PENDING requests can be deleted.
     */
    fun deleteRequest(request: BenefitRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            // Only allow deletion of pending requests
            if (request.status != RequestStatus.PENDING) {
                onError("Only pending requests can be cancelled")
                return@launch
            }

            when (val result = benefitRequestRepository.deleteRequest(request.id)) {
                is Resource.Success -> {
                    Log.d(TAG, "Request deleted successfully: ${request.id}")
                    onSuccess()
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to delete request: ${result.message}")
                    onError(result.message ?: "Failed to cancel request")
                }
                is Resource.Loading -> {}
            }
        }
    }
}
