with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'r') as f:
    content = f.read()

new_methods = """
    fun insertAuditLog(log: com.example.data.AuditLogEntity) = viewModelScope.launch { repository.insertAuditLog(log) }

    fun createPatientDoctorRelationship(patientId: String, doctorId: String) {
        viewModelScope.launch {
            repository.insertPatientDoctorRelationship(
                com.example.data.DoctorPatientRelationshipEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    patientId = patientId,
                    doctorId = doctorId,
                    status = "Active",
                    assignedAt = System.currentTimeMillis()
                )
            )
        }
    }
"""

content = content.replace("fun updatePayment", new_methods + "\n    fun updatePayment")

with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'w') as f:
    f.write(content)
