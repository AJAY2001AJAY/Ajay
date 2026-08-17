#!/bin/bash
sed -i 's/fun CaseOverviewTab()/fun CaseOverviewTab(patientId: String, navController: NavController)/g' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
sed -i 's/0 -> CaseOverviewTab()/0 -> CaseOverviewTab(patientId, navController)/g' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
sed -i '/fun CaseOverviewTab(/a \
    Button(onClick = { navController.navigate("doctor_create_prescription/$patientId") }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {\n        Icon(Icons.Default.Add, "Create Prescription")\n        Spacer(Modifier.width(8.dp))\n        Text("Create Prescription")\n    }' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
