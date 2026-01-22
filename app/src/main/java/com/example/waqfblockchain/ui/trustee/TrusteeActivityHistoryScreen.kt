package com.example.waqfblockchain.ui.trustee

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.core.common.toFormattedDate
import com.example.waqfblockchain.data.model.AssetStatus
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.DistributionStatus
import com.example.waqfblockchain.data.model.WaqfAsset
import com.example.waqfblockchain.ui.components.DecorativeHeader
import com.example.waqfblockchain.ui.components.EmptyStateMessage
import com.example.waqfblockchain.ui.components.EnhancedCard
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.GradientStatCard
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.ErrorRed
import com.example.waqfblockchain.ui.theme.IslamicGold
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.TrusteeColor
import com.example.waqfblockchain.ui.theme.TrusteeColorDark
import com.example.waqfblockchain.ui.theme.TrusteeColorLight
import com.example.waqfblockchain.ui.theme.WarningOrange
import com.example.waqfblockchain.ui.theme.WaqfTheme

enum class TrusteeActivityFilter {
    ALL, ASSETS, DISTRIBUTIONS
}

sealed class TrusteeActivityItem(val timestamp: Long) {
    data class AssetCreated(val asset: WaqfAsset) : TrusteeActivityItem(asset.createdAt)
    data class DistributionMade(val distribution: Distribution) : TrusteeActivityItem(distribution.createdAt)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrusteeActivityHistoryScreen(
    viewModel: TrusteeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsState()
    val distributionsState by viewModel.distributionsState.collectAsState()
    val refreshTrigger by viewModel.refreshTrigger.collectAsState()
    var selectedFilter by remember { mutableStateOf(TrusteeActivityFilter.ALL) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Load data on initial composition and when refresh is triggered
    LaunchedEffect(refreshTrigger) {
        viewModel.loadDashboard()
        viewModel.loadDistributions()
    }

    // Reload data when screen is resumed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                viewModel.loadDashboard()
                viewModel.loadDistributions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isLoading = dashboardState.isLoading || distributionsState.isLoading

    // Combine and sort activities by timestamp
    val allActivities = remember(dashboardState.assets, distributionsState.distributions, selectedFilter) {
        val items = mutableListOf<TrusteeActivityItem>()

        if (selectedFilter == TrusteeActivityFilter.ALL || selectedFilter == TrusteeActivityFilter.ASSETS) {
            items.addAll(dashboardState.assets.map { TrusteeActivityItem.AssetCreated(it) })
        }
        if (selectedFilter == TrusteeActivityFilter.ALL || selectedFilter == TrusteeActivityFilter.DISTRIBUTIONS) {
            items.addAll(distributionsState.distributions.map { TrusteeActivityItem.DistributionMade(it) })
        }

        items.sortedByDescending { it.timestamp }
    }

    GradientBackground(gradient = WaqfTheme.gradients.trusteeBackground) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Activity History")
                            Text(
                                text = "Your asset management records",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            if (isLoading) {
                LoadingScreen()
            } else {
                val totalDistributed = distributionsState.distributions
                    .filter { it.status == DistributionStatus.COMPLETED }
                    .sumOf { it.amount }
                val totalAssets = dashboardState.assets.size

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientStatCard(
                                title = "Total Distributed",
                                value = totalDistributed.toCurrencyFormat(),
                                icon = Icons.Default.AttachMoney,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(TrusteeColorDark, TrusteeColorLight)
                            )
                            GradientStatCard(
                                title = "My Assets",
                                value = totalAssets.toString(),
                                icon = Icons.Default.AccountBalance,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(SuccessGreen, SuccessGreen.copy(alpha = 0.7f))
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedFilter == TrusteeActivityFilter.ALL,
                                onClick = { selectedFilter = TrusteeActivityFilter.ALL },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TrusteeColor,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = selectedFilter == TrusteeActivityFilter.ASSETS,
                                onClick = { selectedFilter = TrusteeActivityFilter.ASSETS },
                                label = { Text("Assets") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IslamicGold,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = selectedFilter == TrusteeActivityFilter.DISTRIBUTIONS,
                                onClick = { selectedFilter = TrusteeActivityFilter.DISTRIBUTIONS },
                                label = { Text("Distributions") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SuccessGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    item {
                        DecorativeHeader(title = "Activity Timeline")
                    }

                    if (allActivities.isEmpty()) {
                        item {
                            EmptyStateMessage(
                                message = "No activities yet",
                                icon = Icons.Default.History
                            )
                        }
                    } else {
                        items(allActivities) { activity ->
                            when (activity) {
                                is TrusteeActivityItem.AssetCreated -> AssetActivityCard(asset = activity.asset)
                                is TrusteeActivityItem.DistributionMade -> DistributionActivityCard(distribution = activity.distribution)
                            }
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
private fun AssetActivityCard(asset: WaqfAsset) {
    EnhancedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(IslamicGold.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = IslamicGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "Asset Created",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = asset.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            if (asset.status == AssetStatus.ACTIVE) SuccessGreen.copy(alpha = 0.15f) else ErrorRed.copy(alpha = 0.15f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (asset.status == AssetStatus.ACTIVE) "ACTIVE" else "INACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (asset.status == AssetStatus.ACTIVE) SuccessGreen else ErrorRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Received",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = asset.totalDonationsReceived.toCurrencyFormat(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Available",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = asset.availableBalance.toCurrencyFormat(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Type: ${asset.type.name.replace("_", " ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "Created: ${asset.createdAt.toFormattedDate()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun DistributionActivityCard(distribution: Distribution) {
    val statusColor = when (distribution.status) {
        DistributionStatus.COMPLETED -> SuccessGreen
        DistributionStatus.PENDING, DistributionStatus.APPROVED -> WarningOrange
        DistributionStatus.CANCELLED -> ErrorRed
    }

    EnhancedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "Distribution Made",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "To: ${distribution.beneficiaryName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Text(
                    text = distribution.amount.toCurrencyFormat(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "From Asset",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = distribution.waqfAssetName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = distribution.status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Type: ${distribution.distributionType.name.replace("_", " ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = distribution.createdAt.toFormattedDate(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )

            if (distribution.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${distribution.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}
