package com.example.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.ui.patient.borderStroke
import kotlinx.coroutines.flow.firstOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVerifyDoc(doctorId: String, viewModel: AppViewModel, navController: NavController) {
    var doctor by remember { mutableStateOf<com.example.data.UserEntity?>(null) }
    
    LaunchedEffect(doctorId) {
        doctor = viewModel.getUserById(doctorId).firstOrNull()
    }
    
    val doctorDocs by viewModel.getDoctorDocuments(doctorId).collectAsStateWithLifecycle(initialValue = emptyList())
    val verifiedCount = doctorDocs.count { it.status == "VERIFIED" }
    val pendingCount = doctorDocs.count { it.status == "PENDING" || it.status == "UNDER_REVIEW" }
    val reuploadCount = doctorDocs.count { it.status == "RE_UPLOAD_REQUIRED" || it.status == "REJECTED" }
    
    val allDocsVerified = doctorDocs.isNotEmpty() && pendingCount == 0 && reuploadCount == 0
    
    var showRejectDialog by remember { mutableStateOf<String?>(null) } // document ID
    var rejectReason by remember { mutableStateOf("") }
    
    if (showRejectDialog != null) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = null },
            title = { Text("Reject Document") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Reason for rejection") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.verifyDoctorDocument(showRejectDialog!!, doctorId, "REJECTED", rejectReason)
                    showRejectDialog = null
                    rejectReason = ""
                }) { Text("Reject") }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = null }) { Text("Cancel") }
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Review") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (doctor != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Identity & Qualification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = borderStroke()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Name", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            Text(doctor!!.name, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Mobile", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            Text(doctor!!.mobile, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Qualification", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            Text(doctor!!.qualification ?: "Not Provided", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                
                item {
                    Text("Professional Registration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = borderStroke()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Registration Number", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            Text(doctor!!.registrationNumber ?: "Not Provided", style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Button(
                                onClick = { /* Demo Verification Flow */ },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Verify NCH Registration")
                            }
                        }
                    }
                }
                
                item {
                    Text("Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("✓ $verifiedCount Verified   ⏳ $pendingCount Pending   ⚠ $reuploadCount Re-upload Required", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                
                items(doctorDocs.size, key = { doctorDocs[it].id }) { index ->
                    val doc = doctorDocs[index]
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = borderStroke()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(doc.type, fontWeight = FontWeight.Bold)
                                    Text(doc.fileName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Status: ${doc.status}", style = MaterialTheme.typography.labelMedium, color = if(doc.status == "VERIFIED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            if (doc.status != "VERIFIED") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TextButton(onClick = { viewModel.verifyDoctorDocument(doc.id, doctorId, "RE_UPLOAD_REQUIRED") }) {
                                        Text("Request Re-upload")
                                    }
                                    TextButton(onClick = { showRejectDialog = doc.id }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                                        Text("Reject")
                                    }
                                    Button(onClick = { viewModel.verifyDoctorDocument(doc.id, doctorId, "VERIFIED") }) {
                                        Text("Mark Verified")
                                    }
                                }
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Admin Decision", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewModel.updateDoctorVerificationStatus(doctorId, "REJECTED", "Admin Review Failed")
                                navController.navigateUp()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Reject")
                        }
                        Button(
                            onClick = {
                                viewModel.updateDoctorVerificationStatus(doctorId, "ACTIVE")
                                navController.navigateUp()
                            },
                            modifier = Modifier.weight(1f),
                            enabled = allDocsVerified
                        ) {
                            Text("Approve")
                        }
                    }
                    if (!allDocsVerified) {
                        Text("All documents must be verified to approve this application.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}
