package com.example.waqfblockchain.core.blockchain

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Transaction
import com.example.waqfblockchain.data.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton

data class ValidationResult(
    val isValid: Boolean,
    val totalTransactions: Int,
    val validTransactions: Int,
    val invalidTransactions: List<InvalidTransaction> = emptyList()
)

data class InvalidTransaction(
    val transactionId: String,
    val blockNumber: Long,
    val reason: String
)

@Singleton
class BlockchainValidator @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val hashGenerator: HashGenerator
) {

    suspend fun validateChain(): Resource<ValidationResult> {
        return try {
            when (val result = transactionRepository.getAllTransactions()) {
                is Resource.Success -> {
                    val transactions = result.data.sortedBy { it.blockNumber }
                    validateTransactions(transactions)
                }
                is Resource.Error -> Resource.Error(result.message)
                is Resource.Loading -> Resource.Error("Unexpected loading state")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to validate chain")
        }
    }

    private fun validateTransactions(transactions: List<Transaction>): Resource<ValidationResult> {
        if (transactions.isEmpty()) {
            return Resource.Success(
                ValidationResult(
                    isValid = true,
                    totalTransactions = 0,
                    validTransactions = 0
                )
            )
        }

        val invalidTransactions = mutableListOf<InvalidTransaction>()
        var previousHash = Constants.GENESIS_HASH

        for ((index, transaction) in transactions.withIndex()) {
            // Validate previous hash linkage
            if (transaction.previousHash != previousHash) {
                invalidTransactions.add(
                    InvalidTransaction(
                        transactionId = transaction.id,
                        blockNumber = transaction.blockNumber,
                        reason = "Previous hash mismatch. Expected: $previousHash, Found: ${transaction.previousHash}"
                    )
                )
            }

            // Validate current hash integrity
            val calculatedHash = hashGenerator.generateTransactionHash(
                previousHash = transaction.previousHash,
                transactionType = transaction.transactionType.name,
                referenceId = transaction.referenceId,
                fromUserId = transaction.fromUserId,
                toUserId = transaction.toUserId,
                amount = transaction.amount,
                timestamp = transaction.timestamp,
                nonce = transaction.nonce,
                blockNumber = transaction.blockNumber
            )

            if (transaction.currentHash != calculatedHash) {
                invalidTransactions.add(
                    InvalidTransaction(
                        transactionId = transaction.id,
                        blockNumber = transaction.blockNumber,
                        reason = "Hash integrity check failed. Data may have been tampered."
                    )
                )
            }

            // Validate block number sequence
            val expectedBlockNumber = if (index == 0) 1L else transactions[index - 1].blockNumber + 1
            if (transaction.blockNumber != expectedBlockNumber) {
                invalidTransactions.add(
                    InvalidTransaction(
                        transactionId = transaction.id,
                        blockNumber = transaction.blockNumber,
                        reason = "Block number sequence error. Expected: $expectedBlockNumber, Found: ${transaction.blockNumber}"
                    )
                )
            }

            previousHash = transaction.currentHash
        }

        val validCount = transactions.size - invalidTransactions.size

        return Resource.Success(
            ValidationResult(
                isValid = invalidTransactions.isEmpty(),
                totalTransactions = transactions.size,
                validTransactions = validCount,
                invalidTransactions = invalidTransactions
            )
        )
    }

    fun validateSingleTransaction(transaction: Transaction, expectedPreviousHash: String): Boolean {
        // Check previous hash
        if (transaction.previousHash != expectedPreviousHash) {
            return false
        }

        // Calculate and verify hash
        val calculatedHash = hashGenerator.generateTransactionHash(
            previousHash = transaction.previousHash,
            transactionType = transaction.transactionType.name,
            referenceId = transaction.referenceId,
            fromUserId = transaction.fromUserId,
            toUserId = transaction.toUserId,
            amount = transaction.amount,
            timestamp = transaction.timestamp,
            nonce = transaction.nonce,
            blockNumber = transaction.blockNumber
        )

        return transaction.currentHash == calculatedHash
    }
}
