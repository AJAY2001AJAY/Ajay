with open('app/src/main/java/com/example/ui/navigation/AppNavigation.kt', 'r') as f:
    content = f.read()

payment_route = """        composable("patient_payment/{doctorId}") { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            com.example.ui.patient.PatientConsultationPayment(doctorId, viewModel, navController)
        }
"""
if "patient_payment" not in content:
    content = content.replace('composable("login")', payment_route + '        composable("login")')

with open('app/src/main/java/com/example/ui/navigation/AppNavigation.kt', 'w') as f:
    f.write(content)
