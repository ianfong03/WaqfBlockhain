package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class AssetType {
    PROPERTY,
    LAND,
    BUILDING,
    CASH_FUND
}

enum class AssetStatus {
    ACTIVE,
    INACTIVE,
    PENDING_APPROVAL
}

data class WaqfAsset(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val type: AssetType = AssetType.CASH_FUND,
    val location: String = "",
    val estimatedValue: Double = 0.0,
    val status: AssetStatus = AssetStatus.ACTIVE,
    val trusteeId: String = "",
    val trusteeName: String = "",
    val totalDonationsReceived: Double = 0.0,
    val totalDistributed: Double = 0.0,
    val beneficiaryCategories: List<BeneficiaryCategory> = emptyList(),
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val availableBalance: Double
        get() = totalDonationsReceived - totalDistributed

    fun toMap(): Map<String, Any?> = mapOf(
        "name" to name,
        "description" to description,
        "type" to type.name,
        "location" to location,
        "estimatedValue" to estimatedValue,
        "status" to status.name,
        "trusteeId" to trusteeId,
        "trusteeName" to trusteeName,
        "totalDonationsReceived" to totalDonationsReceived,
        "totalDistributed" to totalDistributed,
        "beneficiaryCategories" to beneficiaryCategories.map { it.name },
        "imageUrl" to imageUrl,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): WaqfAsset {
            return WaqfAsset(
                id = id,
                name = map["name"] as? String ?: "",
                description = map["description"] as? String ?: "",
                type = try {
                    AssetType.valueOf(map["type"] as? String ?: "CASH_FUND")
                } catch (e: Exception) {
                    AssetType.CASH_FUND
                },
                location = map["location"] as? String ?: "",
                estimatedValue = (map["estimatedValue"] as? Number)?.toDouble() ?: 0.0,
                status = try {
                    AssetStatus.valueOf(map["status"] as? String ?: "ACTIVE")
                } catch (e: Exception) {
                    AssetStatus.ACTIVE
                },
                trusteeId = map["trusteeId"] as? String ?: "",
                trusteeName = map["trusteeName"] as? String ?: "",
                totalDonationsReceived = (map["totalDonationsReceived"] as? Number)?.toDouble() ?: 0.0,
                totalDistributed = (map["totalDistributed"] as? Number)?.toDouble() ?: 0.0,
                beneficiaryCategories = (map["beneficiaryCategories"] as? List<*>)?.mapNotNull {
                    try {
                        BeneficiaryCategory.valueOf(it as String)
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList(),
                imageUrl = map["imageUrl"] as? String ?: "",
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                updatedAt = map["updatedAt"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}
