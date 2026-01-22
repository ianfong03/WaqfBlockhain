package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Donation
import com.example.waqfblockchain.data.model.DonationStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DonationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : DonationRepository {

    private val donationsCollection = firestore.collection(Constants.COLLECTION_DONATIONS)

    override suspend fun createDonation(donation: Donation): Resource<String> {
        return try {
            val docRef = donationsCollection.document()
            val newDonation = donation.copy(id = docRef.id)
            docRef.set(newDonation.toMap()).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create donation")
        }
    }

    override suspend fun updateDonation(donation: Donation): Resource<Unit> {
        return try {
            donationsCollection.document(donation.id)
                .set(donation.toMap())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update donation")
        }
    }

    override suspend fun deleteDonation(donationId: String): Resource<Unit> {
        return try {
            donationsCollection.document(donationId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete donation")
        }
    }

    override suspend fun getDonationById(donationId: String): Resource<Donation?> {
        return try {
            val doc = donationsCollection.document(donationId).get().await()
            if (doc.exists()) {
                Resource.Success(Donation.fromMap(donationId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get donation")
        }
    }

    override suspend fun getAllDonations(): Resource<List<Donation>> {
        return try {
            val snapshot = donationsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val donations = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Donation.fromMap(doc.id, it) }
            }
            Resource.Success(donations)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get donations")
        }
    }

    override suspend fun getDonationsByDonor(donorId: String): Resource<List<Donation>> {
        return try {
            val snapshot = try {
                donationsCollection
                    .whereEqualTo("donorId", donorId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
            } catch (indexError: Exception) {
                // Fallback: fetch without ordering if composite index doesn't exist
                donationsCollection
                    .whereEqualTo("donorId", donorId)
                    .get()
                    .await()
            }
            val donations = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Donation.fromMap(doc.id, it) }
            }.sortedByDescending { it.createdAt }
            Resource.Success(donations)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get donations")
        }
    }

    override suspend fun getDonationsByAsset(assetId: String): Resource<List<Donation>> {
        return try {
            val snapshot = try {
                donationsCollection
                    .whereEqualTo("waqfAssetId", assetId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
            } catch (indexError: Exception) {
                donationsCollection
                    .whereEqualTo("waqfAssetId", assetId)
                    .get()
                    .await()
            }
            val donations = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Donation.fromMap(doc.id, it) }
            }.sortedByDescending { it.createdAt }
            Resource.Success(donations)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get donations")
        }
    }

    override suspend fun updateDonationStatus(
        donationId: String,
        status: DonationStatus,
        transactionId: String?
    ): Resource<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>(
                "status" to status.name
            )
            if (status == DonationStatus.CONFIRMED) {
                updates["confirmedAt"] = System.currentTimeMillis()
            }
            if (transactionId != null) {
                updates["transactionId"] = transactionId
            }
            donationsCollection.document(donationId)
                .update(updates)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update donation status")
        }
    }

    override fun observeDonationsByDonor(donorId: String): Flow<List<Donation>> = callbackFlow {
        val listener = donationsCollection
            .whereEqualTo("donorId", donorId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val donations = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Donation.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(donations)
            }
        awaitClose { listener.remove() }
    }

    override fun observeDonationsByAsset(assetId: String): Flow<List<Donation>> = callbackFlow {
        val listener = donationsCollection
            .whereEqualTo("waqfAssetId", assetId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val donations = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Donation.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(donations)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAllDonations(): Flow<List<Donation>> = callbackFlow {
        val listener = donationsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val donations = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Donation.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(donations)
            }
        awaitClose { listener.remove() }
    }
}
