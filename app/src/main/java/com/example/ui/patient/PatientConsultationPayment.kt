package com.example.ui.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.data.PaymentEntity
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientConsultationPayment(doctorId: String, viewModel: AppViewModel, navController: NavController) {
    val doctorInfo by viewModel.getUserById(doctorId).collectAsStateWithLifecycle(initialValue = null)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var upiTransactionId by remember { mutableStateOf("") }
    
    val fee = doctorInfo?.consultationFee ?: 500.0
    val upiId = doctorInfo?.upiId ?: "doctor@upi"
    val paymentName = doctorInfo?.paymentName ?: doctorInfo?.name ?: "Doctor"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Consultation Payment") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Face, "Doctor", modifier = Modifier.size(80.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(doctorInfo?.name ?: "", style = MaterialTheme.typography.titleLarge)
            Text("Homeopathy Consultant", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Payment Details", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Consultation Fee:", style = MaterialTheme.typography.bodyLarge)
                        Text("₹${fee}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("UPI ID:", style = MaterialTheme.typography.labelMedium)
                    Text(upiId, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Name:", style = MaterialTheme.typography.labelMedium)
                    Text(paymentName, style = MaterialTheme.typography.bodyLarge)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Please make the payment using Google Pay or any UPI app, then confirm below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val uri = Uri.parse("upi://pay?pa=$upiId&pn=${Uri.encode(paymentName)}&am=$fee&cu=INR")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // UPI app not found
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pay with GPay / UPI")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = { showConfirmationDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("I've Completed Payment")
            }
        }
        
        if (showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmationDialog = false },
                title = { Text("Submit Payment Details") },
                text = {
                    Column {
                        Text("Please enter the UPI Transaction ID (UTR) for verification.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = upiTransactionId,
                            onValueChange = { upiTransactionId = it },
                            label = { Text("UPI Transaction ID / UTR") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (upiTransactionId.isNotBlank()) {
                                val payment = PaymentEntity(
                                    id = UUID.randomUUID().toString(),
                                    patientId = currentUser?.id ?: "",
                                    doctorId = doctorId,
                                    amount = fee,
                                    upiTransactionId = upiTransactionId,
                                    paymentDate = System.currentTimeMillis(),
                                    status = "PENDING_VERIFICATION",
                                    createdAt = System.currentTimeMillis()
                                )
                                viewModel.insertPayment(payment)
                                showConfirmationDialog = false
                                navController.popBackStack()
                                // Or navigate to a success screen
                            }
                        }
                    ) {
                        Text("Submit")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmationDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
