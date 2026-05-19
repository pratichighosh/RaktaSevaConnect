package com.raktaseva.connect.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.connect.ui.components.*
import com.raktaseva.connect.ui.theme.*
import com.raktaseva.connect.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToAlerts: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCreateRequest: () -> Unit,
    onNavigateToRequestDetail: (String) -> Unit,
    onToggleAvailability: () -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreateRequest,
                containerColor = RedPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Create Request")
                Spacer(Modifier.width(8.dp))
                Text("Emergency Request", fontWeight = FontWeight.Bold)
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true, onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToAlerts,
                    icon = {
                        BadgedBox(badge = {
                            if (uiState.nearbyRequests.isNotEmpty()) {
                                Badge { Text("${uiState.nearbyRequests.size}") }
                            }
                        }) { Icon(Icons.Default.Notifications, null) }
                    },
                    label = { Text("Alerts") }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToProfile,
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RedPrimary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(RedPrimary, RedDark)))
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hello,", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.7f))
                                Text(
                                    uiState.user?.name ?: "Donor",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White, fontWeight = FontWeight.Bold
                                )
                            }
                            BloodGroupChip(
                                bloodGroup = uiState.user?.bloodGroup ?: "A+",
                                isSelected = true
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        // Availability toggle
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.15f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PulsingDot(
                                    color = if (uiState.user?.isEffectivelyAvailable() == true) AccentGreenLight else NeutralGray400,
                                    animate = uiState.user?.isEffectivelyAvailable() == true
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (uiState.user?.isEffectivelyAvailable() == true) "Available to Donate" else "Unavailable",
                                        color = Color.White, fontWeight = FontWeight.Medium,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (uiState.user?.daysUntilEligible()?.let { it > 0 } == true) {
                                        Text(
                                            "${uiState.user.daysUntilEligible()} days until eligible",
                                            color = Color.White.copy(alpha = 0.6f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Switch(
                                    checked = uiState.user?.isAvailable ?: false,
                                    onCheckedChange = { onToggleAvailability() },
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = AccentGreenLight,
                                        checkedThumbColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Nearby requests section
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Nearby Emergency Requests",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            }

            if (uiState.nearbyRequests.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🩸", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No emergency requests nearby",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "You'll be notified when someone needs your blood group",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(uiState.nearbyRequests) { (request, distance) ->
                RequestCard(
                    request = request,
                    distance = distance,
                    onClick = { onNavigateToRequestDetail(request.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}
