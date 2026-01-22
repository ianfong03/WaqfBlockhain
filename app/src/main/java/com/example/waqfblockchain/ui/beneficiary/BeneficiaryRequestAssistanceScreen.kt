package com.example.waqfblockchain.ui.beneficiary

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.data.model.DistributionType
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryRequestAssistanceScreen(
    assetId: String,
    viewModel: BeneficiaryViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onRequestSubmitted: () -> Unit
) {
    val requestAssistanceState by viewModel.requestAssistanceState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedType by rememberSaveable { mutableStateOf(DistributionType.CASH) }
    var typeExpanded by remember { mutableStateOf(false) }
    var requestedAmount by rememberSaveable { mutableStateOf("") }
    var reason by rememberSaveable { mutableStateOf("") }

    var amountError by remember { mutableStateOf<String?>(null) }
    var reasonError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(assetId) {
        viewModel.loadAssetForRequest(assetId)
    }

    LaunchedEffect(requestAssistanceState.isSuccess) {
        if (requestAssistanceState.isSuccess) {
            snackbarHostState.showSnackbar("Request submitted successfully!")
            viewModel.resetRequestState()
            onRequestSubmitted()
        }
    }

    LaunchedEffect(requestAssistanceState.error) {
        requestAssistanceState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    fun validateAndSubmit() {
        amountError = null
        reasonError = null

        var isValid = true

        val amountValue = requestedAmount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            amountError = "Please enter a valid amount"
            isValid = false
        }

        if (reason.isBlank()) {
            reasonError = "Please provide a reason for your request"
            isValid = false
        }

        if (isValid && amountValue != null) {
            viewModel.submitRequest(
                assetId = assetId,
                requestType = selectedType,
                requestedAmount = amountValue,
                reason = reason
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Assistance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (requestAssistanceState.isLoading && requestAssistanceState.asset == null) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                requestAssistanceState.asset?.let { asset ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Requesting from",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Available: ${asset.availableBalance.toCurrencyFormat()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assistance Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        DistributionType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                WaqfTextField(
                    value = requestedAmount,
                    onValueChange = {
                        requestedAmount = it.filter { c -> c.isDigit() || c == '.' }
                        amountError = null
                    },
                    label = "Requested Amount (RM)",
                    keyboardType = KeyboardType.Decimal,
                    isError = amountError != null,
                    errorMessage = amountError,
                    enabled = !requestAssistanceState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                WaqfTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        reasonError = null
                    },
                    label = "Reason for Request",
                    singleLine = false,
                    isError = reasonError != null,
                    errorMessage = reasonError,
                    enabled = !requestAssistanceState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "Your request will be reviewed by the trustee. You will be notified once a decision is made.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                WaqfButton(
                    text = "Submit Request",
                    onClick = { validateAndSubmit() },
                    isLoading = requestAssistanceState.isLoading
                )
            }
        }
    }
}
