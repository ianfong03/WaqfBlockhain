package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class UserRole {
    ADMIN,
    TRUSTEE,
    DONOR,
    BENEFICIARY
}

enum class BeneficiaryCategory {
    POOR,
    ORPHAN,
    STUDENT,
    ELDERLY,
    DISABLED,
    GENERAL
}

data class User(
    @DocumentId
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: UserRole = UserRole.DONOR,
    val phoneNumber: String = "",
    val address: String = "",
    val isActive: Boolean = true,
    val isApproved: Boolean = true,
    val beneficiaryCategory: BeneficiaryCategory? = null,
    val assignedAssetIds: List<String> = emptyList(),
    val balance: Double = 0.0,
    val totalDonated: Double = 0.0,
    val donationCount: Int = 0,
    val totalDistributed: Double = 0.0,
    val distributionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "email" to email,
        "displayName" to displayName,
        "role" to role.name,
        "phoneNumber" to phoneNumber,
        "address" to address,
        "isActive" to isActive,
        "isApproved" to isApproved,
        "beneficiaryCategory" to beneficiaryCategory?.name,
        "assignedAssetIds" to assignedAssetIds,
        "balance" to balance,
        "totalDonated" to totalDonated,
        "donationCount" to donationCount,
        "totalDistributed" to totalDistributed,
        "distributionCount" to distributionCount,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): User {
            return User(
                id = id,
                email = map["email"] as? String ?: "",
                displayName = map["displayName"] as? String ?: "",
                role = try {
                    UserRole.valueOf(map["role"] as? String ?: "DONOR")
                } catch (e: Exception) {
                    UserRole.DONOR
                },
                phoneNumber = map["phoneNumber"] as? String ?: "",
                address = map["address"] as? String ?: "",
                isActive = map["isActive"] as? Boolean ?: true,
                isApproved = map["isApproved"] as? Boolean ?: true,
                beneficiaryCategory = (map["beneficiaryCategory"] as? String)?.let {
                    try {
                        BeneficiaryCategory.valueOf(it)
                    } catch (e: Exception) {
                        null
                    }
                },
                assignedAssetIds = (map["assignedAssetIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                balance = (map["balance"] as? Number)?.toDouble() ?: 0.0,
                totalDonated = (map["totalDonated"] as? Number)?.toDouble() ?: 0.0,
                donationCount = (map["donationCount"] as? Number)?.toInt() ?: 0,
                totalDistributed = (map["totalDistributed"] as? Number)?.toDouble() ?: 0.0,
                distributionCount = (map["distributionCount"] as? Number)?.toInt() ?: 0,
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                updatedAt = map["updatedAt"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}
