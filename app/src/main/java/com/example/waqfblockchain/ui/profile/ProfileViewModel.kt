package com.example.waqfblockchain.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val updateSuccess: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true)
            when (val result = authRepository.getCurrentUser()) {
                is Resource.Success -> {
                    _profileState.value = ProfileState(user = result.data)
                }
                is Resource.Error -> {
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateProfile(
        displayName: String,
        phoneNumber: String,
        address: String,
        beneficiaryCategory: BeneficiaryCategory? = null
    ) {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, error = null)
            val currentUser = _profileState.value.user ?: return@launch

            val updatedUser = currentUser.copy(
                displayName = displayName,
                phoneNumber = phoneNumber,
                address = address,
                beneficiaryCategory = beneficiaryCategory ?: currentUser.beneficiaryCategory,
                updatedAt = System.currentTimeMillis()
            )

            when (val result = userRepository.updateUser(updatedUser)) {
                is Resource.Success -> {
                    _profileState.value = ProfileState(
                        user = updatedUser,
                        updateSuccess = true
                    )
                }
                is Resource.Error -> {
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetUpdateSuccess() {
        _profileState.value = _profileState.value.copy(updateSuccess = false)
    }

    fun clearError() {
        _profileState.value = _profileState.value.copy(error = null)
    }
}
