package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun createTransaction(transaction: Transaction): Resource<String>
    suspend fun getTransactionById(transactionId: String): Resource<Transaction?>
    suspend fun getAllTransactions(): Resource<List<Transaction>>
    suspend fun getLatestTransaction(): Resource<Transaction?>
    suspend fun getTransactionsByUser(userId: String): Resource<List<Transaction>>
    suspend fun getTransactionCount(): Resource<Long>
    fun observeAllTransactions(): Flow<List<Transaction>>
    fun observeLatestTransaction(): Flow<Transaction?>
}
