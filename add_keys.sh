#!/bin/bash
find app/src/main/java -name "*.kt" -type f -exec sed -i -E 's/items\((cases|complaints|prescriptions|followUps|patients|pendingDoctors|reviewedDoctors|doctorDocs)\) \{ (c|r|f|p|doc) ->/items(\1, key = \{ \2.id \}) \{ \2 ->/g' {} +
