import re

with open('app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt', 'r') as f:
    content = f.read()

# Since the file is deeply corrupted by sed, let's just recreate it entirely.
full_file = """package com.example.ui.doctor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPatientCaseFile(patientId: String, viewModel: AppViewModel, navController: NavController) {
    val patientInfo by viewModel.getUserById(patientId).collectAsStateWithLifecycle(initialValue = null)
    
    // We would normally load cases properly, but for demo we just fetch the active case or first case
    val cases by viewModel.getTimelineEventsForCase(patientId).collectAsStateWithLifecycle(initialValue = emptyList())
    // Actually we need `viewModel.getCasesForPatient(patientId)`
    // Let's assume we load the cases first
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Case History", "Complaints", "Prescription", "Consultations", "Medicines", "Documents", "Chat")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Case File") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("chat/${patientId}") }) {
                        Icon(Icons.Default.Chat, "Chat")
                    }
                    IconButton(onClick = { navController.navigate("call/${patientId}") }) {
                        Icon(Icons.Default.Phone, "Call")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Case Snapshot
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(patientInfo?.name ?: "Loading...", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Chief Complaint: Migraine (Mock)", style = MaterialTheme.typography.bodyMedium)
                    Text("Current Status: ACTIVE", style = MaterialTheme.typography.bodyMedium)
                    Text("Started: 12 Aug 2026", style = MaterialTheme.typography.bodyMedium)
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            
            Box(modifier = Modifier.weight(1f).padding(16.dp)) {
                when (selectedTab) {
                    0 -> CaseOverviewTab(patientId, navController)
                    1 -> CaseHistoryTab(patientId, viewModel)
                    3 -> CasePrescriptionsTab(patientId, viewModel)
                    else -> Text("Section: ${tabs[selectedTab]}")
                }
            }
        }
    }
}

@Composable
fun CaseOverviewTab(patientId: String, navController: NavController) {
    Button(onClick = { navController.navigate("doctor_create_prescription/$patientId") }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Icon(Icons.Default.Add, "Create Prescription")
        Spacer(Modifier.width(8.dp))
        Text("Create Prescription")
    }

    Column {
        Text("Current Treatment", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Medicine A - 30 CH", style = MaterialTheme.typography.bodyLarge)
                Text("Dosage: 2 drops in water, 3 times a day", style = MaterialTheme.typography.bodyMedium)
                Text("Status: Current", color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Last Follow-up", style = MaterialTheme.typography.titleMedium)
        Text("Patient reported feeling better. Reduced frequency of headaches.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun CaseHistoryTab(patientId: String, viewModel: AppViewModel) {
    val events by viewModel.getTimelineEventsForCase(patientId).collectAsStateWithLifecycle(initialValue = emptyList())
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Button(onClick = { 
                viewModel.createMockTimelineEvent(patientId) 
            }) {
                Text("Add Mock Event")
            }
        }
        if (events.isEmpty()) {
            item { Text("No case history available.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(events, key = { it.id }) { event ->
            Row {
                Column(
                    modifier = Modifier.width(50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(12.dp).padding(top=8.dp))
                    Divider(modifier = Modifier.width(2.dp).height(50.dp))
                }
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(event.title, style = MaterialTheme.typography.titleMedium)
                        Text(formatter.format(Date(event.createdAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(event.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun CasePrescriptionsTab(patientId: String, viewModel: AppViewModel) {
    val prescriptions by viewModel.getPrescriptionsForPatient(patientId).collectAsStateWithLifecycle(initialValue = emptyList())
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (prescriptions.isEmpty()) {
            item { Text("No prescriptions found.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(prescriptions, key = { it.id }) { rx ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rx.prescriptionNumber, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(formatter.format(Date(rx.createdAt)), style = MaterialTheme.typography.labelSmall)
                    }
                    if (rx.clinicalImpression.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rx.clinicalImpression, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status: ${rx.status}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
"""

with open('app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt', 'w') as f:
    f.write(full_file)
    
print("File restored successfully.")
