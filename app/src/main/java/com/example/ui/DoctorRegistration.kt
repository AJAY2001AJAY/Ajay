package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorRegistration(viewModel: AppViewModel, navController: NavController) {
    var currentStep by remember { mutableStateOf(1) }
    
    // State for inputs
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var regNum by remember { mutableStateOf("") }
    var authority by remember { mutableStateOf("") }
    var showOtp by remember { mutableStateOf(false) }
    var otp by remember { mutableStateOf("") }
    
    // State for Consent
    var consent1 by remember { mutableStateOf(false) }
    var consent2 by remember { mutableStateOf(false) }
    
    // Fake Verification
    var regVerified by remember { mutableStateOf(false) }
    
    // Uploaded Documents
    var uploadedDocs by remember { mutableStateOf(mapOf<String, String>()) }
    var showDocError by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doctor Application", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 1) currentStep-- else navController.navigateUp()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            // Progress
            LinearProgressIndicator(
                progress = currentStep / 7f,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Step $currentStep of 7", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))
            
            when (currentStep) {
                1 -> {
                    Text("Personal Information", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Full Legal Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = mobile, onValueChange = { mobile = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (showOtp) {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = otp, onValueChange = { otp = it },
                            label = { Text("OTP (Demo: 123456)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = { showOtp = true }) {
                            Text("Send OTP")
                        }
                    }
                }
                2 -> {
                    Text("Professional Qualification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = qualification, onValueChange = { qualification = it },
                        label = { Text("Primary Qualification (e.g. BHMS)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = "", onValueChange = { },
                        label = { Text("University") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                3 -> {
                    Text("Professional Registration", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = regNum, onValueChange = { regNum = it },
                        label = { Text("Registration Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = authority, onValueChange = { authority = it },
                        label = { Text("Registration Authority") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { regVerified = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                        Text(if (regVerified) "✓ Registration information submitted" else "Verify Registration")
                    }
                    if (regVerified) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Demo verification — official verification will be required in production.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
                4 -> {
                    Text("Identity Verification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Identity verification pending", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                5 -> {
                    Text("Professional Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = "", onValueChange = { },
                        label = { Text("Professional Bio") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3
                    )
                }
                6 -> {
                    Text("Professional Documents", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Please upload all mandatory documents in PDF, JPG, or PNG format.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val requiredDocs = listOf("Qualification Certificate", "Registration Certificate", "Identity Document", "Profile Photo")
                    
                    requiredDocs.forEach { docType ->
                        val fileName = uploadedDocs[docType]
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = com.example.ui.patient.borderStroke()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(docType, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                if (fileName != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(fileName, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row {
                                        TextButton(onClick = { 
                                            // Mock preview
                                        }) { Text("Preview") }
                                        TextButton(onClick = { 
                                            val newMap = uploadedDocs.toMutableMap()
                                            newMap.remove(docType)
                                            uploadedDocs = newMap
                                        }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Remove") }
                                    }
                                } else {
                                    Button(onClick = {
                                        val newMap = uploadedDocs.toMutableMap()
                                        newMap[docType] = "mock_${docType.replace(" ", "_").lowercase()}.pdf"
                                        uploadedDocs = newMap
                                    }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                                        Text("Upload Document")
                                    }
                                    Text("Status: Not Uploaded", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    if (showDocError) {
                        Text("Please upload all required professional documents before submitting your application.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                7 -> {
                    Text("Declaration", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = consent1, onCheckedChange = { consent1 = it })
                        Text("I confirm that the information and documents submitted by me are accurate and belong to me.")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = consent2, onCheckedChange = { consent2 = it })
                        Text("I understand that my doctor account will remain inactive until verification and approval are completed.")
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    if (currentStep == 6) {
                        val requiredDocs = listOf("Qualification Certificate", "Registration Certificate", "Identity Document", "Profile Photo")
                        if (requiredDocs.all { uploadedDocs.containsKey(it) }) {
                            showDocError = false
                            currentStep++
                        } else {
                            showDocError = true
                        }
                    } else if (currentStep < 7) {
                        currentStep++
                    } else {
                        if (consent1 && consent2) {
                            viewModel.registerDoctor(name, mobile, qualification, regNum, authority, uploadedDocs) { success ->
                                if (success) {
                                    navController.navigate("doctor_application_submitted") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = if (currentStep == 7) consent1 && consent2 else true
            ) {
                Text(if (currentStep < 7) "Next" else "Submit for Verification", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DoctorApplicationSubmitted(navController: NavController) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Application Submitted", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("⏳ Pending Verification", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Application ID: DR-APPLICATION-${System.currentTimeMillis().toString().takeLast(6)}")
            Spacer(modifier = Modifier.height(24.dp))
            Text("Your application has been submitted for verification. You will be able to access the doctor panel after approval.", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(modifier = Modifier.height(48.dp))
            Button(onClick = { navController.navigate("landing") { popUpTo(0) { inclusive = true } } }) {
                Text("Back to Home")
            }
        }
    }
}
