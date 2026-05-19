package com.raktaseva.connect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.connect.models.BloodRequest
import com.raktaseva.connect.ui.components.PulsingDot
import com.raktaseva.connect.ui.components.RequestCard
import com.raktaseva.connect.ui.theme.RedPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    nearbyRequests: List<Pair<BloodRequest, Double>>,
    onNavigateBack: () -> Unit,
    onNavigateToRequestDetail: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Emergency Alerts")
                        if (nearbyRequests.isNotEmpty()) {
                            Spacer(Modifier.width(8.dp))
                            PulsingDot(color = RedPrimary)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RedPrimary, titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (nearbyRequests.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🩸", fontSize = 56.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No emergency alerts",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You'll be notified instantly when\nsomeone nearby needs your blood group",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${nearbyRequests.size} request(s) within 10km",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(nearbyRequests) { (request, distance) ->
                    RequestCard(
                        request = request,
                        distance = distance,
                        onClick = { onNavigateToRequestDetail(request.id) }
                    )
                }
            }
        }
    }
}
