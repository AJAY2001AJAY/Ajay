#!/bin/bash
cat << 'INNER_EOF' >> app/src/main/java/com/example/data/Daos.kt
    @Query("SELECT * FROM prescriptions WHERE id = :prescriptionId")
    fun getPrescriptionById(prescriptionId: String): Flow<PrescriptionEntity?>
}
INNER_EOF
sed -i -e '/^}$/d' app/src/main/java/com/example/data/Daos.kt
echo "}" >> app/src/main/java/com/example/data/Daos.kt
