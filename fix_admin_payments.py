with open('app/src/main/java/com/example/ui/admin/AdminPayments.kt', 'r') as f:
    content = f.read()

import_audit = "import com.example.data.AuditLogEntity\nimport java.util.UUID\nimport com.example.data.DoctorPatientRelationshipEntity"
if "AuditLogEntity" not in content:
    content = content.replace("import com.example.ui.AppViewModel", "import com.example.ui.AppViewModel\n" + import_audit)

verify_block = """                                Button(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "VERIFIED"))
                                    // Add audit log
                                    viewModel.insertAuditLog(
                                        AuditLogEntity(
                                            id = UUID.randomUUID().toString(),
                                            actorId = "admin",
                                            action = "VERIFY_PAYMENT",
                                            targetId = payment.id,
                                            timestamp = System.currentTimeMillis()
                                        )
                                    )
                                    // create relationship if needed
                                    viewModel.createPatientDoctorRelationship(payment.patientId, payment.doctorId)
                                }) {"""

reject_block = """                                OutlinedButton(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "REJECTED"))
                                    viewModel.insertAuditLog(
                                        AuditLogEntity(
                                            id = UUID.randomUUID().toString(),
                                            actorId = "admin",
                                            action = "REJECT_PAYMENT",
                                            targetId = payment.id,
                                            timestamp = System.currentTimeMillis()
                                        )
                                    )
                                }) {"""

content = content.replace("""                                Button(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "VERIFIED"))
                                }) {""", verify_block)

content = content.replace("""                                OutlinedButton(onClick = {
                                    viewModel.updatePayment(payment.copy(status = "REJECTED"))
                                }) {""", reject_block)

with open('app/src/main/java/com/example/ui/admin/AdminPayments.kt', 'w') as f:
    f.write(content)
