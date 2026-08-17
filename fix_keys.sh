#!/bin/bash
find app/src/main/java -name "*.kt" -type f -exec sed -i -E 's/key = \{ [c|r|f|p|doc]+\.id \}/key = \{ it.id \}/g' {} +
