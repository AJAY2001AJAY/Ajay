package com.example.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import com.example.ui.patient.borderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVerification(viewModel: AppViewModel, navController: NavController) {
    val allDoctors by viewModel.getAllDoctors().collectAsStateWithLifecycle(initialValue = emptyList())
    val pendingDoctors = allDoctors.filter { it.verificationStatus == "PENDING_VERIFICATION" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Verification Queue") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (pendingDoctors.isEmpty()) {
                item {
                    Text("No pending applications.", modifier = Modifier.padding(16.dp))
                }
            }
            
            items(pendingDoctors, key = { it.id }) { doc ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate("admin_verify_doc/${doc.id}") },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = borderStroke()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(doc.name, style = MaterialTheme.typography.titleMedium)
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = CircleShape) {
                                Text(
                                    "PENDING",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Reg: ${doc.registrationNumber ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)
                        Text("Mobile: ${doc.mobile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Recently Reviewed", style = MaterialTheme.typography.titleMedium)
            }
            
            val reviewedDoctors = allDoctors.filter { it.verificationStatus == "ACTIVE" || it.verificationStatus == "REJECTED" }
            items(reviewedDoctors, key = { it.id }) { doc ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = borderStroke()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(doc.name, style = MaterialTheme.typography.titleSmall)
                            Text(doc.verificationStatus ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            if (doc.verificationStatus == "ACTIVE") Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (doc.verificationStatus == "ACTIVE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
