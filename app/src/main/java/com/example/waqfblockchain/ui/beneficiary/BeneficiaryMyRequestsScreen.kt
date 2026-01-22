package com.example.waqfblockchain.ui.beneficiary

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.waqfblockchain.core.common.toCurrencyFormat
import com.example.waqfblockchain.core.common.toFormattedDate
import com.example.waqfblockchain.data.model.BenefitRequest
import com.example.waqfblockchain.data.model.RequestStatus
import com.example.waqfblockchain.ui.components.EmptyStateMessage
import com.example.waqfblockchain.ui.components.LoadingScreen
import com.example.waqfblockchain.ui.theme.ErrorRed
import com.example.waqfblockchain.ui.theme.SuccessGreen
import com.example.waqfblockchain.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryMyRequestsScreen(
    viewModel: BeneficiaryViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val myRequestsState by viewModel.myRequestsState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var requestToDelete by remember { mutableStateOf<BenefitRequest?>(null) }

    // Start real-time observation when screen is composed, stop when disposed
    DisposableEffect(Unit) {
        viewModel.startObservingMyRequests()
        onDispose {
            viewModel.stopObservingMyRequests()
        }
    }

    // Delete confirmation dialog
    requestToDelete?.let { request ->
        AlertDialog(
            onDismissRequest = { requestToDelete = null },
            title = { Text("Cancel Request") },
            text = {
                Text("Are you sure you want to cancel your request for \"${request.waqfAssetName}\"? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRequest(
                            request = request,
                            onSuccess = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Request cancelled successfully")
                                }
                            },
                            onError = { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(error)
                                }
                            }
                        )
                        requestToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Cancel Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToDelete = null }) {
                    Text("Keep")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Requests") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (myRequestsState.isLoading) {
            LoadingScreen()
        } else if (myRequestsState.requests.isEmpty()) {
            EmptyStateMessage(
                message = "You haven't made any requests yet",
                icon = Icons.Default.Inbox,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myRequestsState.requests) { request ->
                    RequestCard(
                        request = request,
                        onDelete = if (request.status == RequestStatus.PENDING) {
                            { requestToDelete = request }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestCard(
    request: BenefitRequest,
    onDelete: (() -> Unit)? = null
) {
    val statusColor = when (request.status) {
        RequestStatus.PENDING -> WarningOrange
        RequestStatus.APPROVED -> SuccessGreen
        RequestStatus.REJECTED -> ErrorRed
        RequestStatus.FULFILLED -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.waqfAssetName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = request.requestType.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                Row {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = request.status.name,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                    // Show delete button only for pending requests
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Cancel Request",
                                tint = ErrorRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Requested: ${request.requestedAmount.toCurrencyFormat()}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Reason: ${request.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Submitted: ${request.createdAt.toFormattedDate()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )

            if (request.reviewNotes != null && request.reviewNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = statusColor.copy(alpha = 0.1f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Reviewer Notes:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = request.reviewNotes,
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (request.reviewerName != null) {
                            Text(
                                text = "- ${request.reviewerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
