package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AppRepository(private val dao: AppDao) {

    suspend fun populateDemoDataIfEmpty() {
        val doctor = dao.getUserByMobile("8888888888")
        if (doctor == null) {
            val demoDoctor = UserEntity(
                id = "doc_1",
                role = "DOCTOR",
                name = "Dr. Amit Mehta",
                mobile = "8888888888",
                qualification = "BHMS",
                registrationNumber = "DEMO-VERIFIED-001",
                verificationStatus = "ACTIVE"
            )
            val pendingDoctor = UserEntity(
                id = "doc_2",
                role = "DOCTOR",
                name = "Dr. Priya Sharma",
                mobile = "8888888889",
                verificationStatus = "PENDING_VERIFICATION"
            )
            val rejectedDoctor = UserEntity(
                id = "doc_3",
                role = "DOCTOR",
                name = "Dr. Demo Kumar",
                mobile = "8888888890",
                verificationStatus = "REJECTED",
                rejectionReason = "Required registration information not verified"
            )
            
            val demoPatient = UserEntity(
                id = "pat_1",
                role = "PATIENT",
                name = "Rahul Sharma",
                mobile = "9999999999",
                doctorId = "doc_1"
            )
            val demoAdmin = UserEntity(
                id = "admin_1",
                role = "SUPER_ADMIN",
                name = "Platform Owner",
                mobile = "7777777777"
            )
            dao.insertUsers(listOf(demoDoctor, pendingDoctor, rejectedDoctor, demoPatient, demoAdmin))

            val docs = listOf("Qualification Certificate", "Registration Certificate", "Identity Document", "Profile Photo").mapIndexed { index, type ->
                DoctorDocumentEntity(
                    id = "doc_file_2_$index",
                    doctorId = "doc_2",
                    type = type,
                    fileName = "mock_${type.replace(" ", "_").lowercase()}.pdf",
                    status = "PENDING",
                    uploadedAt = System.currentTimeMillis()
                )
            }
            docs.forEach { dao.insertDocument(it) }

            val relationship = DoctorPatientRelationshipEntity(
                id = "rel_1",
                patientId = "pat_1",
                doctorId = "doc_1",
                status = "Active",
                assignedAt = System.currentTimeMillis() - 86400000L * 10
            )
            dao.insertRelationship(relationship)

            val case1 = CaseEntity(
                id = "case_1",
                patientId = "pat_1",
                doctorId = "doc_1",
                title = "Migraine",
                status = "Active",
                dateStarted = System.currentTimeMillis() - 86400000L * 5, // 5 days ago
                lastUpdate = System.currentTimeMillis()
            )
            dao.insertCase(case1)

            val complaint1 = ComplaintEntity(
                id = "comp_1",
                caseId = "case_1",
                title = "Severe throbbing pain",
                symptoms = "Left side headache, nausea, light sensitivity",
                date = System.currentTimeMillis() - 86400000L * 4,
                status = "Reviewed"
            )
            dao.insertComplaint(complaint1)

            val message1 = MessageEntity(
                id = "msg_1",
                senderId = "pat_1",
                receiverId = "doc_1",
                text = "Doctor, headache is better today but still present in the morning.",
                timestamp = System.currentTimeMillis() - 3600000L,
                isRead = true
            )
            val message2 = MessageEntity(
                id = "msg_2",
                senderId = "doc_1",
                receiverId = "pat_1",
                text = "Good to hear, Rahul. Continue the current prescription for another week.",
                timestamp = System.currentTimeMillis() - 1800000L,
                isRead = true
            )
            dao.insertMessage(message1)
            dao.insertMessage(message2)


            val followUp1 = FollowUpEntity(
                id = "fu_1",
                caseId = "case_1",
                date = System.currentTimeMillis() + 86400000L * 2, // 2 days from now
                notes = "Check frequency of migraines",
                status = "Scheduled"
            )
            dao.insertFollowUp(followUp1)
            
            val call1 = CallEntity(
                id = "call_1",
                callerId = "pat_1",
                receiverId = "doc_1",
                duration = 512,
                status = "Completed",
                timestamp = System.currentTimeMillis() - 86400000L
            )
            dao.insertCall(call1)
        }
    }

    suspend fun login(mobile: String, otp: String): UserEntity? {
        // Simplified auth check for demo
        if (otp == "123456") {
            return dao.getUserByMobile(mobile)
        }
        return null
    }
    
    fun getUserById(id: String) = dao.getUserById(id)
    fun getPatientsForDoctor(doctorId: String) = dao.getPatientsForDoctor(doctorId)
    fun getCasesForPatient(patientId: String) = dao.getCasesForPatient(patientId)
    fun getCasesForDoctor(doctorId: String) = dao.getCasesForDoctor(doctorId)
    fun getCaseById(caseId: String) = dao.getCaseById(caseId)
    fun getComplaintsForCase(caseId: String) = dao.getComplaintsForCase(caseId)
    fun getConsultationsForCase(caseId: String) = dao.getConsultationsForCase(caseId)
    fun getChatMessages(user1: String, user2: String) = dao.getChatMessages(user1, user2)
    fun getCallsForUser(userId: String) = dao.getCallsForUser(userId)
    fun getPrescriptionsForCase(caseId: String) = dao.getPrescriptionsForCase(caseId)
    fun getFollowUpsForCase(caseId: String) = dao.getFollowUpsForCase(caseId)
    suspend fun insertRelationship(relationship: DoctorPatientRelationshipEntity) = dao.insertRelationship(relationship)
    
    fun getActiveRelationshipsForPatient(patientId: String) = dao.getActiveRelationshipsForPatient(patientId)
    fun getActiveRelationshipsForDoctor(doctorId: String) = dao.getActiveRelationshipsForDoctor(doctorId)
    
    fun getAllUsers() = dao.getAllUsers()
    fun getActiveDoctorCount() = dao.getActiveDoctorCount()
    fun getPendingDoctorCount() = dao.getPendingDoctorCount()
    fun getPatientCount() = dao.getPatientCount()
    fun getActiveCasesCount() = dao.getActiveCasesCount()

    fun getAllDoctors() = dao.getAllDoctors()
    
    suspend fun insertUser(user: UserEntity) = dao.insertUser(user)
    
    fun getDocumentsForDoctor(doctorId: String) = dao.getDocumentsForDoctor(doctorId)
    fun getTimelineEventsForCase(caseId: String) = dao.getTimelineEventsForCase(caseId)
    fun getPrescriptionsForPatient(patientId: String) = dao.getPrescriptionsForPatient(patientId)
    fun getPrescriptionById(prescriptionId: String) = dao.getPrescriptionById(prescriptionId)
    suspend fun insertPrescription(prescription: PrescriptionEntity) = dao.insertPrescription(prescription)
    suspend fun insertTimelineEvent(event: CaseTimelineEventEntity) = dao.insertTimelineEvent(event)
    suspend fun insertDocument(document: DoctorDocumentEntity) = dao.insertDocument(document)
    suspend fun insertAuditLog(log: AuditLogEntity) = dao.insertAuditLog(log)

    suspend fun addComplaint(caseId: String, title: String, symptoms: String) {
        val complaint = ComplaintEntity(
            id = UUID.randomUUID().toString(),
            caseId = caseId,
            title = title,
            symptoms = symptoms,
            date = System.currentTimeMillis(),
            status = "New"
        )
        dao.insertComplaint(complaint)
        // Also update case
        // In real app, we'd have a transaction
    }

    suspend fun addMessage(senderId: String, receiverId: String, text: String, attachmentUrl: String? = null) {
        val msg = MessageEntity(
            id = UUID.randomUUID().toString(),
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            attachmentUrl = attachmentUrl
        )
        dao.insertMessage(msg)
    }

    suspend fun addCall(callerId: String, receiverId: String, duration: Int, status: String) {
        val call = CallEntity(
            id = UUID.randomUUID().toString(),
            callerId = callerId,
            receiverId = receiverId,
            duration = duration,
            status = status,
            timestamp = System.currentTimeMillis()
        )
        dao.insertCall(call)
    }
    

    fun getPaymentsForPatient(patientId: String) = dao.getPaymentsForPatient(patientId)
    fun getPaymentsForDoctor(doctorId: String) = dao.getPaymentsForDoctor(doctorId)
    fun getAllPayments() = dao.getAllPayments()
    suspend fun insertPayment(payment: PaymentEntity) = dao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = dao.updatePayment(payment)

}