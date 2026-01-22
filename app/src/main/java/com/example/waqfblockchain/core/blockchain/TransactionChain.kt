package com.example.waqfblockchain.core.blockchain

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Transaction
import com.example.waqfblockchain.data.model.TransactionType
import com.example.waqfblockchain.data.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionChain @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val hashGenerator: HashGenerator
) {

    suspend fun createTransaction(
        transactionType: TransactionType,
        referenceId: String,
        fromUserId: String,
        fromUserName: String,
        toUserId: String,
        toUserName: String,
        amount: Double,
        description: String
    ): Resource<Transaction> {
        return try {
            val latestTransactionResult = transactionRepository.getLatestTransaction()
            val (previousHash, blockNumber) = when (latestTransactionResult) {
                is Resource.Success -> {
                    val latest = latestTransactionResult.data
                    if (latest != null) {
                        Pair(latest.currentHash, latest.blockNumber + 1)
                    } else {
                        Pair(Constants.GENESIS_HASH, Constants.GENESIS_BLOCK_NUMBER + 1)
                    }
                }
                is Resource.Error -> return Resource.Error(latestTransactionResult.message)
                is Resource.Loading -> return Resource.Error("Unexpected loading state")
            }

            val timestamp = System.currentTimeMillis()
            val nonce = generateNonce()

            val currentHash = hashGenerator.generateTransactionHash(
                previousHash = previousHash,
                transactionType = transactionType.name,
                referenceId = referenceId,
                fromUserId = fromUserId,
                toUserId = toUserId,
                amount = amount,
                timestamp = timestamp,
                nonce = nonce,
                blockNumber = blockNumber
            )

            val transaction = Transaction(
                previousHash = previousHash,
                currentHash = currentHash,
                transactionType = transactionType,
                referenceId = referenceId,
                fromUserId = fromUserId,
                fromUserName = fromUserName,
                toUserId = toUserId,
                toUserName = toUserName,
                amount = amount,
                description = description,
                timestamp = timestamp,
                nonce = nonce,
                blockNumber = blockNumber
            )

            val createResult = transactionRepository.createTransaction(transaction)
            when (createResult) {
                is Resource.Success -> Resource.Success(transaction.copy(id = createResult.data))
                is Resource.Error -> Resource.Error(createResult.message)
                is Resource.Loading -> Resource.Error("Unexpected loading state")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create transaction")
        }
    }

    private fun generateNonce(): Long {
        return (Math.random() * Long.MAX_VALUE).toLong()
    }

    suspend fun getChainLength(): Long {
        return when (val result = transactionRepository.getTransactionCount()) {
            is Resource.Success -> result.data
            else -> 0L
        }
    }
}
