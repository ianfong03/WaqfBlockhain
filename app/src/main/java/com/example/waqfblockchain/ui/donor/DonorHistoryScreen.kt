package com.example.waqfblockchain.ui.donor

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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.core.common.toFormattedDate
import com.example.waqfblockchain.data.model.Donation
import com.example.waqfblockchain.data.model.DonationStatus
import com.example.waqfblockchain.ui.components.DecorativeHeader
import com.example.waqfblockchain.ui.components.EmptyStateMessage
import com.example.waqfblockchain.ui.components.EnhancedCard
import com.example.waqfblockchain.ui.components.GradientBackground
import com.example.waqfblockchain.ui.components.GradientStatCard
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.DonorColor
import com.example.waqfblockchain.ui.theme.DonorColorDark
import com.example.waqfblockchain.ui.theme.DonorColorLight
import com.example.waqfblockchain.ui.theme.ErrorRed
import com.example.waqfblockchain.ui.theme.IslamicGold
import com.example.waqfblockchain.ui.theme.IslamicGoldDark
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.WarningOrange
import com.example.waqfblockchain.ui.theme.WaqfTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorHistoryScreen(
    viewModel: DonorViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val historyState by viewModel.historyState.collectAsState()
    val refreshTrigger by viewModel.refreshTrigger.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var donationToDelete by remember { mutableStateOf<Donation?>(null) }

    // Load data on initial composition and when refresh is triggered
    LaunchedEffect(refreshTrigger) {
        viewModel.loadDonationHistory()
    }

    // Reload data when screen is resumed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                viewModel.loadDonationHistory()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Delete confirmation dialog
    donationToDelete?.let { donation ->
        AlertDialog(
            onDismissRequest = { donationToDelete = null },
            title = { Text("Cancel Donation") },
            text = {
                Text("Are you sure you want to cancel your pending donation of ${donation.amount} to \"${donation.waqfAssetName}\"?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDonation(
                            donation = donation,
                            onSuccess = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Donation cancelled successfully")
                                }
                            },
                            onError = { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(error)
                                }
                            }
                        )
                        donationToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Cancel Donation")
                }
            },
            dismissButton = {
                TextButton(onClick = { donationToDelete = null }) {
                    Text("Keep")
                }
            }
        )
    }

    GradientBackground(gradient = WaqfTheme.gradients.donorBackground) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Activity History")
                            Text(
                                text = "Your donation records",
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
            if (historyState.isLoading) {
                LoadingScreen()
            } else if (historyState.error != null) {
                EmptyStateMessage(
                    message = "Error: ${historyState.error}",
                    icon = Icons.Default.History,
                    modifier = Modifier.padding(paddingValues)
                )
            } else if (historyState.donations.isEmpty()) {
                EmptyStateMessage(
                    message = "You haven't made any donations yet. Browse waqf projects to make your first donation.",
                    icon = Icons.Default.History,
                    modifier = Modifier.padding(paddingValues)
                )
            } else {
                val totalDonated = historyState.donations
                    .filter { it.status == DonationStatus.CONFIRMED }
                    .sumOf { it.amount }
                val confirmedCount = historyState.donations.count { it.status == DonationStatus.CONFIRMED }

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
                                title = "Total Donated",
                                value = totalDonated.toCurrencyFormat(),
                                icon = Icons.Default.VolunteerActivism,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(DonorColorDark, DonorColorLight)
                            )
                            GradientStatCard(
                                title = "Donations",
                                value = confirmedCount.toString(),
                                icon = Icons.Default.CardGiftcard,
                                modifier = Modifier.weight(1f),
                                gradientColors = listOf(IslamicGoldDark, IslamicGold)
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        DecorativeHeader(title = "All Donations")
                    }

                    items(historyState.donations) { donation ->
                        DonationHistoryCard(
                            donation = donation,
                            onDelete = if (donation.status == DonationStatus.PENDING) {
                                { donationToDelete = donation }
                            } else null
                        )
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
private fun DonationHistoryCard(
    donation: Donation,
    onDelete: (() -> Unit)? = null
) {
    val statusColor = when (donation.status) {
        DonationStatus.CONFIRMED -> SuccessGreen
        DonationStatus.PENDING -> WarningOrange
        DonationStatus.FAILED, DonationStatus.REFUNDED -> ErrorRed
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
                        .background(DonorColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolunteerActivism,
                        contentDescription = null,
                        tint = DonorColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = donation.waqfAssetName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = donation.createdAt.toFormattedDate(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Text(
                    text = donation.amount.toCurrencyFormat(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
                // Show delete button only for pending donations
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Cancel Donation",
                            tint = ErrorRed
                        )
                    }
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
                Text(
                    text = donation.paymentMethod.name.replace("_", " "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = donation.status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (donation.isAnonymous) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Anonymous donation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (donation.message.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${donation.message}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}
