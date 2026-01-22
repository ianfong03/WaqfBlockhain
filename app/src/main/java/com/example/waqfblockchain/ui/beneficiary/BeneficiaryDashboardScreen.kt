package com.example.waqfblockchain.ui.beneficiary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.core.common.toFormattedDate
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.ui.components.ActionCardEnhanced
import com.example.waqfblockchain.ui.components.DecorativeHeader
import com.example.waqfblockchain.ui.components.EnhancedCard
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.GradientStatCard
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.BeneficiaryColor
import com.example.waqfblockchain.ui.theme.BeneficiaryColorDark
import com.example.waqfblockchain.ui.theme.BeneficiaryColorLight
import com.example.waqfblockchain.ui.theme.IslamicGold
import com.example.waqfblockchain.ui.theme.IslamicGoldDark
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.WarningOrange
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryDashboardScreen(
    viewModel: BeneficiaryViewModel = hiltViewModel(),
    onNavigateToEligibleBenefits: () -> Unit,
    onNavigateToMyRequests: () -> Unit,
    onNavigateToReceivedDistributions: () -> Unit,
    onNavigateToRequestAssistance: (String) -> Unit,
    onNavigateToActivityHistory: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsState()
    val myRequestsState by viewModel.myRequestsState.collectAsState()
    val receivedDistributionsState by viewModel.receivedDistributionsState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Start real-time observation for requests when screen is composed
    DisposableEffect(Unit) {
        viewModel.startObservingMyRequests()
        onDispose {
            viewModel.stopObservingMyRequests()
        }
    }

    // Load dashboard data on initial composition
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
        viewModel.loadReceivedDistributions()
    }

    // Reload dashboard data when screen is resumed (navigated back to)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                viewModel.loadDashboard()
                viewModel.loadReceivedDistributions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Derive counts from the actual loaded data for real-time accuracy
    val pendingRequestsCount = myRequestsState.requests.count {
        it.status == com.example.waqfblockchain.data.model.RequestStatus.PENDING
    }
    val totalRequestsCount = myRequestsState.requests.size
    val totalDistributionsCount = receivedDistributionsState.distributions.size

    GradientBackground(gradient = WaqfTheme.gradients.beneficiaryBackground) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Beneficiary Dashboard")
                            dashboardState.currentUser?.let {
                                Text(
                                    text = "Welcome, ${it.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        DecorativeHeader(title = "Your Balance")
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientStatCard(
                                title = "Total Received",
                                value = dashboardState.totalReceived.toCurrencyFormat(),
                                icon = Icons.Default.AccountBalanceWallet,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(BeneficiaryColorDark, BeneficiaryColorLight)
                            )
                            GradientStatCard(
                                title = "Pending Requests",
                                value = pendingRequestsCount.toString(),
                                icon = Icons.Default.Pending,
                                modifier = Modifier.weight(1f),
                                gradientColors = if (pendingRequestsCount > 0)
                                    listOf(WarningOrange, WarningOrange.copy(alpha = 0.7f))
                                else listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                            )
                        }
                    }

                    item {
                        DecorativeHeader(title = "Quick Actions")
                    }

                    item {
                        ActionCardEnhanced(
                            title = "Browse All Benefits",
                            description = "View all eligible waqf benefits",
                            icon = Icons.Default.Search,
                            onClick = onNavigateToEligibleBenefits,
                            iconBackgroundColor = BeneficiaryColor.copy(alpha = 0.15f),
                            iconTint = BeneficiaryColor
                        )
                    }

                    item {
                        ActionCardEnhanced(
                            title = "My Requests ($totalRequestsCount)",
                            description = "Track your assistance requests",
                            icon = Icons.Default.Assignment,
                            onClick = onNavigateToMyRequests,
                            iconBackgroundColor = IslamicGold.copy(alpha = 0.15f),
                            iconTint = IslamicGoldDark,
                            badge = if (pendingRequestsCount > 0)
                                pendingRequestsCount.toString()
                            else null,
                            badgeColor = WarningOrange
                        )
                    }

                    item {
                        ActionCardEnhanced(
                            title = "Received Distributions ($totalDistributionsCount)",
                            description = "View your distribution history",
                            icon = Icons.Default.History,
                            onClick = onNavigateToReceivedDistributions,
                            iconBackgroundColor = SuccessGreen.copy(alpha = 0.15f),
                            iconTint = SuccessGreen
                        )
                    }

                    item {
                        ActionCardEnhanced(
                            title = "Activity Timeline",
                            description = "View all your activities in one place",
                            icon = Icons.Default.Timeline,
                            onClick = onNavigateToActivityHistory,
                            iconBackgroundColor = BeneficiaryColor.copy(alpha = 0.15f),
                            iconTint = BeneficiaryColor
                        )
                    }

                    // Quick Request Section
                    if (dashboardState.eligibleAssets.isNotEmpty()) {
                        item {
                            DecorativeHeader(title = "Request Assistance")
                        }

                        item {
                            EnhancedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "Select a waqf fund to request assistance:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }

                        items(dashboardState.eligibleAssets) { asset ->
                            QuickRequestCard(
                                asset = asset,
                                onRequestAssistance = { onNavigateToRequestAssistance(asset.id) }
                            )
                        }

                        item {
                            OutlinedButton(
                                onClick = onNavigateToEligibleBenefits,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View All Available Benefits")
                            }
                        }
                    } else {
                        item {
                            DecorativeHeader(title = "Request Assistance")
                        }

                        item {
                            EnhancedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .padding(24.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No eligible benefits available at the moment",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedButton(onClick = onNavigateToEligibleBenefits) {
                                        Text("Check Available Benefits")
                                    }
                                }
                            }
                        }
                    }

                    if (dashboardState.recentDistributions.isNotEmpty()) {
                        item {
                            DecorativeHeader(title = "Recent Distributions")
                        }

                        items(dashboardState.recentDistributions) { distribution ->
                            DistributionCard(distribution = distribution)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickRequestCard(
    asset: WaqfAsset,
    onRequestAssistance: () -> Unit
) {
    EnhancedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = asset.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = asset.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 2
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Available Funds",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = asset.availableBalance.toCurrencyFormat(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
                Button(
                    onClick = onRequestAssistance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BeneficiaryColor
                    )
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("Request")
                }
            }
        }
    }
}

@Composable
private fun DistributionCard(distribution: Distribution) {
    EnhancedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = distribution.waqfAssetName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = distribution.distributionType.name.replace("_", " "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    text = distribution.createdAt.toFormattedDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Text(
                text = distribution.amount.toCurrencyFormat(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SuccessGreen
            )
        }
    }
}
