package com.example.waqfblockchain.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.data.model.RegistrationStatus
import com.example.waqfblockchain.data.model.TrusteeRegistration
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.TrusteeRegistrationRepository
import com.example.waqfblockchain.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val error: String? = null,
    val registrationSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val trusteeRegistrationRepository: TrusteeRegistrationRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true)
            when (val result = authRepository.getCurrentUser()) {
                is Resource.Success -> {
                    val user = result.data
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isLoggedIn = user != null,
                        currentUser = user
                    )
                }
                is Resource.Error -> {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isLoggedIn = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = result.data
                    )
                }
                is Resource.Error -> {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun register(
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        phoneNumber: String = "",
        address: String = "",
        organization: String = "",
        experience: String = "",
        beneficiaryCategory: BeneficiaryCategory? = null
    ) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.register(email, password, displayName, role, phoneNumber, address)) {
                is Resource.Success -> {
                    var user = result.data

                    // Update beneficiary category if applicable
                    if (role == UserRole.BENEFICIARY && beneficiaryCategory != null) {
                        user = user.copy(beneficiaryCategory = beneficiaryCategory)
                        userRepository.updateUser(user)
                    }

                    // Create trustee registration if applicable
                    if (role == UserRole.TRUSTEE) {
                        val registration = TrusteeRegistration(
                            userId = user.id,
                            email = email,
                            displayName = displayName,
                            phoneNumber = phoneNumber,
                            address = address,
                            organization = organization,
                            experience = experience,
                            status = RegistrationStatus.PENDING
                        )
                        trusteeRegistrationRepository.createRegistration(registration)
                    }

                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = user,
                        registrationSuccess = true
                    )
                }
                is Resource.Error -> {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = AuthState()
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }

    fun resetRegistrationSuccess() {
        _authState.value = _authState.value.copy(registrationSuccess = false)
    }
}
