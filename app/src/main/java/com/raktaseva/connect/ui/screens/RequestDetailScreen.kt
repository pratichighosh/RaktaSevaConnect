package com.raktaseva.connect.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktaseva.connect.ui.components.*
import com.raktaseva.connect.ui.theme.*
import com.raktaseva.connect.ui.viewmodel.RequestUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(
    uiState: RequestUiState,
    onAccept: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val request = uiState.request
    val context = LocalContext.current

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            Toast.makeText(context, "Thank you! Your response has been recorded.", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RedPrimary, titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading || request == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RedPrimary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Header info
                Card(
                    colors = CardDefaults.cardColors(containerColor = RedSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RedLighter)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BloodGroupChip(bloodGroup = request.bloodGroup, isSelected = true)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(request.hospitalName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (request.patientName.isNotBlank()) {
                                    Text("Patient: ${request.patientName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            UrgencyBadge(urgency = request.getUrgencyEnum())
                            Text("${request.unitsNeeded} unit(s) needed", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        if (request.additionalNotes.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(request.additionalNotes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Accept button
            item {
                Button(
                    onClick = { onAccept(request.id) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                ) {
                    Icon(Icons.Default.Favorite, null)
                    Spacer(Modifier.width(8.dp))
                    Text("I Want to Donate", fontWeight = FontWeight.Bold)
                }
            }

            // Responses section
            if (uiState.responses.isNotEmpty()) {
                item {
                    Text(
                        "Donors Who Responded (${uiState.responses.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(uiState.responses) { response ->
                    DonorCard(response = response, showPhone = true)
                }
            }
        }
    }
}
