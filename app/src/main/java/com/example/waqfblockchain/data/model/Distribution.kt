package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class DistributionType {
    CASH,
    FOOD,
    EDUCATION,
    MEDICAL,
    HOUSING,
    OTHER
}

enum class DistributionStatus {
    PENDING,
    APPROVED,
    COMPLETED,
    CANCELLED
}

data class Distribution(
    @DocumentId
    val id: String = "",
    val waqfAssetId: String = "",
    val waqfAssetName: String = "",
    val trusteeId: String = "",
    val trusteeName: String = "",
    val beneficiaryId: String = "",
    val beneficiaryName: String = "",
    val amount: Double = 0.0,
    val distributionType: DistributionType = DistributionType.CASH,
    val description: String = "",
    val status: DistributionStatus = DistributionStatus.PENDING,
    val transactionId: String = "",
    val benefitRequestId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "waqfAssetId" to waqfAssetId,
        "waqfAssetName" to waqfAssetName,
        "trusteeId" to trusteeId,
        "trusteeName" to trusteeName,
        "beneficiaryId" to beneficiaryId,
        "beneficiaryName" to beneficiaryName,
        "amount" to amount,
        "distributionType" to distributionType.name,
        "description" to description,
        "status" to status.name,
        "transactionId" to transactionId,
        "benefitRequestId" to benefitRequestId,
        "createdAt" to createdAt,
        "completedAt" to completedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Distribution {
            return Distribution(
                id = id,
                waqfAssetId = map["waqfAssetId"] as? String ?: "",
                waqfAssetName = map["waqfAssetName"] as? String ?: "",
                trusteeId = map["trusteeId"] as? String ?: "",
                trusteeName = map["trusteeName"] as? String ?: "",
                beneficiaryId = map["beneficiaryId"] as? String ?: "",
                beneficiaryName = map["beneficiaryName"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                distributionType = try {
                    DistributionType.valueOf(map["distributionType"] as? String ?: "CASH")
                } catch (e: Exception) {
                    DistributionType.CASH
                },
                description = map["description"] as? String ?: "",
                status = try {
                    DistributionStatus.valueOf(map["status"] as? String ?: "PENDING")
                } catch (e: Exception) {
                    DistributionStatus.PENDING
                },
                transactionId = map["transactionId"] as? String ?: "",
                benefitRequestId = map["benefitRequestId"] as? String,
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                completedAt = map["completedAt"] as? Long
            )
        }
    }
}
