package com.example.waqfblockchain.data.repository

import android.util.Log
import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.AssetStatus
import com.example.waqfblockchain.data.model.WaqfAsset
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TAG = "WaqfAssetRepository"

class WaqfAssetRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : WaqfAssetRepository {

    private val assetsCollection = firestore.collection(Constants.COLLECTION_WAQF_ASSETS)

    override suspend fun createAsset(asset: WaqfAsset): Resource<String> {
        return try {
            Log.d(TAG, "=== FIREBASE CREATE ASSET ===")
            Log.d(TAG, "Collection: ${Constants.COLLECTION_WAQF_ASSETS}")
            val docRef = assetsCollection.document()
            Log.d(TAG, "Generated document ID: ${docRef.id}")
            val newAsset = asset.copy(id = docRef.id)
            val assetMap = newAsset.toMap()
            Log.d(TAG, "Asset data to save: $assetMap")
            docRef.set(assetMap).await()
            Log.d(TAG, "FIREBASE SAVE SUCCESS: Document ${docRef.id} saved to Firestore")
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "FIREBASE SAVE FAILED: ${e.message}", e)
            Resource.Error(e.message ?: "Failed to create asset")
        }
    }

    override suspend fun updateAsset(asset: WaqfAsset): Resource<Unit> {
        return try {
            assetsCollection.document(asset.id)
                .set(asset.copy(updatedAt = System.currentTimeMillis()).toMap())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update asset")
        }
    }

    override suspend fun deleteAsset(assetId: String): Resource<Unit> {
        return try {
            assetsCollection.document(assetId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete asset")
        }
    }

    override suspend fun getAssetById(assetId: String): Resource<WaqfAsset?> {
        return try {
            val doc = assetsCollection.document(assetId).get().await()
            if (doc.exists()) {
                Resource.Success(WaqfAsset.fromMap(assetId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get asset")
        }
    }

    override suspend fun getAllAssets(): Resource<List<WaqfAsset>> {
        return try {
            val snapshot = assetsCollection.get().await()
            val assets = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
            }
            Resource.Success(assets)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get assets")
        }
    }

    override suspend fun getAssetsByTrustee(trusteeId: String): Resource<List<WaqfAsset>> {
        return try {
            val snapshot = assetsCollection
                .whereEqualTo("trusteeId", trusteeId)
                .get()
                .await()
            val assets = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
            }
            Resource.Success(assets)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get assets")
        }
    }

    override suspend fun getActiveAssets(): Resource<List<WaqfAsset>> {
        return try {
            Log.d(TAG, "=== FIREBASE GET ACTIVE ASSETS ===")
            Log.d(TAG, "Querying collection: ${Constants.COLLECTION_WAQF_ASSETS}")
            Log.d(TAG, "Filter: status = ${AssetStatus.ACTIVE.name}")
            val snapshot = assetsCollection
                .whereEqualTo("status", AssetStatus.ACTIVE.name)
                .get()
                .await()
            Log.d(TAG, "Query returned ${snapshot.documents.size} documents")
            val assets = snapshot.documents.mapNotNull { doc ->
                Log.d(TAG, "Processing doc ID: ${doc.id}, data: ${doc.data}")
                doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
            }
            Log.d(TAG, "Parsed ${assets.size} WaqfAsset objects")
            assets.forEach { asset ->
                Log.d(TAG, "Asset: id=${asset.id}, name=${asset.name}, status=${asset.status}, categories=${asset.beneficiaryCategories}")
            }
            Resource.Success(assets)
        } catch (e: Exception) {
            Log.e(TAG, "FIREBASE GET ACTIVE ASSETS FAILED: ${e.message}", e)
            Resource.Error(e.message ?: "Failed to get assets")
        }
    }

    override suspend fun updateAssetStatus(assetId: String, status: AssetStatus): Resource<Unit> {
        return try {
            assetsCollection.document(assetId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update asset status")
        }
    }

    override suspend fun updateDonationTotal(assetId: String, amount: Double): Resource<Unit> {
        return try {
            assetsCollection.document(assetId)
                .update(
                    mapOf(
                        "totalDonationsReceived" to FieldValue.increment(amount),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update donation total")
        }
    }

    override suspend fun updateDistributionTotal(assetId: String, amount: Double): Resource<Unit> {
        return try {
            assetsCollection.document(assetId)
                .update(
                    mapOf(
                        "totalDistributed" to FieldValue.increment(amount),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update distribution total")
        }
    }

    override fun observeAllAssets(): Flow<List<WaqfAsset>> = callbackFlow {
        val listener = assetsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val assets = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(assets)
            }
        awaitClose { listener.remove() }
    }

    override fun observeActiveAssets(): Flow<List<WaqfAsset>> = callbackFlow {
        Log.d(TAG, "=== OBSERVE ACTIVE ASSETS - Real-time listener started ===")
        val listener = assetsCollection
            .whereEqualTo("status", AssetStatus.ACTIVE.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Real-time listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val assets = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
                } ?: emptyList()
                Log.d(TAG, "Real-time update received: ${assets.size} active assets")
                trySend(assets)
            }
        awaitClose {
            Log.d(TAG, "Real-time listener removed")
            listener.remove()
        }
    }

    override fun observeAssetsByTrustee(trusteeId: String): Flow<List<WaqfAsset>> = callbackFlow {
        val listener = assetsCollection
            .whereEqualTo("trusteeId", trusteeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val assets = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { WaqfAsset.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(assets)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAsset(assetId: String): Flow<WaqfAsset?> = callbackFlow {
        val listener = assetsCollection.document(assetId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val asset = snapshot?.data?.let { WaqfAsset.fromMap(assetId, it) }
                trySend(asset)
            }
        awaitClose { listener.remove() }
    }
}
