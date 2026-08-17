with open('app/src/main/java/com/example/ui/navigation/AppNavigation.kt', 'r') as f:
    content = f.read()

admin_payment_route = """        composable("admin_payments") {
            com.example.ui.admin.AdminPayments(viewModel, navController)
        }
"""
if "admin_payments" not in content:
    content = content.replace('composable("admin_verification")', admin_payment_route + '        composable("admin_verification")')

with open('app/src/main/java/com/example/ui/navigation/AppNavigation.kt', 'w') as f:
    f.write(content)
