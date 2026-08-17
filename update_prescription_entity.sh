#!/bin/bash
sed -i 's/data class PrescriptionEntity(/data class PrescriptionEntity(\n    @PrimaryKey val id: String,\n    val prescriptionNumber: String,\n    val patientId: String,\n    val doctorId: String,\n    val caseId: String,\n    val consultationId: String? = null,\n    val medicinesJson: String,\n    val clinicalImpression: String,\n    val doctorInstructions: String,\n    val followUpDate: Long? = null,\n    val status: String,\n    val createdAt: Long,\n    val sentAt: Long? = null,\n    val viewedAt: Long? = null,\n    val revisedFrom: String? = null,\n    val revisionNumber: Int = 1\n) \/\/ REPLACED/g' app/src/main/java/com/example/data/Entities.kt

# Remove the old fields
sed -i '/\/\/ REPLACED/,/)/{/\/\/ REPLACED/!{/)/!d}}' app/src/main/java/com/example/data/Entities.kt
sed -i 's/\/\/ REPLACED//g' app/src/main/java/com/example/data/Entities.kt
