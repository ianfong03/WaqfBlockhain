package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUserById(userId: String): Resource<User?>
    suspend fun getAllUsers(): Resource<List<User>>
    suspend fun getUsersByRole(role: UserRole): Resource<List<User>>
    suspend fun updateUser(user: User): Resource<Unit>
    suspend fun deleteUser(userId: String): Resource<Unit>
    suspend fun activateUser(userId: String): Resource<Unit>
    suspend fun deactivateUser(userId: String): Resource<Unit>
    suspend fun approveUser(userId: String): Resource<Unit>
    suspend fun updateBeneficiaryBalance(userId: String, amount: Double): Resource<Unit>
    suspend fun updateDonorTotalDonated(userId: String, amount: Double): Resource<Unit>
    suspend fun updateTrusteeTotalDistributed(userId: String, amount: Double): Resource<Unit>
    fun observeUser(userId: String): Flow<User?>
    fun observeAllUsers(): Flow<List<User>>
}
