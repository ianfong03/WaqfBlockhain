package com.example.waqfblockchain.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toFormattedDate
import com.example.waqfblockchain.data.model.UserRole
import com.example.waqfblockchain.ui.components.EnhancedCard
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.AdminColor
import com.example.waqfblockchain.ui.theme.BeneficiaryColor
import com.example.waqfblockchain.ui.theme.DonorColor
import com.example.waqfblockchain.ui.theme.TrusteeColor
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    val roleColor = when (profileState.user?.role) {
        UserRole.ADMIN -> AdminColor
        UserRole.TRUSTEE -> TrusteeColor
        UserRole.DONOR -> DonorColor
        UserRole.BENEFICIARY -> BeneficiaryColor
        null -> MaterialTheme.colorScheme.primary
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
                    title = { Text("My Profile") },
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
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onNavigateToEdit,
                    containerColor = roleColor
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color.White)
                }
            }
        ) { paddingValues ->
            if (profileState.isLoading) {
                LoadingScreen()
            } else {
                profileState.user?.let { user ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(roleColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.displayName.take(2).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = user.role.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = roleColor,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Profile Information Card
                        EnhancedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Account Information",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                ProfileInfoRow(
                                    icon = Icons.Default.Email,
                                    label = "Email",
                                    value = user.email
                                )
                                ProfileInfoRow(
                                    icon = Icons.Default.Phone,
                                    label = "Phone",
                                    value = user.phoneNumber.ifBlank { "Not provided" }
                                )
                                ProfileInfoRow(
                                    icon = Icons.Default.Home,
                                    label = "Address",
                                    value = user.address.ifBlank { "Not provided" }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Role-specific Information
                        EnhancedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Role Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                ProfileInfoRow(
                                    icon = Icons.Default.VerifiedUser,
                                    label = "Status",
                                    value = if (user.isActive) "Active" else "Inactive",
                                    valueColor = if (user.isActive) Color(0xFF4CAF50) else Color(0xFFF44336)
                                )

                                if (user.role == UserRole.BENEFICIARY && user.beneficiaryCategory != null) {
                                    ProfileInfoRow(
                                        icon = Icons.Default.Person,
                                        label = "Category",
                                        value = user.beneficiaryCategory.name.lowercase()
                                            .replaceFirstChar { it.uppercase() }
                                    )
                                }

                                if (user.role == UserRole.BENEFICIARY) {
                                    ProfileInfoRow(
                                        icon = Icons.Default.Person,
                                        label = "Balance",
                                        value = "RM ${String.format("%.2f", user.balance)}"
                                    )
                                }

                                if (user.role == UserRole.TRUSTEE) {
                                    ProfileInfoRow(
                                        icon = Icons.Default.VerifiedUser,
                                        label = "Approval Status",
                                        value = if (user.isApproved) "Approved" else "Pending Approval",
                                        valueColor = if (user.isApproved) Color(0xFF4CAF50) else Color(0xFFFF9800)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Account Details
                        EnhancedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Account Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                ProfileInfoRow(
                                    icon = Icons.Default.Person,
                                    label = "Member Since",
                                    value = user.createdAt.toFormattedDate()
                                )
                                ProfileInfoRow(
                                    icon = Icons.Default.Edit,
                                    label = "Last Updated",
                                    value = user.updatedAt.toFormattedDate()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Column(
            modifier = Modifier
                .padding(start = 16.dp)
                .weight(1f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = valueColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
