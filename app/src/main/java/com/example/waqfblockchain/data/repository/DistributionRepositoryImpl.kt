package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.DistributionStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DistributionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : DistributionRepository {

    private val distributionsCollection = firestore.collection(Constants.COLLECTION_DISTRIBUTIONS)

    override suspend fun createDistribution(distribution: Distribution): Resource<String> {
        return try {
            val docRef = distributionsCollection.document()
            val newDistribution = distribution.copy(id = docRef.id)
            docRef.set(newDistribution.toMap()).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create distribution")
        }
    }

    override suspend fun updateDistribution(distribution: Distribution): Resource<Unit> {
        return try {
            distributionsCollection.document(distribution.id)
                .set(distribution.toMap())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update distribution")
        }
    }

    override suspend fun getDistributionById(distributionId: String): Resource<Distribution?> {
        return try {
            val doc = distributionsCollection.document(distributionId).get().await()
            if (doc.exists()) {
                Resource.Success(Distribution.fromMap(distributionId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get distribution")
        }
    }

    override suspend fun getAllDistributions(): Resource<List<Distribution>> {
        return try {
            val snapshot = distributionsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val distributions = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Distribution.fromMap(doc.id, it) }
            }
            Resource.Success(distributions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get distributions")
        }
    }

    override suspend fun getDistributionsByTrustee(trusteeId: String): Resource<List<Distribution>> {
        return try {
            // Try with ordering first (requires composite index)
            val snapshot = try {
                distributionsCollection
                    .whereEqualTo("trusteeId", trusteeId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
            } catch (indexError: Exception) {
                // Fallback: fetch without ordering if composite index doesn't exist
                distributionsCollection
                    .whereEqualTo("trusteeId", trusteeId)
                    .get()
                    .await()
            }
            val distributions = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Distribution.fromMap(doc.id, it) }
            }.sortedByDescending { it.createdAt }
            Resource.Success(distributions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get distributions")
        }
    }

    override suspend fun getDistributionsByBeneficiary(beneficiaryId: String): Resource<List<Distribution>> {
        return try {
            val snapshot = try {
                distributionsCollection
                    .whereEqualTo("beneficiaryId", beneficiaryId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
            } catch (indexError: Exception) {
                distributionsCollection
                    .whereEqualTo("beneficiaryId", beneficiaryId)
                    .get()
                    .await()
            }
            val distributions = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Distribution.fromMap(doc.id, it) }
            }.sortedByDescending { it.createdAt }
            Resource.Success(distributions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get distributions")
        }
    }

    override suspend fun getDistributionsByAsset(assetId: String): Resource<List<Distribution>> {
        return try {
            val snapshot = try {
                distributionsCollection
                    .whereEqualTo("waqfAssetId", assetId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
            } catch (indexError: Exception) {
                distributionsCollection
                    .whereEqualTo("waqfAssetId", assetId)
                    .get()
                    .await()
            }
            val distributions = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Distribution.fromMap(doc.id, it) }
            }.sortedByDescending { it.createdAt }
            Resource.Success(distributions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get distributions")
        }
    }

    override suspend fun updateDistributionStatus(
        distributionId: String,
        status: DistributionStatus
    ): Resource<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>(
                "status" to status.name
            )
            if (status == DistributionStatus.COMPLETED) {
                updates["completedAt"] = System.currentTimeMillis()
            }
            distributionsCollection.document(distributionId)
                .update(updates)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update distribution status")
        }
    }

    override fun observeDistributionsByTrustee(trusteeId: String): Flow<List<Distribution>> = callbackFlow {
        val listener = distributionsCollection
            .whereEqualTo("trusteeId", trusteeId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val distributions = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Distribution.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(distributions)
            }
        awaitClose { listener.remove() }
    }

    override fun observeDistributionsByBeneficiary(beneficiaryId: String): Flow<List<Distribution>> = callbackFlow {
        val listener = distributionsCollection
            .whereEqualTo("beneficiaryId", beneficiaryId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val distributions = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Distribution.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(distributions)
            }
        awaitClose { listener.remove() }
    }

    override fun observeDistributionsByAsset(assetId: String): Flow<List<Distribution>> = callbackFlow {
        val listener = distributionsCollection
            .whereEqualTo("waqfAssetId", assetId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val distributions = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Distribution.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(distributions)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAllDistributions(): Flow<List<Distribution>> = callbackFlow {
        val listener = distributionsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val distributions = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Distribution.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(distributions)
            }
        awaitClose { listener.remove() }
    }
}
