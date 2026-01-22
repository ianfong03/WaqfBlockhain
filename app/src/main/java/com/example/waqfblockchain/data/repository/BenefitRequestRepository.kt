package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.BenefitRequest
import com.example.waqfblockchain.data.model.RequestStatus
import kotlinx.coroutines.flow.Flow

interface BenefitRequestRepository {
    suspend fun createRequest(request: BenefitRequest): Resource<String>
    suspend fun updateRequest(request: BenefitRequest): Resource<Unit>
    suspend fun deleteRequest(requestId: String): Resource<Unit>
    suspend fun getRequestById(requestId: String): Resource<BenefitRequest?>
    suspend fun getAllRequests(): Resource<List<BenefitRequest>>
    suspend fun getRequestsByBeneficiary(beneficiaryId: String): Resource<List<BenefitRequest>>
    suspend fun getRequestsByAsset(assetId: String): Resource<List<BenefitRequest>>
    suspend fun getPendingRequestsByAsset(assetId: String): Resource<List<BenefitRequest>>
    suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus,
        reviewedBy: String?,
        reviewerName: String?,
        reviewNotes: String?,
        distributionId: String?
    ): Resource<Unit>
    fun observeRequestsByBeneficiary(beneficiaryId: String): Flow<List<BenefitRequest>>
    fun observeRequestsByAsset(assetId: String): Flow<List<BenefitRequest>>
    fun observePendingRequests(): Flow<List<BenefitRequest>>
}
