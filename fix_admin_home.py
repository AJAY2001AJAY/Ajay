with open('app/src/main/java/com/example/ui/admin/AdminHome.kt', 'r') as f:
    content = f.read()

payment_menu = """                AdminMenuCard(Icons.Default.Payment, "Payments Verification", "Verify UPI Payments") {
                    navController.navigate("admin_payments")
                }
                Spacer(modifier = Modifier.height(12.dp))
"""

if "Payments Verification" not in content:
    content = content.replace('AdminMenuCard(Icons.Default.Folder, "Cases", "Overview of active cases") {}', payment_menu + '                AdminMenuCard(Icons.Default.Folder, "Cases", "Overview of active cases") {}')
    
    # ensure icon is imported
    if "import androidx.compose.material.icons.filled.Payment" not in content:
        content = content.replace("import androidx.compose.material.icons.filled.Person", "import androidx.compose.material.icons.filled.Person\nimport androidx.compose.material.icons.filled.Payment")

with open('app/src/main/java/com/example/ui/admin/AdminHome.kt', 'w') as f:
    f.write(content)
