package com.example.ui.patient

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDoctorProfile(doctorId: String, viewModel: AppViewModel, navController: NavController) {
    val doctorInfo by viewModel.getUserById(doctorId).collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doctor Profile") },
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
            Icon(Icons.Default.Face, "Doctor", modifier = Modifier.size(120.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(doctorInfo?.name ?: "", style = MaterialTheme.typography.headlineMedium)
            Text("Homeopathy Consultant", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            
            Spacer(modifier = Modifier.height(8.dp))
            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Text("Verified", modifier = Modifier.padding(4.dp))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            
            Button(
                onClick = { navController.navigate("patient_payment/$doctorId") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Consultation & Pay")
            }
            Spacer(modifier = Modifier.height(16.dp))
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { navController.navigate("chat/$doctorId") }) {
                    Icon(Icons.Default.Chat, "Chat")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Message")
                }
                OutlinedButton(onClick = { navController.navigate("call/$doctorId") }) {
                    Icon(Icons.Default.Phone, "Call")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("About Doctor", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Dr. Amit Mehta is a highly experienced homeopath with over 15 years of clinical experience. Specializes in chronic conditions, migraines, and allergies.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Languages: English, Hindi", style = MaterialTheme.typography.bodyMedium)
                    Text("Consultation: Mon - Sat, 10 AM to 6 PM", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
