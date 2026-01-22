package com.example.waqfblockchain.ui.trustee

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
import com.example.waqfblockchain.data.model.User
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrusteeCreateDistributionScreen(
    assetId: String,
    viewModel: TrusteeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onDistributionCreated: () -> Unit
) {
    val createDistributionState by viewModel.createDistributionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedBeneficiary by remember { mutableStateOf<User?>(null) }
    var beneficiaryExpanded by remember { mutableStateOf(false) }
    var amount by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(DistributionType.CASH) }
    var typeExpanded by remember { mutableStateOf(false) }
    var description by rememberSaveable { mutableStateOf("") }

    var amountError by remember { mutableStateOf<String?>(null) }
    var beneficiaryError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(assetId) {
        viewModel.loadCreateDistributionData(assetId)
    }

    LaunchedEffect(createDistributionState.isSuccess) {
        if (createDistributionState.isSuccess) {
            viewModel.resetCreateDistributionState()
            onDistributionCreated()
        }
    }

    LaunchedEffect(createDistributionState.error) {
        createDistributionState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    fun validateAndCreate() {
        amountError = null
        beneficiaryError = null

        var isValid = true

        if (selectedBeneficiary == null) {
            beneficiaryError = "Please select a beneficiary"
            isValid = false
        }

        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            amountError = "Please enter a valid amount"
            isValid = false
        }

        if (isValid && selectedBeneficiary != null && amountValue != null) {
            viewModel.createDistribution(
                assetId = assetId,
                beneficiaryId = selectedBeneficiary!!.id,
                beneficiaryName = selectedBeneficiary!!.displayName,
                amount = amountValue,
                distributionType = selectedType,
                description = description
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Distribution") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (createDistributionState.isLoading && createDistributionState.asset == null) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                createDistributionState.asset?.let { asset ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Available: ${asset.availableBalance.toCurrencyFormat()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                ExposedDropdownMenuBox(
                    expanded = beneficiaryExpanded,
                    onExpandedChange = { beneficiaryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedBeneficiary?.displayName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Beneficiary") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = beneficiaryExpanded) },
                        isError = beneficiaryError != null,
                        supportingText = beneficiaryError?.let { { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = beneficiaryExpanded,
                        onDismissRequest = { beneficiaryExpanded = false }
                    ) {
                        createDistributionState.beneficiaries.forEach { beneficiary ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(beneficiary.displayName)
                                        Text(
                                            text = beneficiary.beneficiaryCategory?.name ?: "General",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                },
                                onClick = {
                                    selectedBeneficiary = beneficiary
                                    beneficiaryExpanded = false
                                    beneficiaryError = null
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                    enabled = !createDistributionState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Distribution Type") },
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
                    value = description,
                    onValueChange = { description = it },
                    label = "Description (Optional)",
                    singleLine = false,
                    enabled = !createDistributionState.isLoading
                )

                Spacer(modifier = Modifier.height(32.dp))

                WaqfButton(
                    text = "Create Distribution",
                    onClick = { validateAndCreate() },
                    isLoading = createDistributionState.isLoading
                )
            }
        }
    }
}
