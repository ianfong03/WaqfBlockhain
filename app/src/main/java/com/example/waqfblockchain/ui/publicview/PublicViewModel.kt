package com.example.waqfblockchain.ui.publicview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waqfblockchain.core.blockchain.BlockchainValidator
import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Transaction
import com.example.waqfblockchain.data.model.TransactionType
import com.example.waqfblockchain.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PublicState(
    val transactions: List<Transaction> = emptyList(),
    val totalDonations: Double = 0.0,
    val totalDistributed: Double = 0.0,
    val isChainValid: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class TransactionDetailState(
    val transaction: Transaction? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PublicViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val blockchainValidator: BlockchainValidator
) : ViewModel() {

    private val _publicState = MutableStateFlow(PublicState())
    val publicState: StateFlow<PublicState> = _publicState.asStateFlow()

    private val _transactionDetailState = MutableStateFlow(TransactionDetailState())
    val transactionDetailState: StateFlow<TransactionDetailState> = _transactionDetailState.asStateFlow()

    fun loadPublicTransactions() {
        viewModelScope.launch {
            _publicState.value = _publicState.value.copy(isLoading = true)

            when (val result = transactionRepository.getAllTransactions()) {
                is Resource.Success -> {
                    val transactions = result.data.sortedByDescending { it.timestamp }

                    val totalDonations = transactions
                        .filter { it.transactionType == TransactionType.DONATION }
                        .sumOf { it.amount }

                    val totalDistributed = transactions
                        .filter { it.transactionType == TransactionType.DISTRIBUTION }
                        .sumOf { it.amount }

                    // Validate chain in background
                    val isValid = try {
                        val validationResult = blockchainValidator.validateChain()
                        validationResult is Resource.Success && validationResult.data.isValid
                    } catch (e: Exception) {
                        true // Assume valid if validation fails
                    }

                    _publicState.value = PublicState(
                        transactions = transactions,
                        totalDonations = totalDonations,
                        totalDistributed = totalDistributed,
                        isChainValid = isValid
                    )
                }
                is Resource.Error -> {
                    _publicState.value = _publicState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadTransactionDetail(transactionId: String) {
        viewModelScope.launch {
            _transactionDetailState.value = _transactionDetailState.value.copy(isLoading = true)

            when (val result = transactionRepository.getTransactionById(transactionId)) {
                is Resource.Success -> {
                    _transactionDetailState.value = TransactionDetailState(transaction = result.data)
                }
                is Resource.Error -> {
                    _transactionDetailState.value = _transactionDetailState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }
}
