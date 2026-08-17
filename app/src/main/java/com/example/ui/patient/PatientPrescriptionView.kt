package com.example.ui.patient

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.ui.doctor.MedicineState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientPrescriptionView(prescriptionId: String, viewModel: AppViewModel, navController: NavController) {
    val prescription by viewModel.getPrescriptionById(prescriptionId).collectAsStateWithLifecycle(initialValue = null)
    val doctorInfo by viewModel.getUserById(prescription?.doctorId ?: "").collectAsStateWithLifecycle(initialValue = null)
    
    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prescription Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (prescription?.status == "SENT") {
                Button(
                    onClick = {
                        prescription?.let {
                            viewModel.insertPrescription(it.copy(status = "VIEWED", viewedAt = System.currentTimeMillis()))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text("Mark as Viewed")
                }
            }
        }
    ) { padding ->
        if (prescription == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val rx = prescription!!
        val gson = Gson()
        val type = object : TypeToken<List<MedicineState>>() {}.type
        val medicines: List<MedicineState> = try {
            gson.fromJson(rx.medicinesJson, type) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(rx.prescriptionNumber, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Doctor: ${doctorInfo?.name ?: ""}", style = MaterialTheme.typography.titleMedium)
                        Text("Date: ${formatter.format(Date(rx.createdAt))}", style = MaterialTheme.typography.bodyMedium)
                        Text("Status: ${rx.status}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            
            if (rx.clinicalImpression.isNotBlank()) {
                item {
                    Text("Clinical Impression:", style = MaterialTheme.typography.titleSmall)
                    Text(rx.clinicalImpression, style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            item {
                Text("Medicines", style = MaterialTheme.typography.titleMedium)
            }
            
            medicines.forEachIndexed { index, med ->
                if (med.name.isNotBlank()) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Text("${index + 1}. ${med.name} - ${med.potency}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                            Text("Dosage: ${med.dosage} | Frequency: ${med.frequency} | Duration: ${med.duration}", style = MaterialTheme.typography.bodyMedium)
                            if (med.specialInstructions.isNotBlank()) {
                                Text("Instructions: ${med.specialInstructions}", style = MaterialTheme.typography.bodySmall)
                            }
                            Divider(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
            
            if (rx.doctorInstructions.isNotBlank()) {
                item {
                    Text("Doctor Instructions:", style = MaterialTheme.typography.titleSmall)
                    Text(rx.doctorInstructions, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
