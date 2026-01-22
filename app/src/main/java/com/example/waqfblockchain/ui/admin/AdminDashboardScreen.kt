package com.example.waqfblockchain.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.ui.components.ActionCardEnhanced
import com.example.waqfblockchain.ui.components.DecorativeHeader
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.GradientStatCard
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.AdminColor
import com.example.waqfblockchain.ui.theme.AdminColorDark
import com.example.waqfblockchain.ui.theme.AdminColorLight
import com.example.waqfblockchain.ui.theme.ErrorRed
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel = hiltViewModel(),
    onNavigateToUserManagement: () -> Unit,
    onNavigateToTrusteeApprovals: () -> Unit,
    onNavigateToAllAssets: () -> Unit,
    onNavigateToAllTransactions: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    GradientBackground(gradient = WaqfTheme.gradients.adminBackground) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Admin Dashboard")
                            Text(
                                text = "System Overview",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.Person, contentDescription = "Profile")
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            if (dashboardState.isLoading) {
                LoadingScreen()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    DecorativeHeader(title = "System Statistics")

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GradientStatCard(
                            title = "Total Users",
                            value = dashboardState.totalUsers.toString(),
                            icon = Icons.Default.People,
                            modifier = Modifier.weight(1f),
                            gradientColors = listOf(AdminColorDark, AdminColorLight)
                        )
                        GradientStatCard(
                            title = "Total Assets",
                            value = dashboardState.totalAssets.toString(),
                            icon = Icons.Default.AccountBalance,
                            modifier = Modifier.weight(1f),
                            gradientColors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GradientStatCard(
                            title = "Transactions",
                            value = dashboardState.totalTransactions.toString(),
                            icon = Icons.Default.Link,
                            modifier = Modifier.weight(1f),
                            gradientColors = listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                        )
                        GradientStatCard(
                            title = "Pending Approvals",
                            value = dashboardState.pendingApprovals.toString(),
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f),
                            gradientColors = if (dashboardState.pendingApprovals > 0)
                                listOf(ErrorRed, ErrorRed.copy(alpha = 0.7f))
                            else listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    DecorativeHeader(title = "Quick Actions")

                    Spacer(modifier = Modifier.height(16.dp))

                    ActionCardEnhanced(
                        title = "User Management",
                        description = "View and manage all users in the system",
                        icon = Icons.Default.People,
                        onClick = onNavigateToUserManagement,
                        iconBackgroundColor = AdminColor.copy(alpha = 0.15f),
                        iconTint = AdminColor
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ActionCardEnhanced(
                        title = "Trustee Approvals",
                        description = "Review pending trustee registration requests",
                        icon = Icons.Default.CheckCircle,
                        onClick = onNavigateToTrusteeApprovals,
                        iconBackgroundColor = if (dashboardState.pendingApprovals > 0)
                            ErrorRed.copy(alpha = 0.15f)
                        else SuccessGreen.copy(alpha = 0.15f),
                        iconTint = if (dashboardState.pendingApprovals > 0) ErrorRed else SuccessGreen,
                        badge = if (dashboardState.pendingApprovals > 0)
                            dashboardState.pendingApprovals.toString()
                        else null
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ActionCardEnhanced(
                        title = "All Waqf Assets",
                        description = "View all waqf assets in the system",
                        icon = Icons.Default.AccountBalance,
                        onClick = onNavigateToAllAssets,
                        iconBackgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ActionCardEnhanced(
                        title = "Blockchain Transactions",
                        description = "View all transactions and validate blockchain integrity",
                        icon = Icons.Default.Link,
                        onClick = onNavigateToAllTransactions,
                        iconBackgroundColor = SuccessGreen.copy(alpha = 0.15f),
                        iconTint = SuccessGreen
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
