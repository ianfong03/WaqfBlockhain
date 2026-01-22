package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class RegistrationStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class TrusteeRegistration(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val organization: String = "",
    val experience: String = "",
    val status: RegistrationStatus = RegistrationStatus.PENDING,
    val reviewedBy: String? = null,
    val reviewerName: String? = null,
    val reviewNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "email" to email,
        "displayName" to displayName,
        "phoneNumber" to phoneNumber,
        "address" to address,
        "organization" to organization,
        "experience" to experience,
        "status" to status.name,
        "reviewedBy" to reviewedBy,
        "reviewerName" to reviewerName,
        "reviewNotes" to reviewNotes,
        "createdAt" to createdAt,
        "reviewedAt" to reviewedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): TrusteeRegistration {
            return TrusteeRegistration(
                id = id,
                userId = map["userId"] as? String ?: "",
                email = map["email"] as? String ?: "",
                displayName = map["displayName"] as? String ?: "",
                phoneNumber = map["phoneNumber"] as? String ?: "",
                address = map["address"] as? String ?: "",
                organization = map["organization"] as? String ?: "",
                experience = map["experience"] as? String ?: "",
                status = try {
                    RegistrationStatus.valueOf(map["status"] as? String ?: "PENDING")
                } catch (e: Exception) {
                    RegistrationStatus.PENDING
                },
                reviewedBy = map["reviewedBy"] as? String,
                reviewerName = map["reviewerName"] as? String,
                reviewNotes = map["reviewNotes"] as? String,
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                reviewedAt = map["reviewedAt"] as? Long
            )
        }
    }
}
