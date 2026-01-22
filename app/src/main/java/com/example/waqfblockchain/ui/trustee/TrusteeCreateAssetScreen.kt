package com.example.waqfblockchain.ui.trustee

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.data.model.AssetType
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfTextField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TrusteeCreateAssetScreen(
    viewModel: TrusteeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onAssetCreated: () -> Unit
) {
    val createAssetState by viewModel.createAssetState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var estimatedValue by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(AssetType.CASH_FUND) }
    var typeExpanded by remember { mutableStateOf(false) }
    val selectedCategories = remember { mutableStateListOf<BeneficiaryCategory>() }

    var nameError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(createAssetState.isSuccess) {
        if (createAssetState.isSuccess) {
            viewModel.resetCreateAssetState()
            onAssetCreated()
        }
    }

    LaunchedEffect(createAssetState.error) {
        createAssetState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    fun validateAndCreate() {
        nameError = null
        descriptionError = null

        var isValid = true

        if (name.isBlank()) {
            nameError = "Name is required"
            isValid = false
        }

        if (description.isBlank()) {
            descriptionError = "Description is required"
            isValid = false
        }

        if (isValid) {
            viewModel.createAsset(
                name = name,
                description = description,
                type = selectedType,
                location = location,
                estimatedValue = estimatedValue.toDoubleOrNull() ?: 0.0,
                beneficiaryCategories = selectedCategories.toList()
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Waqf Asset") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            WaqfTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = "Asset Name",
                isError = nameError != null,
                errorMessage = nameError,
                enabled = !createAssetState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfTextField(
                value = description,
                onValueChange = {
                    description = it
                    descriptionError = null
                },
                label = "Description",
                singleLine = false,
                isError = descriptionError != null,
                errorMessage = descriptionError,
                enabled = !createAssetState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedType.name.replace("_", " "),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Asset Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    AssetType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.name.replace("_", " ")) },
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
                value = location,
                onValueChange = { location = it },
                label = "Location",
                enabled = !createAssetState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfTextField(
                value = estimatedValue,
                onValueChange = { estimatedValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = "Estimated Value (RM)",
                keyboardType = KeyboardType.Decimal,
                enabled = !createAssetState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Eligible Beneficiary Categories",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BeneficiaryCategory.entries.forEach { category ->
                    FilterChip(
                        selected = category in selectedCategories,
                        onClick = {
                            if (category in selectedCategories) {
                                selectedCategories.remove(category)
                            } else {
                                selectedCategories.add(category)
                            }
                        },
                        label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            WaqfButton(
                text = "Create Asset",
                onClick = { validateAndCreate() },
                isLoading = createAssetState.isLoading
            )
        }
    }
}
