package com.example.ui.doctor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.data.PrescriptionEntity
import com.example.data.CaseTimelineEventEntity
import com.google.gson.Gson
import java.util.UUID

data class MedicineState(
    var name: String = "",
    var potency: String = "",
    var dosage: String = "",
    var frequency: String = "",
    var duration: String = "",
    var quantity: String = "",
    var foodInstruction: String = "",
    var specialInstructions: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorCreatePrescription(patientId: String, viewModel: AppViewModel, navController: NavController) {
    val patientInfo by viewModel.getUserById(patientId).collectAsStateWithLifecycle(initialValue = null)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    
    val medicines = remember { mutableStateListOf(MedicineState()) }
    var clinicalImpression by remember { mutableStateOf("") }
    var doctorInstructions by remember { mutableStateOf("") }
    
    val caseId = patientId 
    
    var showPreview by remember { mutableStateOf(false) }

    if (showPreview) {
        PrescriptionPreview(
            patientName = patientInfo?.name ?: "",
            medicines = medicines,
            clinicalImpression = clinicalImpression,
            doctorInstructions = doctorInstructions,
            onBack = { showPreview = false },
            onSend = {
                val gson = Gson()
                val medicinesJson = gson.toJson(medicines)
                val prescriptionId = UUID.randomUUID().toString()
                
                val prescription = PrescriptionEntity(
                    id = prescriptionId,
                    prescriptionNumber = "RX-${System.currentTimeMillis() % 10000}",
                    patientId = patientId,
                    doctorId = currentUser?.id ?: "",
                    caseId = caseId,
                    medicinesJson = medicinesJson,
                    clinicalImpression = clinicalImpression,
                    doctorInstructions = doctorInstructions,
                    status = "SENT",
                    createdAt = System.currentTimeMillis(),
                    sentAt = System.currentTimeMillis()
                )
                
                viewModel.insertPrescription(prescription)
                
                val timelineEvent = CaseTimelineEventEntity(
                    id = UUID.randomUUID().toString(),
                    caseId = caseId,
                    type = "PRESCRIPTION",
                    referenceId = prescriptionId,
                    title = "Prescription ${prescription.prescriptionNumber} issued",
                    description = "New prescription sent to patient.",
                    createdAt = System.currentTimeMillis()
                )
                viewModel.insertTimelineEvent(timelineEvent)
                
                viewModel.sendMessage(patientId, "Prescription ${prescription.prescriptionNumber} has been issued.")
                navController.popBackStack()
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Prescription") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { showPreview = true }) {
                        Text("Preview")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Patient: ${patientInfo?.name ?: ""}", style = MaterialTheme.typography.titleMedium)
            Divider()
            Text("Medicines", style = MaterialTheme.typography.titleMedium)
            
            medicines.forEachIndexed { index, med ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Medicine ${index + 1}", style = MaterialTheme.typography.labelLarge)
                            if (medicines.size > 1) {
                                IconButton(onClick = { medicines.removeAt(index) }) {
                                    Icon(Icons.Default.Delete, "Remove")
                                }
                            }
                        }
                        OutlinedTextField(value = med.name, onValueChange = { medicines[index] = med.copy(name = it) }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = med.potency, onValueChange = { medicines[index] = med.copy(potency = it) }, label = { Text("Potency") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = med.dosage, onValueChange = { medicines[index] = med.copy(dosage = it) }, label = { Text("Dosage") }, modifier = Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = med.frequency, onValueChange = { medicines[index] = med.copy(frequency = it) }, label = { Text("Frequency") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = med.duration, onValueChange = { medicines[index] = med.copy(duration = it) }, label = { Text("Duration") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = med.specialInstructions, onValueChange = { medicines[index] = med.copy(specialInstructions = it) }, label = { Text("Instructions") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            
            Button(
                onClick = { medicines.add(MedicineState()) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Add, "Add Medicine")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Another Medicine")
            }
            
            Divider()
            
            OutlinedTextField(
                value = clinicalImpression,
                onValueChange = { clinicalImpression = it },
                label = { Text("Diagnosis / Clinical Impression") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            OutlinedTextField(
                value = doctorInstructions,
                onValueChange = { doctorInstructions = it },
                label = { Text("Doctor Instructions") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionPreview(
    patientName: String,
    medicines: List<MedicineState>,
    clinicalImpression: String,
    doctorInstructions: String,
    onBack: () -> Unit,
    onSend: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prescription Preview") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Edit")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = onSend,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Send to Patient")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("PRESCRIPTION", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
            
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Patient: $patientName", style = MaterialTheme.typography.titleMedium)
                }
            }
            
            if (clinicalImpression.isNotBlank()) {
                Text("Clinical Impression:", style = MaterialTheme.typography.titleSmall)
                Text(clinicalImpression, style = MaterialTheme.typography.bodyMedium)
            }
            
            Text("Medicines", style = MaterialTheme.typography.titleMedium)
            
            medicines.forEachIndexed { index, med ->
                if (med.name.isNotBlank()) {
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
            
            if (doctorInstructions.isNotBlank()) {
                Text("Doctor Instructions:", style = MaterialTheme.typography.titleSmall)
                Text(doctorInstructions, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
