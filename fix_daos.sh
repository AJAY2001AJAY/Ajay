#!/bin/bash
cat << 'INNER_EOF' >> app/src/main/java/com/example/data/Daos.kt
    @Query("SELECT * FROM prescriptions WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getPrescriptionsForPatient(patientId: String): Flow<List<PrescriptionEntity>>
}
INNER_EOF
sed -i -e '/^}$/d' app/src/main/java/com/example/data/Daos.kt
echo "}" >> app/src/main/java/com/example/data/Daos.kt
