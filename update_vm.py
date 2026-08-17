with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'r') as f:
    content = f.read()

vm_methods = """
    fun getPaymentsForPatient(patientId: String) = repository.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = repository.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = repository.getAllPayments()
    fun insertPayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.insertPayment(payment) }
    fun updatePayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.updatePayment(payment) }
"""
if "getPaymentsForPatient" not in content:
    content = content.replace("}", vm_methods + "\n}")

with open('app/src/main/java/com/example/ui/AppViewModel.kt', 'w') as f:
    f.write(content)
