#!/bin/bash
cat << 'INNER_EOF' > /tmp/replacement.kt
            onSend = {
                val gson = Gson()
                val medicinesJson = gson.toJson(medicines)
                val prescriptionId = UUID.randomUUID().toString()
                
                val prescription = PrescriptionEntity(
                    id = prescriptionId,
                    prescriptionNumber = "RX-${System.currentTimeMillis() % 10000}",
                    patientId = patientId,
                    doctorId = currentUser?.id ?: "",
                    caseId = caseId,
                    medicinesJson = medicinesJson,
                    clinicalImpression = clinicalImpression,
                    doctorInstructions = doctorInstructions,
                    status = "SENT",
                    createdAt = System.currentTimeMillis(),
                    sentAt = System.currentTimeMillis()
                )
                
                viewModel.insertPrescription(prescription)
                
                val timelineEvent = CaseTimelineEventEntity(
                    id = UUID.randomUUID().toString(),
                    caseId = caseId,
                    type = "PRESCRIPTION",
                    referenceId = prescriptionId,
                    title = "Prescription ${prescription.prescriptionNumber} issued",
                    description = "New prescription sent to patient.",
                    createdAt = System.currentTimeMillis()
                )
                viewModel.insertTimelineEvent(timelineEvent)
                
                viewModel.sendMessage(patientId, "Prescription ${prescription.prescriptionNumber} has been issued.")
                navController.popBackStack()
            }
INNER_EOF
sed -i '/onSend = {/,/navController.popBackStack()/c \            onSend = {\n                val gson = Gson()\n                val medicinesJson = gson.toJson(medicines)\n                val prescriptionId = UUID.randomUUID().toString()\n                val prescription = PrescriptionEntity(\n                    id = prescriptionId,\n                    prescriptionNumber = "RX-${System.currentTimeMillis() % 10000}",\n                    patientId = patientId,\n                    doctorId = currentUser?.id ?: "",\n                    caseId = caseId,\n                    medicinesJson = medicinesJson,\n                    clinicalImpression = clinicalImpression,\n                    doctorInstructions = doctorInstructions,\n                    status = "SENT",\n                    createdAt = System.currentTimeMillis(),\n                    sentAt = System.currentTimeMillis()\n                )\n                viewModel.insertPrescription(prescription)\n                val timelineEvent = CaseTimelineEventEntity(\n                    id = UUID.randomUUID().toString(),\n                    caseId = caseId,\n                    type = "PRESCRIPTION",\n                    referenceId = prescriptionId,\n                    title = "Prescription ${prescription.prescriptionNumber} issued",\n                    description = "New prescription sent to patient.",\n                    createdAt = System.currentTimeMillis()\n                )\n                viewModel.insertTimelineEvent(timelineEvent)\n                viewModel.sendMessage(patientId, "Prescription ${prescription.prescriptionNumber} has been issued.")\n                navController.popBackStack()\n            }' app/src/main/java/com/example/ui/doctor/DoctorCreatePrescription.kt

sed -i '/            }/d' app/src/main/java/com/example/ui/doctor/DoctorCreatePrescription.kt
