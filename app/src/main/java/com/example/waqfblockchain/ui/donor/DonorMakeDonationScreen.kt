package com.example.waqfblockchain.ui.donor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.data.model.PaymentMethod
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorMakeDonationScreen(
    assetId: String,
    viewModel: DonorViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onDonationComplete: () -> Unit
) {
    val makeDonationState by viewModel.makeDonationState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var amount by rememberSaveable { mutableStateOf("") }
    var selectedPaymentMethod by rememberSaveable { mutableStateOf(PaymentMethod.BANK_TRANSFER) }
    var isAnonymous by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }

    var amountError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(assetId) {
        viewModel.loadDonationData(assetId)
    }

    LaunchedEffect(makeDonationState.isSuccess) {
        if (makeDonationState.isSuccess) {
            snackbarHostState.showSnackbar("Donation successful! Thank you for your generosity.")
            viewModel.resetDonationState()
            onDonationComplete()
        }
    }

    LaunchedEffect(makeDonationState.error) {
        makeDonationState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    fun validateAndDonate() {
        amountError = null

        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            amountError = "Please enter a valid amount"
            return
        }

        viewModel.makeDonation(
            assetId = assetId,
            amount = amountValue,
            paymentMethod = selectedPaymentMethod,
            isAnonymous = isAnonymous,
            message = message
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Make Donation") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (makeDonationState.isLoading && makeDonationState.asset == null) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                makeDonationState.asset?.let { asset ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Donating to",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                WaqfTextField(
                    value = amount,
                    onValueChange = {
                        amount = it.filter { c -> c.isDigit() || c == '.' }
                        amountError = null
                    },
                    label = "Amount (RM)",
                    keyboardType = KeyboardType.Decimal,
                    isError = amountError != null,
                    errorMessage = amountError,
                    enabled = !makeDonationState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Quick amount selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    listOf("50", "100", "500", "1000").forEach { quickAmount ->
                        Card(
                            onClick = { amount = quickAmount },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = if (amount == quickAmount)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = "RM$quickAmount",
                                modifier = Modifier
                                    .padding(12.dp)
                                    .align(Alignment.CenterHorizontally),
                                color = if (amount == quickAmount)
                                    MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                PaymentMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selectedPaymentMethod == method,
                                onClick = { selectedPaymentMethod = method },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod == method,
                            onClick = null
                        )
                        Text(
                            text = method.name.replace("_", " "),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = isAnonymous,
                            onClick = { isAnonymous = !isAnonymous },
                            role = Role.Checkbox
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isAnonymous,
                        onCheckedChange = null
                    )
                    Text(
                        text = "Make this donation anonymous",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                WaqfTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = "Message (Optional)",
                    singleLine = false,
                    enabled = !makeDonationState.isLoading
                )

                Spacer(modifier = Modifier.height(32.dp))

                WaqfButton(
                    text = "Complete Donation",
                    onClick = { validateAndDonate() },
                    isLoading = makeDonationState.isLoading
                )
            }
        }
    }
}
