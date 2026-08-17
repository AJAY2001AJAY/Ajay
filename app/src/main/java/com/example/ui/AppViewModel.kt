package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            repository.populateDemoDataIfEmpty()
        }
    }

    fun registerPatient(name: String, mobile: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = UserEntity(
                id = "pat_${System.currentTimeMillis()}",
                role = "PATIENT",
                name = name,
                mobile = mobile,
                verificationStatus = "ACTIVE"
            )
            repository.insertUser(user)
            _currentUser.value = user
            onResult(true)
        }
    }

    fun registerDoctor(
        name: String, 
        mobile: String, 
        qualification: String, 
        regNum: String, 
        authority: String, 
        documents: Map<String, String>,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val docId = "doc_${System.currentTimeMillis()}"
            val user = UserEntity(
                id = docId,
                role = "DOCTOR",
                name = name,
                mobile = mobile,
                qualification = qualification,
                registrationNumber = regNum,
                registrationAuthority = authority,
                verificationStatus = "PENDING_VERIFICATION"
            )
            repository.insertUser(user)
            
            documents.forEach { (type, fileName) ->
                repository.insertDocument(
                    com.example.data.DoctorDocumentEntity(
                        id = "doc_file_${System.currentTimeMillis()}_${(0..999).random()}",
                        doctorId = docId,
                        type = type,
                        fileName = fileName,
                        status = "PENDING",
                        uploadedAt = System.currentTimeMillis()
                    )
                )
            }
            
            // DO NOT set currentUser.value here, to keep them logged out until approved.
            onResult(true)
        }
    }

    fun getDoctorDocuments(doctorId: String) = repository.getDocumentsForDoctor(doctorId)

    fun verifyDoctorDocument(documentId: String, doctorId: String, status: String, reason: String? = null) {
        viewModelScope.launch {
            val docs = repository.getDocumentsForDoctor(doctorId).firstOrNull() ?: emptyList()
            val doc = docs.find { it.id == documentId }
            if (doc != null) {
                repository.insertDocument(doc.copy(status = status, rejectionReason = reason))
                
                // Audit log
                repository.insertAuditLog(
                    com.example.data.AuditLogEntity(
                        id = "audit_${System.currentTimeMillis()}",
                        actorId = _currentUser.value?.id ?: "unknown",
                        action = "DOCUMENT_$status",
                        targetId = documentId,
                        timestamp = System.currentTimeMillis(),
                        reason = reason
                    )
                )
            }
        }
    }

    fun login(mobile: String, otp: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val user = repository.login(mobile, otp)
            if (user != null) {
                if (user.role == "DOCTOR" && user.verificationStatus != "ACTIVE") {
                    onResult(false, "Your doctor account is ${user.verificationStatus}.") // Cannot login if not ACTIVE
                    return@launch
                }
                _currentUser.value = user
                onResult(true, null)
            } else {
                onResult(false, "Invalid credentials.")
            }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun getDoctorInfo(doctorId: String) = repository.getUserById(doctorId)
    fun getUserById(userId: String) = repository.getUserById(userId)
    
    fun getConsultations(caseId: String) = repository.getConsultationsForCase(caseId)
    
    // Patient queries
    fun getMyActiveDoctorRelationships() = _currentUser.value?.id?.let { repository.getActiveRelationshipsForPatient(it) } ?: flowOf(emptyList())
    fun getMyCases() = _currentUser.value?.id?.let { repository.getCasesForPatient(it) } ?: flowOf(emptyList())
    fun getPatientCases(patientId: String) = repository.getCasesForPatient(patientId)
    fun getCaseDetails(caseId: String) = repository.getCaseById(caseId)
    fun getComplaints(caseId: String) = repository.getComplaintsForCase(caseId)
    fun getFollowUps(caseId: String) = repository.getFollowUpsForCase(caseId)
    
    // Chat & Calls
    fun getMessages(peerId: String) = _currentUser.value?.id?.let { myId ->
        repository.getChatMessages(myId, peerId)
    } ?: flowOf(emptyList())

    fun sendMessage(peerId: String, text: String, attachmentUrl: String? = null) {
        val myId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.addMessage(myId, peerId, text, attachmentUrl)
            // Mock auto-reply if peer is a doctor
            val peer = repository.getUserById(peerId).firstOrNull()
            if (peer?.role == "DOCTOR") {
                kotlinx.coroutines.delay(2000)
                repository.addMessage(peerId, myId, "I have received your message. Let's discuss this during your next follow-up or I will check your file soon.")
            }
        }
    }

    fun getMyCalls() = _currentUser.value?.id?.let { repository.getCallsForUser(it) } ?: flowOf(emptyList())
    
    fun recordCall(peerId: String, duration: Int, status: String) {
        val myId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.addCall(myId, peerId, duration, status)
        }
    }

    // Doctor queries
    fun getMyPatients() = _currentUser.value?.id?.let { repository.getPatientsForDoctor(it) } ?: flowOf(emptyList())
    
    fun getPatientInfo(patientId: String) = repository.getUserById(patientId)

    // Admin queries
    fun getActiveDoctorCount() = repository.getActiveDoctorCount()
    fun getPendingDoctorCount() = repository.getPendingDoctorCount()
    fun getPatientCount() = repository.getPatientCount()
    fun getActiveCasesCount() = repository.getActiveCasesCount()
    fun getTimelineEventsForCase(caseId: String) = repository.getTimelineEventsForCase(caseId)
    fun insertTimelineEvent(event: com.example.data.CaseTimelineEventEntity) = viewModelScope.launch { repository.insertTimelineEvent(event) }
    fun getPrescriptionsForCase(caseId: String) = repository.getPrescriptionsForCase(caseId)
    fun getPrescriptionsForPatient(patientId: String) = repository.getPrescriptionsForPatient(patientId)
    fun getPrescriptionById(prescriptionId: String) = repository.getPrescriptionById(prescriptionId)
    fun insertPrescription(prescription: com.example.data.PrescriptionEntity) = viewModelScope.launch { repository.insertPrescription(prescription) }
    fun createMockTimelineEvent(caseId: String) {
        viewModelScope.launch {
            repository.insertTimelineEvent(com.example.data.CaseTimelineEventEntity(
                id = java.util.UUID.randomUUID().toString(),
                caseId = caseId,
                type = "MOCK",
                referenceId = null,
                title = "Mock Event",
                description = "This is a mock timeline event.",
                createdAt = System.currentTimeMillis()
            ))
        }
    }

    fun getAllDoctors() = repository.getAllDoctors()
    fun getAllUsers() = repository.getAllUsers()
    
    fun updateDoctorVerificationStatus(doctorId: String, status: String, reason: String? = null) {
        viewModelScope.launch {
            val user = repository.getUserById(doctorId).firstOrNull()
            if (user != null) {
                repository.insertUser(user.copy(verificationStatus = status, rejectionReason = reason))
                
                repository.insertAuditLog(
                    com.example.data.AuditLogEntity(
                        id = "audit_${System.currentTimeMillis()}",
                        actorId = _currentUser.value?.id ?: "unknown",
                        action = "DOCTOR_$status",
                        targetId = doctorId,
                        timestamp = System.currentTimeMillis(),
                        reason = reason
                    )
                )
            }
        }
    }

    fun submitComplaint(caseId: String, title: String, symptoms: String) {
        viewModelScope.launch {
            repository.addComplaint(caseId, title, symptoms)
        }
    }
    
    fun getPaymentsForPatient(patientId: String) = repository.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = repository.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = repository.getAllPayments()
    fun insertPayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.insertPayment(payment) }
    
    fun insertAuditLog(log: com.example.data.AuditLogEntity) = viewModelScope.launch { repository.insertAuditLog(log) }

    fun createPatientDoctorRelationship(patientId: String, doctorId: String) {
        viewModelScope.launch {
            repository.insertRelationship(
                com.example.data.DoctorPatientRelationshipEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    patientId = patientId,
                    doctorId = doctorId,
                    status = "Active",
                    assignedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updatePayment(payment: com.example.data.PaymentEntity) = viewModelScope.launch { repository.updatePayment(payment) }
}

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }


}