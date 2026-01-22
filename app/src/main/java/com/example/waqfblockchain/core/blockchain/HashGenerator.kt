package com.example.waqfblockchain.core.blockchain

import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HashGenerator @Inject constructor() {

    fun generateHash(data: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(data.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateTransactionHash(
        previousHash: String,
        transactionType: String,
        referenceId: String,
        fromUserId: String,
        toUserId: String,
        amount: Double,
        timestamp: Long,
        nonce: Long,
        blockNumber: Long
    ): String {
        val data = "$previousHash|$transactionType|$referenceId|$fromUserId|$toUserId|$amount|$timestamp|$nonce|$blockNumber"
        return generateHash(data)
    }

    fun verifyHash(data: String, expectedHash: String): Boolean {
        return generateHash(data) == expectedHash
    }
}
