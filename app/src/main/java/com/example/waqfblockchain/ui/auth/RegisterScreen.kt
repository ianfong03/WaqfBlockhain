package com.example.waqfblockchain.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.waqfblockchain.core.common.isValidEmail
import com.example.waqfblockchain.data.model.BeneficiaryCategory
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.ui.components.WaqfButton
import com.example.waqfblockchain.ui.components.WaqfPasswordField
import com.example.waqfblockchain.ui.components.WaqfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authState: AuthState,
    onRegister: (
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        phoneNumber: String,
        address: String,
        organization: String,
        experience: String,
        beneficiaryCategory: BeneficiaryCategory?
    ) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToMain: (String) -> Unit,
    onClearError: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf(UserRole.DONOR) }
    var organization by rememberSaveable { mutableStateOf("") }
    var experience by rememberSaveable { mutableStateOf("") }
    var selectedBeneficiaryCategory by rememberSaveable { mutableStateOf(BeneficiaryCategory.GENERAL) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(authState.error) {
        authState.error?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    LaunchedEffect(authState.isLoggedIn, authState.currentUser, authState.registrationSuccess) {
        if (authState.registrationSuccess && authState.isLoggedIn && authState.currentUser != null) {
            onNavigateToMain(authState.currentUser.role.name)
        }
    }

    fun validateAndRegister() {
        emailError = null
        passwordError = null
        confirmPasswordError = null
        nameError = null

        var isValid = true

        if (displayName.isBlank()) {
            nameError = "Name is required"
            isValid = false
        }

        if (email.isBlank()) {
            emailError = "Email is required"
            isValid = false
        } else if (!email.isValidEmail()) {
            emailError = "Invalid email format"
            isValid = false
        }

        if (password.isBlank()) {
            passwordError = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
            isValid = false
        }

        if (confirmPassword != password) {
            confirmPasswordError = "Passwords do not match"
            isValid = false
        }

        if (isValid) {
            onRegister(
                email,
                password,
                displayName,
                selectedRole,
                phoneNumber,
                address,
                organization,
                experience,
                if (selectedRole == UserRole.BENEFICIARY) selectedBeneficiaryCategory else null
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account") },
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
                .padding(24.dp)
        ) {
            Text(
                text = "Select Your Role",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.selectableGroup()) {
                UserRole.entries.filter { it != UserRole.ADMIN }.forEach { role ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .selectable(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                role = Role.RadioButton
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedRole == role)
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedRole == role,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = role.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = getRoleDescription(role),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            WaqfTextField(
                value = displayName,
                onValueChange = {
                    displayName = it
                    nameError = null
                },
                label = "Full Name",
                leadingIcon = Icons.Default.Person,
                isError = nameError != null,
                errorMessage = nameError,
                enabled = !authState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                },
                label = "Email",
                leadingIcon = Icons.Default.Email,
                isError = emailError != null,
                errorMessage = emailError,
                enabled = !authState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = "Phone Number",
                leadingIcon = Icons.Default.Phone,
                enabled = !authState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfTextField(
                value = address,
                onValueChange = { address = it },
                label = "Address",
                leadingIcon = Icons.Default.Home,
                enabled = !authState.isLoading
            )

            if (selectedRole == UserRole.TRUSTEE) {
                Spacer(modifier = Modifier.height(16.dp))

                WaqfTextField(
                    value = organization,
                    onValueChange = { organization = it },
                    label = "Organization",
                    leadingIcon = Icons.Default.Business,
                    enabled = !authState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                WaqfTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = "Experience in Waqf Management",
                    leadingIcon = Icons.Default.Work,
                    singleLine = false,
                    enabled = !authState.isLoading
                )
            }

            if (selectedRole == UserRole.BENEFICIARY) {
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedBeneficiaryCategory.name.lowercase()
                            .replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Beneficiary Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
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
                                    selectedBeneficiaryCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            WaqfPasswordField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                },
                label = "Password",
                leadingIcon = Icons.Default.Lock,
                isError = passwordError != null,
                errorMessage = passwordError,
                enabled = !authState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            WaqfPasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    confirmPasswordError = null
                },
                label = "Confirm Password",
                leadingIcon = Icons.Default.Lock,
                isError = confirmPasswordError != null,
                errorMessage = confirmPasswordError,
                enabled = !authState.isLoading
            )

            if (selectedRole == UserRole.TRUSTEE) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "Note: Trustee accounts require admin approval before you can access all features.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            WaqfButton(
                text = "Create Account",
                onClick = { validateAndRegister() },
                isLoading = authState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun getRoleDescription(role: UserRole): String {
    return when (role) {
        UserRole.DONOR -> "Make donations to waqf projects and track your contributions"
        UserRole.TRUSTEE -> "Manage waqf assets and distribute benefits (requires approval)"
        UserRole.BENEFICIARY -> "Receive benefits from waqf distributions"
        UserRole.ADMIN -> "System administrator"
    }
}
