#!/bin/bash
sed -i '/fun getPrescriptionsForPatient/a \
    fun getPrescriptionById(prescriptionId: String) = dao.getPrescriptionById(prescriptionId)' app/src/main/java/com/example/data/AppRepository.kt

sed -i '/fun getPrescriptionsForPatient/a \
    fun getPrescriptionById(prescriptionId: String) = repository.getPrescriptionById(prescriptionId)' app/src/main/java/com/example/ui/AppViewModel.kt
