with open('app/src/main/java/com/example/ui/patient/PatientDoctorProfile.kt', 'r') as f:
    content = f.read()

btn_row = """
            Button(
                onClick = { navController.navigate("patient_payment/$doctorId") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Consultation & Pay")
            }
            Spacer(modifier = Modifier.height(16.dp))
"""

content = content.replace("Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {", btn_row + "Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {")

with open('app/src/main/java/com/example/ui/patient/PatientDoctorProfile.kt', 'w') as f:
    f.write(content)
