package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.RegistrationStatus
import com.example.waqfblockchain.data.model.TrusteeRegistration
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TrusteeRegistrationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : TrusteeRegistrationRepository {

    private val registrationsCollection = firestore.collection(Constants.COLLECTION_TRUSTEE_REGISTRATIONS)

    override suspend fun createRegistration(registration: TrusteeRegistration): Resource<String> {
        return try {
            val docRef = registrationsCollection.document()
            val newRegistration = registration.copy(id = docRef.id)
            docRef.set(newRegistration.toMap()).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create registration")
        }
    }

    override suspend fun deleteRegistration(registrationId: String): Resource<Unit> {
        return try {
            registrationsCollection.document(registrationId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete registration")
        }
    }

    override suspend fun getRegistrationById(registrationId: String): Resource<TrusteeRegistration?> {
        return try {
            val doc = registrationsCollection.document(registrationId).get().await()
            if (doc.exists()) {
                Resource.Success(TrusteeRegistration.fromMap(registrationId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get registration")
        }
    }

    override suspend fun getRegistrationByUserId(userId: String): Resource<TrusteeRegistration?> {
        return try {
            val snapshot = registrationsCollection
                .whereEqualTo("userId", userId)
                .limit(1)
                .get()
                .await()
            val registration = snapshot.documents.firstOrNull()?.let { doc ->
                doc.data?.let { TrusteeRegistration.fromMap(doc.id, it) }
            }
            Resource.Success(registration)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get registration")
        }
    }

    override suspend fun getAllRegistrations(): Resource<List<TrusteeRegistration>> {
        return try {
            val snapshot = registrationsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val registrations = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { TrusteeRegistration.fromMap(doc.id, it) }
            }
            Resource.Success(registrations)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get registrations")
        }
    }

    override suspend fun getPendingRegistrations(): Resource<List<TrusteeRegistration>> {
        return try {
            val snapshot = registrationsCollection
                .whereEqualTo("status", RegistrationStatus.PENDING.name)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
            val registrations = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { TrusteeRegistration.fromMap(doc.id, it) }
            }
            Resource.Success(registrations)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get pending registrations")
        }
    }

    override suspend fun updateRegistrationStatus(
        registrationId: String,
        status: RegistrationStatus,
        reviewedBy: String?,
        reviewerName: String?,
        reviewNotes: String?
    ): Resource<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>(
                "status" to status.name,
                "reviewedAt" to System.currentTimeMillis()
            )
            reviewedBy?.let { updates["reviewedBy"] = it }
            reviewerName?.let { updates["reviewerName"] = it }
            reviewNotes?.let { updates["reviewNotes"] = it }

            registrationsCollection.document(registrationId)
                .update(updates)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update registration status")
        }
    }

    override fun observePendingRegistrations(): Flow<List<TrusteeRegistration>> = callbackFlow {
        val listener = registrationsCollection
            .whereEqualTo("status", RegistrationStatus.PENDING.name)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val registrations = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { TrusteeRegistration.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(registrations)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAllRegistrations(): Flow<List<TrusteeRegistration>> = callbackFlow {
        val listener = registrationsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val registrations = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { TrusteeRegistration.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(registrations)
            }
        awaitClose { listener.remove() }
    }
}
