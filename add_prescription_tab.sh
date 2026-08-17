#!/bin/bash
cat << 'INNER_EOF' >> app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt

@Composable
fun CasePrescriptionsTab(patientId: String, viewModel: AppViewModel) {
    val prescriptions by viewModel.getPrescriptionsForPatient(patientId).collectAsStateWithLifecycle(initialValue = emptyList())
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (prescriptions.isEmpty()) {
            item { Text("No prescriptions found.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(prescriptions, key = { it.id }) { rx ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rx.prescriptionNumber, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(formatter.format(Date(rx.createdAt)), style = MaterialTheme.typography.labelSmall)
                    }
                    if (rx.clinicalImpression.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rx.clinicalImpression, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status: ${rx.status}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
INNER_EOF

sed -i 's/else -> Text("Section: ${tabs\[selectedTab\]}")/3 -> CasePrescriptionsTab(patientId, viewModel)\n                    else -> Text("Section: ${tabs[selectedTab]}")/g' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
