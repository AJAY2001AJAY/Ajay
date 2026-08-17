#!/bin/bash
sed -i '/composable("doctor_home")/a \
        composable("doctor_patient/{patientId}") {\n            val patientId = it.arguments?.getString("patientId") ?: return@composable\n            com.example.ui.doctor.DoctorPatientCaseFile(patientId, viewModel, navController)\n        }' app/src/main/java/com/example/ui/navigation/AppNavigation.kt

sed -i 's/navController.navigate("chat\/${p.id}")/navController.navigate("doctor_patient\/${p.id}")/g' app/src/main/java/com/example/ui/doctor/DoctorHome.kt
