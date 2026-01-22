package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Constants
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Transaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : TransactionRepository {

    private val transactionsCollection = firestore.collection(Constants.COLLECTION_TRANSACTIONS)

    override suspend fun createTransaction(transaction: Transaction): Resource<String> {
        return try {
            val docRef = transactionsCollection.document()
            val newTransaction = transaction.copy(id = docRef.id)
            docRef.set(newTransaction.toMap()).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create transaction")
        }
    }

    override suspend fun getTransactionById(transactionId: String): Resource<Transaction?> {
        return try {
            val doc = transactionsCollection.document(transactionId).get().await()
            if (doc.exists()) {
                Resource.Success(Transaction.fromMap(transactionId, doc.data ?: emptyMap()))
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get transaction")
        }
    }

    override suspend fun getAllTransactions(): Resource<List<Transaction>> {
        return try {
            val snapshot = transactionsCollection
                .orderBy("blockNumber", Query.Direction.DESCENDING)
                .get()
                .await()
            val transactions = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Transaction.fromMap(doc.id, it) }
            }
            Resource.Success(transactions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get transactions")
        }
    }

    override suspend fun getLatestTransaction(): Resource<Transaction?> {
        return try {
            val snapshot = transactionsCollection
                .orderBy("blockNumber", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            val transaction = snapshot.documents.firstOrNull()?.let { doc ->
                doc.data?.let { Transaction.fromMap(doc.id, it) }
            }
            Resource.Success(transaction)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get latest transaction")
        }
    }

    override suspend fun getTransactionsByUser(userId: String): Resource<List<Transaction>> {
        return try {
            val fromUserSnapshot = transactionsCollection
                .whereEqualTo("fromUserId", userId)
                .get()
                .await()

            val toUserSnapshot = transactionsCollection
                .whereEqualTo("toUserId", userId)
                .get()
                .await()

            val transactions = (fromUserSnapshot.documents + toUserSnapshot.documents)
                .distinctBy { it.id }
                .mapNotNull { doc ->
                    doc.data?.let { Transaction.fromMap(doc.id, it) }
                }
                .sortedByDescending { it.blockNumber }

            Resource.Success(transactions)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get transactions")
        }
    }

    override suspend fun getTransactionCount(): Resource<Long> {
        return try {
            val snapshot = transactionsCollection.get().await()
            Resource.Success(snapshot.size().toLong())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get transaction count")
        }
    }

    override fun observeAllTransactions(): Flow<List<Transaction>> = callbackFlow {
        val listener = transactionsCollection
            .orderBy("blockNumber", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val transactions = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Transaction.fromMap(doc.id, it) }
                } ?: emptyList()
                trySend(transactions)
            }
        awaitClose { listener.remove() }
    }

    override fun observeLatestTransaction(): Flow<Transaction?> = callbackFlow {
        val listener = transactionsCollection
            .orderBy("blockNumber", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val transaction = snapshot?.documents?.firstOrNull()?.let { doc ->
                    doc.data?.let { Transaction.fromMap(doc.id, it) }
                }
                trySend(transaction)
            }
        awaitClose { listener.remove() }
    }
}
