#!/bin/bash
sed -i 's/val prescriptions by viewModel.getPrescriptions(caseId).collectAsStateWithLifecycle(initialValue = emptyList())/val prescriptions by viewModel.getPrescriptionsForCase(caseId).collectAsStateWithLifecycle(initialValue = emptyList())/g' app/src/main/java/com/example/ui/patient/PatientCaseDetail.kt
