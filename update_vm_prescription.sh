#!/bin/bash
sed -i '/fun getTimelineEventsForCase/a \
    fun getPrescriptionsForCase(caseId: String) = repository.getPrescriptionsForCase(caseId)\n    fun getPrescriptionsForPatient(patientId: String) = repository.getPrescriptionsForPatient(patientId)\n    fun insertPrescription(prescription: com.example.data.PrescriptionEntity) = viewModelScope.launch { repository.insertPrescription(prescription) }' app/src/main/java/com/example/ui/AppViewModel.kt
