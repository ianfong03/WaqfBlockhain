package com.example.waqfblockchain.core.init

import android.util.Log
import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminSeeder @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "AdminSeeder"
    }

    suspend fun ensureAdminExists() {
        try {
            // Don't interfere if user is already logged in
            if (firebaseAuth.currentUser != null) {
                Log.d(TAG, "User already logged in, skipping admin seeding")
                return
            }

            // Check if admin already exists in Firestore
            val adminQuery = try {
                firestore.collection(Constants.COLLECTION_USERS)
                    .whereEqualTo("email", Constants.FIXED_ADMIN_EMAIL)
                    .get()
                    .await()
            } catch (e: Exception) {
                Log.e(TAG, "Network error checking admin: ${e.message}")
                return // Don't block app startup on network issues
            }

            if (adminQuery.documents.isNotEmpty()) {
                Log.d(TAG, "Fixed admin account already exists")
                return
            }

            // Try to create admin in Firebase Auth
            val authResult = try {
                firebaseAuth.createUserWithEmailAndPassword(
                    Constants.FIXED_ADMIN_EMAIL,
                    Constants.FIXED_ADMIN_PASSWORD
                ).await()
            } catch (e: Exception) {
                // Admin might exist in Auth but not in Firestore, try to sign in
                Log.d(TAG, "Admin may already exist in Auth, attempting sign in: ${e.message}")
                try {
                    firebaseAuth.signInWithEmailAndPassword(
                        Constants.FIXED_ADMIN_EMAIL,
                        Constants.FIXED_ADMIN_PASSWORD
                    ).await()
                } catch (signInError: Exception) {
                    Log.e(TAG, "Failed to sign in as admin: ${signInError.message}")
                    return
                }
            }

            val adminUid = firebaseAuth.currentUser?.uid ?: return

            // Create admin user document in Firestore
            val adminUser = User(
                id = adminUid,
                email = Constants.FIXED_ADMIN_EMAIL,
                displayName = Constants.FIXED_ADMIN_DISPLAY_NAME,
                role = UserRole.ADMIN,
                isActive = true,
                isApproved = true
            )

            try {
                firestore.collection(Constants.COLLECTION_USERS)
                    .document(adminUid)
                    .set(adminUser.toMap())
                    .await()
                Log.d(TAG, "Fixed admin account created successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to create admin in Firestore: ${e.message}")
            }

            // Sign out so user can log in normally
            firebaseAuth.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Error ensuring admin exists: ${e.message}")
            // Don't crash the app, just log the error
        }
    }

    fun isFixedAdmin(email: String?): Boolean {
        return email == Constants.FIXED_ADMIN_EMAIL
    }

    fun isFixedAdminById(userId: String, userEmail: String?): Boolean {
        return userEmail == Constants.FIXED_ADMIN_EMAIL
    }
}
