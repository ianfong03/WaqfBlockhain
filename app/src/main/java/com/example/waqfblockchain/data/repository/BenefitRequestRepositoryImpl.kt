package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.BenefitRequest
import com.example.waqfblockchain.data.model.RequestStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class BenefitRequestRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : BenefitRequestRepository {

    private val requestsCollection = firestore.collection(Constants.COLLECTION_BENEFIT_REQUESTS)

    override suspend fun createRequest(request: BenefitRequest): Resource<String> {
        return try {
            val docRef = requestsCollection.document()
            val newRequest = request.copy(id = docRef.id)
            docRef.set(newRequest.toMap()).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create request")
        }
    }

    override suspend fun updateRequest(request: BenefitRequest): Resource<Unit> {
        return try {
            requestsCollection.document(request.id)
                .set(request.toMap())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update request")
        }
    }

    override suspend fun deleteRequest(requestId: String): Resource<Unit> {
        return try {
            requestsCollection.document(requestId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete request")
        }
    }

    override suspend fun getRequestById(requestId: String): Resource<BenefitRequest?> {
        return try {
            val doc = requestsCollection.document(requestId).get().await()
            if (doc.exists()) {
                Resource.Success(BenefitRequest.fromMap(requestId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get request")
        }
    }

    override suspend fun getAllRequests(): Resource<List<BenefitRequest>> {
        return try {
            val snapshot = requestsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val requests = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
            }
            Resource.Success(requests)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get requests")
        }
    }

    override suspend fun getRequestsByBeneficiary(beneficiaryId: String): Resource<List<BenefitRequest>> {
        return try {
            val snapshot = requestsCollection
                .whereEqualTo("beneficiaryId", beneficiaryId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val requests = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
            }
            Resource.Success(requests)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get requests")
        }
    }

    override suspend fun getRequestsByAsset(assetId: String): Resource<List<BenefitRequest>> {
        return try {
            val snapshot = requestsCollection
                .whereEqualTo("waqfAssetId", assetId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val requests = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
            }
            Resource.Success(requests)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get requests")
        }
    }

    override suspend fun getPendingRequestsByAsset(assetId: String): Resource<List<BenefitRequest>> {
        return try {
            val snapshot = requestsCollection
                .whereEqualTo("waqfAssetId", assetId)
                .whereEqualTo("status", RequestStatus.PENDING.name)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
            val requests = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
            }
            Resource.Success(requests)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get pending requests")
        }
    }

    override suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus,
        reviewedBy: String?,
        reviewerName: String?,
        reviewNotes: String?,
        distributionId: String?
    ): Resource<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>(
                "status" to status.name,
                "reviewedAt" to System.currentTimeMillis()
            )
            reviewedBy?.let { updates["reviewedBy"] = it }
            reviewerName?.let { updates["reviewerName"] = it }
            reviewNotes?.let { updates["reviewNotes"] = it }
            distributionId?.let { updates["distributionId"] = it }

            requestsCollection.document(requestId)
                .update(updates)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update request status")
        }
    }

    override fun observeRequestsByBeneficiary(beneficiaryId: String): Flow<List<BenefitRequest>> = callbackFlow {
        val listener = requestsCollection
            .whereEqualTo("beneficiaryId", beneficiaryId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val requests = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }

    override fun observeRequestsByAsset(assetId: String): Flow<List<BenefitRequest>> = callbackFlow {
        val listener = requestsCollection
            .whereEqualTo("waqfAssetId", assetId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val requests = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }

    override fun observePendingRequests(): Flow<List<BenefitRequest>> = callbackFlow {
        val listener = requestsCollection
            .whereEqualTo("status", RequestStatus.PENDING.name)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val requests = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { BenefitRequest.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }
}
