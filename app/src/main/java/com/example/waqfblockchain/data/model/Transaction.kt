package com.example.waqfblockchain.data.model

import com.google.firebase.firestore.DocumentId

enum class TransactionType {
    DONATION,
    DISTRIBUTION,
    ASSET_CREATION,
    ASSET_UPDATE,
    USER_REGISTRATION,
    TRUSTEE_APPROVAL
}

data class Transaction(
    @DocumentId
    val id: String = "",
    val previousHash: String = "",
    val currentHash: String = "",
    val transactionType: TransactionType = TransactionType.DONATION,
    val referenceId: String = "",
    val fromUserId: String = "",
    val fromUserName: String = "",
    val toUserId: String = "",
    val toUserName: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val nonce: Long = 0,
    val blockNumber: Long = 0
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "previousHash" to previousHash,
        "currentHash" to currentHash,
        "transactionType" to transactionType.name,
        "referenceId" to referenceId,
        "fromUserId" to fromUserId,
        "fromUserName" to fromUserName,
        "toUserId" to toUserId,
        "toUserName" to toUserName,
        "amount" to amount,
        "description" to description,
        "timestamp" to timestamp,
        "nonce" to nonce,
        "blockNumber" to blockNumber
    )

    fun getDataForHashing(): String {
        return "$previousHash|$transactionType|$referenceId|$fromUserId|$toUserId|$amount|$timestamp|$nonce|$blockNumber"
    }

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Transaction {
            return Transaction(
                id = id,
                previousHash = map["previousHash"] as? String ?: "",
                currentHash = map["currentHash"] as? String ?: "",
                transactionType = try {
                    TransactionType.valueOf(map["transactionType"] as? String ?: "DONATION")
                } catch (e: Exception) {
                    TransactionType.DONATION
                },
                referenceId = map["referenceId"] as? String ?: "",
                fromUserId = map["fromUserId"] as? String ?: "",
                fromUserName = map["fromUserName"] as? String ?: "",
                toUserId = map["toUserId"] as? String ?: "",
                toUserName = map["toUserName"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                description = map["description"] as? String ?: "",
                timestamp = map["timestamp"] as? Long ?: System.currentTimeMillis(),
                nonce = map["nonce"] as? Long ?: 0,
                blockNumber = map["blockNumber"] as? Long ?: 0
            )
        }
    }
}
