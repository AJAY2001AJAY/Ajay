package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = 'DOCTOR'")
    fun getAllDoctors(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE doctorId = :doctorId")
    fun getPatientsForDoctor(doctorId: String): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'DOCTOR' AND verificationStatus = 'ACTIVE'")
    fun getActiveDoctorCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'DOCTOR' AND verificationStatus = 'PENDING_VERIFICATION'")
    fun getPendingDoctorCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'PATIENT'")
    fun getPatientCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'Active'")
    fun getActiveCasesCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    // Cases
    @Query("SELECT * FROM cases WHERE patientId = :patientId ORDER BY lastUpdate DESC")
    fun getCasesForPatient(patientId: String): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE doctorId = :doctorId ORDER BY lastUpdate DESC")
    fun getCasesForDoctor(doctorId: String): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    fun getCaseById(caseId: String): Flow<CaseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity)

    // Complaints
    @Query("SELECT * FROM complaints WHERE caseId = :caseId ORDER BY date DESC")
    fun getComplaintsForCase(caseId: String): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    // Messages
    @Query("SELECT * FROM messages WHERE (senderId = :user1 AND receiverId = :user2) OR (senderId = :user2 AND receiverId = :user1) ORDER BY timestamp DESC")
    fun getChatMessages(user1: String, user2: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Calls
    @Query("SELECT * FROM calls WHERE callerId = :userId OR receiverId = :userId ORDER BY timestamp DESC")
    fun getCallsForUser(userId: String): Flow<List<CallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(call: CallEntity)

    // Prescriptions
    @Query("SELECT * FROM prescriptions WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun getPrescriptionsForCase(caseId: String): Flow<List<PrescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(prescription: PrescriptionEntity)

    // Follow-ups
    @Query("SELECT * FROM follow_ups WHERE caseId = :caseId ORDER BY date DESC")
    fun getFollowUpsForCase(caseId: String): Flow<List<FollowUpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUp(followUp: FollowUpEntity)

    // DoctorPatientRelationships
    @Query("SELECT * FROM doctor_patient_relationships WHERE patientId = :patientId AND status = 'Active'")
    fun getActiveRelationshipsForPatient(patientId: String): Flow<List<DoctorPatientRelationshipEntity>>

    @Query("SELECT * FROM doctor_patient_relationships WHERE doctorId = :doctorId AND status = 'Active'")
    fun getActiveRelationshipsForDoctor(doctorId: String): Flow<List<DoctorPatientRelationshipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelationship(relationship: DoctorPatientRelationshipEntity)

    // Consultations
    @Query("SELECT * FROM consultations WHERE caseId = :caseId ORDER BY date DESC")
    fun getConsultationsForCase(caseId: String): Flow<List<ConsultationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: ConsultationEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    // Doctor Documents
    @Query("SELECT * FROM doctor_documents WHERE doctorId = :doctorId")
    fun getDocumentsForDoctor(doctorId: String): Flow<List<DoctorDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DoctorDocumentEntity)

    // Timeline Events
    @Query("SELECT * FROM case_timeline_events WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun getTimelineEventsForCase(caseId: String): Flow<List<CaseTimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: CaseTimelineEventEntity)
    @Query("SELECT * FROM prescriptions WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getPrescriptionsForPatient(patientId: String): Flow<List<PrescriptionEntity>>
    @Query("SELECT * FROM prescriptions WHERE id = :prescriptionId")
    fun getPrescriptionById(prescriptionId: String): Flow<PrescriptionEntity?>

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

}