#!/bin/bash
find app/src/main/java/com/example/ui -name "*.kt" -type f | while read file; do
    if grep -q "collectAsState" "$file"; then
        # Check if already has collectAsStateWithLifecycle
        if ! grep -q "collectAsStateWithLifecycle" "$file"; then
            # Replace collectAsState(initial = X) with collectAsStateWithLifecycle(initialValue = X)
            sed -i -E 's/collectAsState\(initial =/collectAsStateWithLifecycle\(initialValue =/g' "$file"
            # Replace empty collectAsState() with collectAsStateWithLifecycle()
            sed -i -E 's/collectAsState\(\)/collectAsStateWithLifecycle\(\)/g' "$file"
            
            # Add import
            sed -i '/import androidx.compose.runtime.collectAsState/a import androidx.lifecycle.compose.collectAsStateWithLifecycle' "$file"
            
            # If the original import was just runtime.*, we add the explicit import
            if ! grep -q "import androidx.lifecycle.compose.collectAsStateWithLifecycle" "$file"; then
                sed -i 's/import androidx.compose.runtime.*/&\nimport androidx.lifecycle.compose.collectAsStateWithLifecycle/g' "$file"
            fi
        fi
    fi
done
