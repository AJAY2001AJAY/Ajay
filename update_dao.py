with open('app/src/main/java/com/example/data/Daos.kt', 'r') as f:
    content = f.read()

payment_dao_methods = """
    @Query("SELECT * FROM payments WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getPaymentsForPatient(patientId: String): kotlinx.coroutines.flow.Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE doctorId = :doctorId ORDER BY createdAt DESC")
    fun getPaymentsForDoctor(doctorId: String): kotlinx.coroutines.flow.Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun getAllPayments(): kotlinx.coroutines.flow.Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Update
    suspend fun updatePayment(payment: PaymentEntity)
"""
if "getPaymentsForPatient" not in content:
    content = content.replace("}", payment_dao_methods + "\n}")

with open('app/src/main/java/com/example/data/Daos.kt', 'w') as f:
    f.write(content)
