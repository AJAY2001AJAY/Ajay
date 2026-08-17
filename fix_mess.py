import re

files_to_fix = [
    'app/src/main/java/com/example/data/Daos.kt',
    'app/src/main/java/com/example/data/AppRepository.kt',
    'app/src/main/java/com/example/ui/AppViewModel.kt'
]

repo_methods = """
    fun getPaymentsForPatient(patientId: String) = dao.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = dao.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = dao.getAllPayments()
    suspend fun insertPayment(payment: PaymentEntity) = dao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = dao.updatePayment(payment)
"""

dao_methods = """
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

vm_methods = """
    fun getPaymentsForPatient(patientId: String) = repository.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = repository.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = repository.getAllPayments()
    fun insertPayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.insertPayment(payment) }
    fun updatePayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.updatePayment(payment) }
"""

def clean_file(path, bad_string):
    with open(path, 'r') as f:
        content = f.read()
    
    # replace the bad_string + "\n}" back to "}"
    # wait, the bad script did: content = content.replace("}", bad_string + "\n}")
    # so we replace (bad_string + "\n}") with "}"
    
    content = content.replace(bad_string + "\n}", "}")
    content = content.replace(bad_string, "")
    
    # then add it properly at the end before the last closing brace
    content = content[:content.rfind("}")] + bad_string + "\n}"
    
    with open(path, 'w') as f:
        f.write(content)

clean_file('app/src/main/java/com/example/data/AppRepository.kt', repo_methods)
clean_file('app/src/main/java/com/example/data/Daos.kt', dao_methods)
clean_file('app/src/main/java/com/example/ui/AppViewModel.kt', vm_methods)
