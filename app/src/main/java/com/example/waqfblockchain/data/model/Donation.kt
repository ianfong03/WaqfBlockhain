package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class PaymentMethod {
    BANK_TRANSFER,
    CREDIT_CARD,
    E_WALLET,
    CASH
}

enum class DonationStatus {
    PENDING,
    CONFIRMED,
    FAILED,
    REFUNDED
}

data class Donation(
    @DocumentId
    val id: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val waqfAssetId: String = "",
    val waqfAssetName: String = "",
    val amount: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.BANK_TRANSFER,
    val status: DonationStatus = DonationStatus.PENDING,
    val transactionId: String = "",
    val isAnonymous: Boolean = false,
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val confirmedAt: Long? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "donorId" to donorId,
        "donorName" to donorName,
        "waqfAssetId" to waqfAssetId,
        "waqfAssetName" to waqfAssetName,
        "amount" to amount,
        "paymentMethod" to paymentMethod.name,
        "status" to status.name,
        "transactionId" to transactionId,
        "isAnonymous" to isAnonymous,
        "message" to message,
        "createdAt" to createdAt,
        "confirmedAt" to confirmedAt
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Donation {
            return Donation(
                id = id,
                donorId = map["donorId"] as? String ?: "",
                donorName = map["donorName"] as? String ?: "",
                waqfAssetId = map["waqfAssetId"] as? String ?: "",
                waqfAssetName = map["waqfAssetName"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                paymentMethod = try {
                    PaymentMethod.valueOf(map["paymentMethod"] as? String ?: "BANK_TRANSFER")
                } catch (e: Exception) {
                    PaymentMethod.BANK_TRANSFER
                },
                status = try {
                    DonationStatus.valueOf(map["status"] as? String ?: "PENDING")
                } catch (e: Exception) {
                    DonationStatus.PENDING
                },
                transactionId = map["transactionId"] as? String ?: "",
                isAnonymous = map["isAnonymous"] as? Boolean ?: false,
                message = map["message"] as? String ?: "",
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                confirmedAt = map["confirmedAt"] as? Long
            )
        }
    }
}
