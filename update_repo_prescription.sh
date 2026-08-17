#!/bin/bash
sed -i '/fun getTimelineEventsForCase/a \
    fun getPrescriptionsForCase(caseId: String) = dao.getPrescriptionsForCase(caseId)\n    fun getPrescriptionsForPatient(patientId: String) = dao.getPrescriptionsForPatient(patientId)\n    suspend fun insertPrescription(prescription: PrescriptionEntity) = dao.insertPrescription(prescription)' app/src/main/java/com/example/data/AppRepository.kt
