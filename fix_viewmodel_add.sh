#!/bin/bash
sed -i -e '/fun addPrescription(caseId: String, details: String) {/,/}/d' app/src/main/java/com/example/ui/AppViewModel.kt
