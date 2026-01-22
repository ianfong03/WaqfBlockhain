package com.example.waqfblockchain.ui.trustee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.ui.components.ActionCardEnhanced
import com.example.waqfblockchain.ui.components.DecorativeHeader
import com.example.waqfblockchain.ui.components.EnhancedCard
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.GradientStatCard
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.ErrorRed
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.TrusteeColor
import com.example.waqfblockchain.ui.theme.TrusteeColorDark
import com.example.waqfblockchain.ui.theme.TrusteeColorLight
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrusteeDashboardScreen(
    viewModel: TrusteeViewModel = hiltViewModel(),
    onNavigateToMyAssets: () -> Unit,
    onNavigateToDistributions: () -> Unit,
    onNavigateToAssetDetail: (String) -> Unit,
    onNavigateToActivityHistory: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsState()
    val refreshTrigger by viewModel.refreshTrigger.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Load data on initial composition and when refresh is triggered
    LaunchedEffect(refreshTrigger) {
        viewModel.loadDashboard()
    }

    // Reload dashboard data when screen is resumed (navigated back to)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                viewModel.loadDashboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    GradientBackground(gradient = WaqfTheme.gradients.trusteeBackground) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Trustee Dashboard")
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
                        DecorativeHeader(title = "Overview")
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientStatCard(
                                title = "My Assets",
                                value = dashboardState.totalAssets.toString(),
                                icon = Icons.Default.AccountBalance,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(TrusteeColorDark, TrusteeColorLight)
                            )
                            GradientStatCard(
                                title = "Total Distributed",
                                value = dashboardState.totalDistributed.toCurrencyFormat(),
                                icon = Icons.Default.AttachMoney,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                            )
                        }
                    }

                    item {
                        GradientStatCard(
                            title = "Pending Requests",
                            value = dashboardState.pendingRequests.toString(),
                            icon = Icons.Default.Pending,
                            modifier = Modifier.fillMaxWidth(),
                            gradientColors = if (dashboardState.pendingRequests > 0)
                                listOf(ErrorRed, ErrorRed.copy(alpha = 0.7f))
                            else listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                        )
                    }

                    item {
                        DecorativeHeader(title = "Quick Actions")
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ActionCardEnhanced(
                                title = "Manage Assets",
                                description = "View and manage your waqf assets",
                                icon = Icons.Default.AccountBalance,
                                onClick = onNavigateToMyAssets,
                                modifier = Modifier.weight(1f),
                                iconBackgroundColor = TrusteeColor.copy(alpha = 0.15f),
                                iconTint = TrusteeColor
                            )
                        }
                    }

                    item {
                        ActionCardEnhanced(
                            title = "Distribution History",
                            description = "View all your distributions",
                            icon = Icons.Default.History,
                            onClick = onNavigateToDistributions,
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
                            iconBackgroundColor = TrusteeColor.copy(alpha = 0.15f),
                            iconTint = TrusteeColor
                        )
                    }

                    if (dashboardState.assets.isNotEmpty()) {
                        item {
                            DecorativeHeader(title = "My Waqf Assets")
                        }

                        items(dashboardState.assets.take(3)) { asset ->
                            AssetQuickCard(
                                asset = asset,
                                onClick = { onNavigateToAssetDetail(asset.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetQuickCard(
    asset: WaqfAsset,
    onClick: () -> Unit
) {
    EnhancedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = asset.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Available",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = asset.availableBalance.toCurrencyFormat(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
                Column {
                    Text(
                        text = "Total Received",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = asset.totalDonationsReceived.toCurrencyFormat(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
