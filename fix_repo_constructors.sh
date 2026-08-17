#!/bin/bash
# Remove the mock prescription
sed -i -e '/val prescription1 = PrescriptionEntity(/,/dao.insertPrescription(prescription1)/d' app/src/main/java/com/example/data/AppRepository.kt

# Remove the addPrescription function
sed -i -e '/suspend fun addPrescription(caseId: String, doctorId: String, details: String) {/,/}/d' app/src/main/java/com/example/data/AppRepository.kt
