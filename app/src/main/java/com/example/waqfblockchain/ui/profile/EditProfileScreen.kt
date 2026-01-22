package com.example.waqfblockchain.ui.profile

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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfTextField
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onProfileUpdated: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var displayName by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<BeneficiaryCategory?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var displayNameError by remember { mutableStateOf<String?>(null) }

    // Initialize form with current user data
    LaunchedEffect(profileState.user) {
        profileState.user?.let { user ->
            displayName = user.displayName
            phoneNumber = user.phoneNumber
            address = user.address
            selectedCategory = user.beneficiaryCategory
        }
    }

    LaunchedEffect(profileState.updateSuccess) {
        if (profileState.updateSuccess) {
            snackbarHostState.showSnackbar("Profile updated successfully!")
            viewModel.resetUpdateSuccess()
            onProfileUpdated()
        }
    }

    LaunchedEffect(profileState.error) {
        profileState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    fun validateAndUpdate() {
        displayNameError = null

        if (displayName.isBlank()) {
            displayNameError = "Display name is required"
            return
        }

        viewModel.updateProfile(
            displayName = displayName,
            phoneNumber = phoneNumber,
            address = address,
            beneficiaryCategory = selectedCategory
        )
    }

    val gradient = when (profileState.user?.role) {
        UserRole.ADMIN -> WaqfTheme.gradients.adminBackground
        UserRole.TRUSTEE -> WaqfTheme.gradients.trusteeBackground
        UserRole.DONOR -> WaqfTheme.gradients.donorBackground
        UserRole.BENEFICIARY -> WaqfTheme.gradients.beneficiaryBackground
        null -> WaqfTheme.gradients.primaryBackground
    }

    GradientBackground(gradient = gradient) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Edit Profile") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            if (profileState.isLoading && profileState.user == null) {
                LoadingScreen()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Update your profile information",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    WaqfTextField(
                        value = displayName,
                        onValueChange = {
                            displayName = it
                            displayNameError = null
                        },
                        label = "Display Name",
                        leadingIcon = Icons.Default.Person,
                        isError = displayNameError != null,
                        errorMessage = displayNameError,
                        enabled = !profileState.isLoading
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    WaqfTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = "Phone Number",
                        leadingIcon = Icons.Default.Phone,
                        enabled = !profileState.isLoading
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    WaqfTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = "Address",
                        leadingIcon = Icons.Default.Home,
                        singleLine = false,
                        enabled = !profileState.isLoading
                    )

                    // Beneficiary category selector (only for beneficiaries)
                    if (profileState.user?.role == UserRole.BENEFICIARY) {
                        Spacer(modifier = Modifier.height(16.dp))

                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory?.name?.lowercase()
                                    ?.replaceFirstChar { it.uppercase() } ?: "Select Category",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Beneficiary Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                enabled = !profileState.isLoading
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false }
                            ) {
                                BeneficiaryCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(category.name.lowercase().replaceFirstChar { it.uppercase() })
                                        },
                                        onClick = {
                                            selectedCategory = category
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    WaqfButton(
                        text = "Save Changes",
                        onClick = { validateAndUpdate() },
                        isLoading = profileState.isLoading
                    )
                }
            }
        }
    }
}
