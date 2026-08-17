#!/bin/bash
sed -i 's/text = { Text(text = title, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Visible) }/text = { Text(text = title, maxLines = 1, softWrap = false) }/g' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
sed -i 's/selectedTabIndex = selectedTab,/selectedTabIndex = selectedTab,\n                modifier = Modifier.fillMaxWidth(),/g' app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt
