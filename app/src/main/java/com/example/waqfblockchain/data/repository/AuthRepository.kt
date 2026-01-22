package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUserId: String?
    val isLoggedIn: Boolean

    suspend fun login(email: String, password: String): Resource<User>
    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        phoneNumber: String = "",
        address: String = ""
    ): Resource<User>
    suspend fun logout()
    suspend fun getCurrentUser(): Resource<User?>
    fun observeAuthState(): Flow<Boolean>
}
