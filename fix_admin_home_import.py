with open('app/src/main/java/com/example/ui/admin/AdminHome.kt', 'r') as f:
    content = f.read()

if "import androidx.compose.material.icons.filled.Payment" not in content:
    content = content.replace("import androidx.compose.material.icons.filled.Person", "import androidx.compose.material.icons.filled.Person\nimport androidx.compose.material.icons.filled.Payment")

with open('app/src/main/java/com/example/ui/admin/AdminHome.kt', 'w') as f:
    f.write(content)
