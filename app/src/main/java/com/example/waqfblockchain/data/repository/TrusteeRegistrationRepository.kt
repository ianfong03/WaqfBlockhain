package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.RegistrationStatus
import com.example.waqfblockchain.data.model.TrusteeRegistration
import kotlinx.coroutines.flow.Flow

interface TrusteeRegistrationRepository {
    suspend fun createRegistration(registration: TrusteeRegistration): Resource<String>
    suspend fun deleteRegistration(registrationId: String): Resource<Unit>
    suspend fun getRegistrationById(registrationId: String): Resource<TrusteeRegistration?>
    suspend fun getRegistrationByUserId(userId: String): Resource<TrusteeRegistration?>
    suspend fun getAllRegistrations(): Resource<List<TrusteeRegistration>>
    suspend fun getPendingRegistrations(): Resource<List<TrusteeRegistration>>
    suspend fun updateRegistrationStatus(
        registrationId: String,
        status: RegistrationStatus,
        reviewedBy: String?,
        reviewerName: String?,
        reviewNotes: String?
    ): Resource<Unit>
    fun observePendingRegistrations(): Flow<List<TrusteeRegistration>>
    fun observeAllRegistrations(): Flow<List<TrusteeRegistration>>
}
