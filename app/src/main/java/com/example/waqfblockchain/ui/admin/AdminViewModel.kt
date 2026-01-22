package com.example.waqfblockchain.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.blockchain.BlockchainValidator
import com.example.waqfblockchain.core.blockchain.TransactionChain
import com.example.waqfblockchain.core.blockchain.ValidationResult
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.RegistrationStatus
import com.example.waqfblockchain.data.model.Transaction
import com.example.waqfblockchain.data.model.TransactionType
import com.example.waqfblockchain.data.model.TrusteeRegistration
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.TransactionRepository
import com.example.waqfblockchain.data.repository.TrusteeRegistrationRepository
import com.example.waqfblockchain.data.repository.UserRepository
import com.example.waqfblockchain.data.repository.WaqfAssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardState(
    val totalUsers: Int = 0,
    val totalAssets: Int = 0,
    val totalTransactions: Int = 0,
    val pendingApprovals: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class AdminUsersState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class AdminTrusteeApprovalsState(
    val registrations: List<TrusteeRegistration> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionSuccess: Boolean = false
)

data class AdminAssetsState(
    val assets: List<WaqfAsset> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class AdminTransactionsState(
    val transactions: List<Transaction> = emptyList(),
    val validationResult: ValidationResult? = null,
    val isLoading: Boolean = false,
    val isValidating: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val trusteeRegistrationRepository: TrusteeRegistrationRepository,
    private val waqfAssetRepository: WaqfAssetRepository,
    private val transactionRepository: TransactionRepository,
    private val transactionChain: TransactionChain,
    private val blockchainValidator: BlockchainValidator
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(AdminDashboardState())
    val dashboardState: StateFlow<AdminDashboardState> = _dashboardState.asStateFlow()

    private val _usersState = MutableStateFlow(AdminUsersState())
    val usersState: StateFlow<AdminUsersState> = _usersState.asStateFlow()

    private val _approvalsState = MutableStateFlow(AdminTrusteeApprovalsState())
    val approvalsState: StateFlow<AdminTrusteeApprovalsState> = _approvalsState.asStateFlow()

    private val _assetsState = MutableStateFlow(AdminAssetsState())
    val assetsState: StateFlow<AdminAssetsState> = _assetsState.asStateFlow()

    private val _transactionsState = MutableStateFlow(AdminTransactionsState())
    val transactionsState: StateFlow<AdminTransactionsState> = _transactionsState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = _dashboardState.value.copy(isLoading = true)
            try {
                val usersResult = userRepository.getAllUsers()
                val assetsResult = waqfAssetRepository.getAllAssets()
                val transactionsResult = transactionRepository.getTransactionCount()
                val pendingResult = trusteeRegistrationRepository.getPendingRegistrations()

                _dashboardState.value = AdminDashboardState(
                    totalUsers = (usersResult as? Resource.Success)?.data?.size ?: 0,
                    totalAssets = (assetsResult as? Resource.Success)?.data?.size ?: 0,
                    totalTransactions = ((transactionsResult as? Resource.Success)?.data ?: 0).toInt(),
                    pendingApprovals = (pendingResult as? Resource.Success)?.data?.size ?: 0,
                    isLoading = false
                )
            } catch (e: Exception) {
                _dashboardState.value = _dashboardState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            _usersState.value = _usersState.value.copy(isLoading = true)
            when (val result = userRepository.getAllUsers()) {
                is Resource.Success -> {
                    _usersState.value = AdminUsersState(users = result.data)
                }
                is Resource.Error -> {
                    _usersState.value = _usersState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun toggleUserActive(userId: String, isActive: Boolean) {
        viewModelScope.launch {
            val result = if (isActive) {
                userRepository.deactivateUser(userId)
            } else {
                userRepository.activateUser(userId)
            }
            if (result is Resource.Success) {
                loadUsers()
            }
        }
    }

    fun loadPendingApprovals() {
        viewModelScope.launch {
            _approvalsState.value = _approvalsState.value.copy(isLoading = true)
            when (val result = trusteeRegistrationRepository.getPendingRegistrations()) {
                is Resource.Success -> {
                    _approvalsState.value = AdminTrusteeApprovalsState(registrations = result.data)
                }
                is Resource.Error -> {
                    _approvalsState.value = _approvalsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun approveRegistration(registration: TrusteeRegistration) {
        viewModelScope.launch {
            _approvalsState.value = _approvalsState.value.copy(isLoading = true)

            val currentUser = (authRepository.getCurrentUser() as? Resource.Success)?.data

            // Update registration status
            val updateResult = trusteeRegistrationRepository.updateRegistrationStatus(
                registrationId = registration.id,
                status = RegistrationStatus.APPROVED,
                reviewedBy = currentUser?.id,
                reviewerName = currentUser?.displayName,
                reviewNotes = "Approved"
            )

            if (updateResult is Resource.Success) {
                // Update user approval status
                userRepository.approveUser(registration.userId)

                // Create blockchain transaction
                transactionChain.createTransaction(
                    transactionType = TransactionType.TRUSTEE_APPROVAL,
                    referenceId = registration.id,
                    fromUserId = currentUser?.id ?: "",
                    fromUserName = currentUser?.displayName ?: "Admin",
                    toUserId = registration.userId,
                    toUserName = registration.displayName,
                    amount = 0.0,
                    description = "Trustee registration approved"
                )

                _approvalsState.value = _approvalsState.value.copy(actionSuccess = true)
                loadPendingApprovals()
            } else {
                _approvalsState.value = _approvalsState.value.copy(
                    isLoading = false,
                    error = "Failed to approve registration"
                )
            }
        }
    }

    fun rejectRegistration(registration: TrusteeRegistration, reason: String) {
        viewModelScope.launch {
            _approvalsState.value = _approvalsState.value.copy(isLoading = true)

            val currentUser = (authRepository.getCurrentUser() as? Resource.Success)?.data

            val result = trusteeRegistrationRepository.updateRegistrationStatus(
                registrationId = registration.id,
                status = RegistrationStatus.REJECTED,
                reviewedBy = currentUser?.id,
                reviewerName = currentUser?.displayName,
                reviewNotes = reason
            )

            if (result is Resource.Success) {
                _approvalsState.value = _approvalsState.value.copy(actionSuccess = true)
                loadPendingApprovals()
            } else {
                _approvalsState.value = _approvalsState.value.copy(
                    isLoading = false,
                    error = "Failed to reject registration"
                )
            }
        }
    }

    fun loadAllAssets() {
        viewModelScope.launch {
            _assetsState.value = _assetsState.value.copy(isLoading = true)
            when (val result = waqfAssetRepository.getAllAssets()) {
                is Resource.Success -> {
                    _assetsState.value = AdminAssetsState(assets = result.data)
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

    fun loadAllTransactions() {
        viewModelScope.launch {
            _transactionsState.value = _transactionsState.value.copy(isLoading = true)
            when (val result = transactionRepository.getAllTransactions()) {
                is Resource.Success -> {
                    _transactionsState.value = AdminTransactionsState(transactions = result.data)
                }
                is Resource.Error -> {
                    _transactionsState.value = _transactionsState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun validateBlockchain() {
        viewModelScope.launch {
            _transactionsState.value = _transactionsState.value.copy(isValidating = true)
            when (val result = blockchainValidator.validateChain()) {
                is Resource.Success -> {
                    _transactionsState.value = _transactionsState.value.copy(
                        validationResult = result.data,
                        isValidating = false
                    )
                }
                is Resource.Error -> {
                    _transactionsState.value = _transactionsState.value.copy(
                        isValidating = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearActionSuccess() {
        _approvalsState.value = _approvalsState.value.copy(actionSuccess = false)
    }

    /**
     * Delete a user. Admin users cannot be deleted.
     */
    fun deleteUser(user: User, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            // Prevent deletion of admin users
            if (user.role == UserRole.ADMIN) {
                onError("Cannot delete admin users")
                return@launch
            }

            when (val result = userRepository.deleteUser(user.id)) {
                is Resource.Success -> {
                    loadUsers()
                    loadDashboard()
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(result.message ?: "Failed to delete user")
                }
                is Resource.Loading -> {}
            }
        }
    }

    /**
     * Delete a trustee registration.
     */
    fun deleteRegistration(registration: TrusteeRegistration, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = trusteeRegistrationRepository.deleteRegistration(registration.id)) {
                is Resource.Success -> {
                    loadPendingApprovals()
                    loadDashboard()
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(result.message ?: "Failed to delete registration")
                }
                is Resource.Loading -> {}
            }
        }
    }
}
