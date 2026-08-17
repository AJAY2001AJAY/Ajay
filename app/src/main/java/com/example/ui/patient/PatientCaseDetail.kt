package com.example.ui.patient

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientCaseDetail(caseId: String, viewModel: AppViewModel, navController: NavController) {
    val caseEntity by viewModel.getCaseDetails(caseId).collectAsStateWithLifecycle(initialValue = null)
    val complaints by viewModel.getComplaints(caseId).collectAsStateWithLifecycle(initialValue = emptyList())
    val prescriptions by viewModel.getPrescriptionsForCase(caseId).collectAsStateWithLifecycle(initialValue = emptyList())
    val followUps by viewModel.getFollowUps(caseId).collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(caseEntity?.title ?: "Case Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Case Status: ${caseEntity?.status}", style = MaterialTheme.typography.titleMedium)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
            
            item {
                Text("Complaints", style = MaterialTheme.typography.titleLarge)
            }
            items(complaints, key = { it.id }) { c ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(c.title, style = MaterialTheme.typography.titleMedium)
                        Text(c.symptoms)
                    }
                }
            }

            item {
                Text("Prescriptions", style = MaterialTheme.typography.titleLarge)
            }
            items(prescriptions, key = { it.id }) { r ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Prescription: ${r.prescriptionNumber}", style = MaterialTheme.typography.titleMedium)
                        Text("Date: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(r.createdAt))}", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(r.clinicalImpression, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { navController.navigate("patient_prescription/${r.id}") }) { Text("View Details") }
                    }
                }
            }
            item {
                Text("Follow-ups", style = MaterialTheme.typography.titleLarge)
            }
            items(followUps, key = { it.id }) { f ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Due: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(f.date))}", style = MaterialTheme.typography.titleMedium)
                        Text(f.notes)
                    }
                }
            }
        }
    }
}
