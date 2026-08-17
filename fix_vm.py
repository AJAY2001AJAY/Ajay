with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
methods_to_move = []
in_factory_methods = False

for line in lines:
    if "fun getPaymentsForPatient" in line and "AppViewModelFactory" not in line and len(new_lines) > 220:
        in_factory_methods = True
    
    if in_factory_methods:
        methods_to_move.append(line)
        if "updatePayment" in line:
            in_factory_methods = False
    else:
        new_lines.append(line)

# find the end of AppViewModel
# AppViewModel ends right before AppViewModelFactory
insert_idx = -1
for i, line in enumerate(new_lines):
    if "class AppViewModelFactory" in line:
        insert_idx = i - 1 # before the blank line or }
        break

while "}" not in new_lines[insert_idx]:
    insert_idx -= 1

# insert before the closing brace of AppViewModel
new_lines = new_lines[:insert_idx] + methods_to_move + new_lines[insert_idx:]

with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'w') as f:
    f.writelines(new_lines)
