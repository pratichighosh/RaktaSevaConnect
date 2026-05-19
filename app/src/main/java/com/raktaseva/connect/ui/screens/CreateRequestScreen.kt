package com.raktaseva.connect.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.connect.models.BloodGroup
import com.raktaseva.connect.models.Urgency
import com.raktaseva.connect.ui.components.BloodGroupChip
import com.raktaseva.connect.ui.theme.RedPrimary
import com.raktaseva.connect.ui.viewmodel.RequestUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateRequestScreen(
    uiState: RequestUiState,
    onCreate: (String, String, String, Int, Urgency, String, String) -> Unit,
    onNavigateBack: () -> Unit,
    onClearError: () -> Unit
) {
    var hospitalName by remember { mutableStateOf("") }
    var patientName by remember { mutableStateOf("") }
    var selectedBloodGroup by remember { mutableStateOf(BloodGroup.A_POSITIVE) }
    var unitsNeeded by remember { mutableStateOf("1") }
    var selectedUrgency by remember { mutableStateOf(Urgency.HIGH) }
    var contactPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            Toast.makeText(context, "Emergency request posted!", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Request") },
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
        Column(
            modifier = Modifier
                .fillMaxSize().padding(padding).padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(visible = uiState.error != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(uiState.error ?: "", Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            OutlinedTextField(
                value = hospitalName, onValueChange = { hospitalName = it; onClearError() },
                label = { Text("Hospital Name *") },
                leadingIcon = { Icon(Icons.Default.LocalHospital, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = patientName, onValueChange = { patientName = it },
                label = { Text("Patient Name (optional)") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Text("Blood Group Needed *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BloodGroup.entries.forEach { bg ->
                    BloodGroupChip(bloodGroup = bg.display, isSelected = selectedBloodGroup == bg, onClick = { selectedBloodGroup = bg })
                }
            }

            OutlinedTextField(
                value = unitsNeeded, onValueChange = { unitsNeeded = it.filter { c -> c.isDigit() } },
                label = { Text("Units Needed *") },
                leadingIcon = { Icon(Icons.Default.Bloodtype, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Text("Urgency Level *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Urgency.entries.forEachIndexed { index, urgency ->
                    SegmentedButton(
                        selected = selectedUrgency == urgency,
                        onClick = { selectedUrgency = urgency },
                        shape = SegmentedButtonDefaults.itemShape(index, Urgency.entries.size)
                    ) { Text(urgency.display, fontSize = 12.sp) }
                }
            }

            OutlinedTextField(
                value = contactPhone, onValueChange = { contactPhone = it; onClearError() },
                label = { Text("Contact Phone *") },
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Additional Notes") },
                modifier = Modifier.fillMaxWidth(), maxLines = 3
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onCreate(hospitalName, patientName, selectedBloodGroup.display, unitsNeeded.toIntOrNull() ?: 1, selectedUrgency, contactPhone, notes) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Campaign, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Post Emergency Request", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
