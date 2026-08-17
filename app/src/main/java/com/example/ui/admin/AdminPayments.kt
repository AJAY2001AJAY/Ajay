package com.example.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.data.AuditLogEntity
import java.util.UUID
import com.example.data.DoctorPatientRelationshipEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPayments(viewModel: AppViewModel, navController: NavController) {
    val payments by viewModel.getAllPayments().collectAsStateWithLifecycle(initialValue = emptyList())
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment Verification") },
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
            if (payments.isEmpty()) {
                item {
                    Text("No payments found.")
                }
            }
            
            items(payments, key = { it.id }) { payment ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹${payment.amount}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(payment.status, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Patient ID: ${payment.patientId}", style = MaterialTheme.typography.bodySmall)
                        Text("Doctor ID: ${payment.doctorId}", style = MaterialTheme.typography.bodySmall)
                        Text("UTR: ${payment.upiTransactionId}", style = MaterialTheme.typography.bodyMedium)
                        Text("Date: ${formatter.format(Date(payment.paymentDate))}", style = MaterialTheme.typography.bodySmall)
                        
                        if (payment.status == "PENDING_VERIFICATION") {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "REJECTED"))
                                    viewModel.insertAuditLog(
                                        AuditLogEntity(
                                            id = UUID.randomUUID().toString(),
                                            actorId = "admin",
                                            action = "REJECT_PAYMENT",
                                            targetId = payment.id,
                                            timestamp = System.currentTimeMillis()
                                        )
                                    )
                                }) {
                                    Icon(Icons.Default.Close, "Reject")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "VERIFIED"))
                                    // Add audit log
                                    viewModel.insertAuditLog(
                                        AuditLogEntity(
                                            id = UUID.randomUUID().toString(),
                                            actorId = "admin",
                                            action = "VERIFY_PAYMENT",
                                            targetId = payment.id,
                                            timestamp = System.currentTimeMillis()
                                        )
                                    )
                                    // create relationship if needed
                                    viewModel.createPatientDoctorRelationship(payment.patientId, payment.doctorId)
                                }) {
                                    Icon(Icons.Default.Check, "Verify")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Verify")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
