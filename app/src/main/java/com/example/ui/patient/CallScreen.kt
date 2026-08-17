package com.example.ui.patient

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.AppViewModel
import kotlinx.coroutines.delay

@Composable
fun CallScreen(peerId: String, viewModel: AppViewModel, navController: NavController) {
    var callState by remember { mutableStateOf("Calling...") }
    var seconds by remember { mutableStateOf(0) }
    val peerInfo by viewModel.getUserById(peerId).collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(Unit) {
        delay(2000)
        callState = "Connected"
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val formatTime = { s: Int ->
        val m = s / 60
        val sec = s % 60
        String.format("%02d:%02d", m, sec)
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Face, "Profile", modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Text(peerInfo?.name ?: "Doctor", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(callState, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            if (callState == "Connected") {
                Text(formatTime(seconds), style = MaterialTheme.typography.titleLarge)
            }
            
            Spacer(modifier = Modifier.height(64.dp))
            
            LargeFloatingActionButton(
                onClick = {
                    viewModel.recordCall(peerId, seconds, if (seconds > 0) "Completed" else "Missed")
                    navController.popBackStack()
                },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ) {
                Icon(Icons.Default.CallEnd, "End Call", modifier = Modifier.size(36.dp))
            }
        }
    }
}
