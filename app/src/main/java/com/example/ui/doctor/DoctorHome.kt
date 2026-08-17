package com.example.ui.doctor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorHome(viewModel: AppViewModel, navController: NavController) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val patients by viewModel.getMyPatients().collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dr. ${currentUser?.name?.removePrefix("Dr. ") ?: ""}") },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        navController.navigate("login") { popUpTo(0) }
                    }) {
                        Icon(Icons.Default.ExitToApp, "Logout")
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    DashboardCard("Total Patients", patients.size.toString(), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(16.dp))
                    DashboardCard("Active Cases", patients.size.toString(), Modifier.weight(1f))
                }
            }

            item {
                Text("My Patients", style = MaterialTheme.typography.titleLarge)
            }
            
            items(patients, key = { it.id }) { p ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        // For demo, just opening chat directly
                        navController.navigate("doctor_patient/${p.id}")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text("Mobile: ${p.mobile}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row {
                            IconButton(onClick = { navController.navigate("chat/${p.id}") }) {
                                Icon(Icons.Default.Chat, "Chat")
                            }
                            IconButton(onClick = { navController.navigate("call/${p.id}") }) {
                                Icon(Icons.Default.Phone, "Call")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
