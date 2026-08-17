import re

with open('app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt', 'r') as f:
    content = f.read()

# The file is currently corrupted from line 76 onwards. 
# We'll just replace the Box and ScrollableTabRow part entirely.

good_part = """
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            
            Box(modifier = Modifier.weight(1f).padding(16.dp)) {
                when (selectedTab) {
                    0 -> CaseOverviewTab(patientId, navController)
                    1 -> CaseHistoryTab(patientId, viewModel)
                    3 -> CasePrescriptionsTab(patientId, viewModel)
                    else -> Text("Section: ${tabs[selectedTab]}")
                }
            }
        }
    }
}

@Composable
fun CaseOverviewTab(patientId: String, navController: NavController) {
"""

# Find the start of ScrollableTabRow
start_idx = content.find("ScrollableTabRow(")
# Find the start of CaseOverviewTab
end_idx = content.find("@Composable\nfun CaseOverviewTab")

if start_idx != -1 and end_idx != -1:
    new_content = content[:start_idx] + good_part.strip() + "\n\n" + content[end_idx:]
    with open('app/src/main/java/com/example/ui/doctor/DoctorPatientCaseFile.kt', 'w') as f:
        f.write(new_content)
    print("Fixed!")
else:
    print("Could not find boundaries")
