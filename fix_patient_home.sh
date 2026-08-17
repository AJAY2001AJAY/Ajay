#!/bin/bash
# Remove the bad prescriptions declaration if it exists in the wrong place
sed -i '/val prescriptions by/d' app/src/main/java/com/example/ui/patient/PatientHome.kt
sed -i '/val myDoctorId/a \    val prescriptions by viewModel.getPrescriptionsForPatient(currentUser?.id ?: "").collectAsStateWithLifecycle(initialValue = emptyList())' app/src/main/java/com/example/ui/patient/PatientHome.kt
