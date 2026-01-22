package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    FULFILLED
}

data class BenefitRequest(
    @DocumentId
    val id: String = "",
    val beneficiaryId: String = "",
    val beneficiaryName: String = "",
    val waqfAssetId: String = "",
    val waqfAssetName: String = "",
    val requestType: DistributionType = DistributionType.CASH,
    val requestedAmount: Double = 0.0,
    val reason: String = "",
    val status: RequestStatus = RequestStatus.PENDING,
    val distributionId: String? = null,
    val reviewedBy: String? = null,
    val reviewerName: String? = null,
    val reviewNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "beneficiaryId" to beneficiaryId,
        "beneficiaryName" to beneficiaryName,
        "waqfAssetId" to waqfAssetId,
        "waqfAssetName" to waqfAssetName,
        "requestType" to requestType.name,
        "requestedAmount" to requestedAmount,
        "reason" to reason,
        "status" to status.name,
        "distributionId" to distributionId,
        "reviewedBy" to reviewedBy,
        "reviewerName" to reviewerName,
        "reviewNotes" to reviewNotes,
        "createdAt" to createdAt,
        "reviewedAt" to reviewedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): BenefitRequest {
            return BenefitRequest(
                id = id,
                beneficiaryId = map["beneficiaryId"] as? String ?: "",
                beneficiaryName = map["beneficiaryName"] as? String ?: "",
                waqfAssetId = map["waqfAssetId"] as? String ?: "",
                waqfAssetName = map["waqfAssetName"] as? String ?: "",
                requestType = try {
                    DistributionType.valueOf(map["requestType"] as? String ?: "CASH")
                } catch (e: Exception) {
                    DistributionType.CASH
                },
                requestedAmount = (map["requestedAmount"] as? Number)?.toDouble() ?: 0.0,
                reason = map["reason"] as? String ?: "",
                status = try {
                    RequestStatus.valueOf(map["status"] as? String ?: "PENDING")
                } catch (e: Exception) {
                    RequestStatus.PENDING
                },
                distributionId = map["distributionId"] as? String,
                reviewedBy = map["reviewedBy"] as? String,
                reviewerName = map["reviewerName"] as? String,
                reviewNotes = map["reviewNotes"] as? String,
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                reviewedAt = map["reviewedAt"] as? Long
            )
        }
    }
}
