#!/bin/bash
sed -i '/item {/,$!b' app/src/main/java/com/example/ui/patient/PatientCaseDetail.kt
cat << 'INNER_EOF' > /tmp/replacement_items.kt
            item {
                Text("Prescriptions", style = MaterialTheme.typography.titleLarge)
            }
            items(prescriptions, key = { it.id }) { r ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Prescription: ${r.prescriptionNumber}", style = MaterialTheme.typography.titleMedium)
                        Text("Date: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(r.createdAt))}", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(r.clinicalImpression, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { navController.navigate("patient_prescription/${r.id}") }) { Text("View Details") }
                    }
                }
            }
            item {
                Text("Follow-ups", style = MaterialTheme.typography.titleLarge)
            }
            items(followUps, key = { it.id }) { f ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Due: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(f.date))}", style = MaterialTheme.typography.titleMedium)
                        Text(f.notes)
                    }
                }
            }
        }
    }
}
INNER_EOF

# Remove everything after the "Prescriptions" title and insert our new code
sed -i '/Text("Prescriptions", style = MaterialTheme.typography.titleLarge)/,$d' app/src/main/java/com/example/ui/patient/PatientCaseDetail.kt
cat /tmp/replacement_items.kt >> app/src/main/java/com/example/ui/patient/PatientCaseDetail.kt

