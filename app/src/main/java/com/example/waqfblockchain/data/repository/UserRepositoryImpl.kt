package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val usersCollection = firestore.collection(Constants.COLLECTION_USERS)

    private fun isFixedAdmin(email: String?): Boolean {
        return email == Constants.FIXED_ADMIN_EMAIL
    }

    private suspend fun isFixedAdminById(userId: String): Boolean {
        return try {
            val doc = usersCollection.document(userId).get().await()
            val email = doc.data?.get("email") as? String
            isFixedAdmin(email)
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getUserById(userId: String): Resource<User?> {
        return try {
            val doc = usersCollection.document(userId).get().await()
            if (doc.exists()) {
                Resource.Success(User.fromMap(userId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get user")
        }
    }

    override suspend fun getAllUsers(): Resource<List<User>> {
        return try {
            val snapshot = usersCollection.get().await()
            val users = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { User.fromMap(doc.id, it) }
            }
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get users")
        }
    }

    override suspend fun getUsersByRole(role: UserRole): Resource<List<User>> {
        return try {
            val snapshot = usersCollection
                .whereEqualTo("role", role.name)
                .get()
                .await()
            val users = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { User.fromMap(doc.id, it) }
            }
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get users")
        }
    }

    override suspend fun updateUser(user: User): Resource<Unit> {
        return try {
            // Protect fixed admin from role changes or deactivation
            if (isFixedAdmin(user.email)) {
                if (user.role != UserRole.ADMIN) {
                    return Resource.Error("Cannot change the role of the system administrator")
                }
                if (!user.isActive) {
                    return Resource.Error("Cannot deactivate the system administrator account")
                }
            }

            usersCollection.document(user.id)
                .set(user.copy(updatedAt = System.currentTimeMillis()).toMap())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update user")
        }
    }

    override suspend fun deleteUser(userId: String): Resource<Unit> {
        return try {
            // Prevent deletion of fixed admin
            if (isFixedAdminById(userId)) {
                return Resource.Error("Cannot delete admin account")
            }
            usersCollection.document(userId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete user")
        }
    }

    override suspend fun activateUser(userId: String): Resource<Unit> {
        return try {
            usersCollection.document(userId)
                .update(
                    mapOf(
                        "isActive" to true,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to activate user")
        }
    }

    override suspend fun deactivateUser(userId: String): Resource<Unit> {
        return try {
            // Protect fixed admin from being deactivated
            if (isFixedAdminById(userId)) {
                return Resource.Error("Cannot deactivate the system administrator account")
            }

            usersCollection.document(userId)
                .update(
                    mapOf(
                        "isActive" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to deactivate user")
        }
    }

    override suspend fun approveUser(userId: String): Resource<Unit> {
        return try {
            usersCollection.document(userId)
                .update(
                    mapOf(
                        "isApproved" to true,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to approve user")
        }
    }

    override suspend fun updateBeneficiaryBalance(userId: String, amount: Double): Resource<Unit> {
        return try {
            usersCollection.document(userId)
                .update(
                    mapOf(
                        "balance" to FieldValue.increment(amount),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update beneficiary balance")
        }
    }

    override suspend fun updateDonorTotalDonated(userId: String, amount: Double): Resource<Unit> {
        return try {
            usersCollection.document(userId)
                .update(
                    mapOf(
                        "totalDonated" to FieldValue.increment(amount),
                        "donationCount" to FieldValue.increment(1),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update donor total donated")
        }
    }

    override suspend fun updateTrusteeTotalDistributed(userId: String, amount: Double): Resource<Unit> {
        return try {
            usersCollection.document(userId)
                .update(
                    mapOf(
                        "totalDistributed" to FieldValue.increment(amount),
                        "distributionCount" to FieldValue.increment(1),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update trustee total distributed")
        }
    }

    override fun observeUser(userId: String): Flow<User?> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val user = snapshot?.data?.let { User.fromMap(userId, it) }
                trySend(user)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = usersCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val users = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { User.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(users)
            }
        awaitClose { listener.remove() }
    }
}
