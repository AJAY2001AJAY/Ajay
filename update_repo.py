with open('app/src/main/java/com/example/data/AppRepository.kt', 'r') as f:
    content = f.read()

repo_methods = """
    fun getPaymentsForPatient(patientId: String) = dao.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = dao.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = dao.getAllPayments()
    suspend fun insertPayment(payment: PaymentEntity) = dao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = dao.updatePayment(payment)
"""
if "getPaymentsForPatient" not in content:
    content = content.replace("}", repo_methods + "\n}")

with open('app/src/main/java/com/example/data/AppRepository.kt', 'w') as f:
    f.write(content)
