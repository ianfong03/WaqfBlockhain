package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.net.UnknownHostException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val isLoggedIn: Boolean
        get() = auth.currentUser != null

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: return Resource.Error("Login failed")

            val userDoc = firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .get()
                .await()

            if (userDoc.exists()) {
                val user = User.fromMap(userId, userDoc.data ?: emptyMap())
                if (!user.isActive) {
                    auth.signOut()
                    return Resource.Error("Your account has been deactivated")
                }
                Resource.Success(user)
            } else {
                auth.signOut()
                Resource.Error("User profile not found. Please register first.")
            }
        } catch (e: FirebaseNetworkException) {
            Resource.Error("Network error. Please check your internet connection and try again.")
        } catch (e: FirebaseAuthInvalidUserException) {
            Resource.Error("No account found with this email. Please register first.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Resource.Error("Invalid email or password. Please try again.")
        } catch (e: UnknownHostException) {
            Resource.Error("Cannot connect to server. Please check your internet connection.")
        } catch (e: Exception) {
            val message = when {
                e.message?.contains("network", ignoreCase = true) == true ->
                    "Network error. Please check your internet connection."
                e.message?.contains("password", ignoreCase = true) == true ->
                    "Invalid password. Please try again."
                e.message?.contains("user", ignoreCase = true) == true ->
                    "No account found with this email."
                else -> e.message ?: "Login failed. Please try again."
            }
            Resource.Error(message)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        phoneNumber: String,
        address: String
    ): Resource<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: return Resource.Error("Registration failed")

            val isApproved = role != UserRole.TRUSTEE

            val user = User(
                id = userId,
                email = email,
                displayName = displayName,
                role = role,
                phoneNumber = phoneNumber,
                address = address,
                isActive = true,
                isApproved = isApproved,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .set(user.toMap())
                .await()

            Resource.Success(user)
        } catch (e: FirebaseNetworkException) {
            Resource.Error("Network error. Please check your internet connection and try again.")
        } catch (e: FirebaseAuthUserCollisionException) {
            Resource.Error("An account with this email already exists. Please login instead.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Resource.Error("Invalid email format. Please enter a valid email address.")
        } catch (e: UnknownHostException) {
            Resource.Error("Cannot connect to server. Please check your internet connection.")
        } catch (e: Exception) {
            val message = when {
                e.message?.contains("network", ignoreCase = true) == true ->
                    "Network error. Please check your internet connection."
                e.message?.contains("email", ignoreCase = true) == true ->
                    "Invalid email or email already in use."
                e.message?.contains("password", ignoreCase = true) == true ->
                    "Password must be at least 6 characters."
                else -> e.message ?: "Registration failed. Please try again."
            }
            Resource.Error(message)
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }

    override suspend fun getCurrentUser(): Resource<User?> {
        return try {
            val userId = currentUserId ?: return Resource.Success(null)

            val userDoc = firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .get()
                .await()

            if (userDoc.exists()) {
                Resource.Success(User.fromMap(userId, userDoc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get user")
        }
    }

    override fun observeAuthState(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser != null)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
}
