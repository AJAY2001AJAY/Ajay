package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val role: String, // PATIENT, DOCTOR, ADMIN
    val name: String,
    val mobile: String,
    val doctorId: String? = null, // For simple assignment
    
    // Doctor verification fields
    val qualification: String? = null,
    val registrationNumber: String? = null,
    val registrationAuthority: String? = null,
    val verificationStatus: String? = null, // PENDING_VERIFICATION, VERIFIED, REJECTED, SUSPENDED
    val rejectionReason: String? = null,
    val upiId: String? = null,
    val paymentName: String? = null,
    val consultationFee: Double? = null
)

@Entity(tableName = "doctor_patient_relationships")
data class DoctorPatientRelationshipEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val doctorId: String,
    val status: String, // Active, Pending, Ended
    val assignedAt: Long
)

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val doctorId: String,
    val title: String,
    val status: String, // Active, Closed
    val dateStarted: Long,
    val lastUpdate: Long
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val title: String,
    val symptoms: String,
    val date: Long,
    val status: String // New, Reviewed
)

@Entity(tableName = "consultations")
data class ConsultationEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val patientId: String,
    val doctorId: String,
    val date: Long,
    val mode: String, // Chat, Voice
    val patientVisibleSummary: String,
    val privateClinicalNotes: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val timestamp: Long,
    val isRead: Boolean,
    val attachmentUrl: String? = null
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey val id: String,
    val callerId: String,
    val receiverId: String,
    val duration: Int, // seconds
    val status: String, // Completed, Missed, Rejected
    val timestamp: Long
)

@Entity(tableName = "prescriptions")
data class PrescriptionEntity(
    @PrimaryKey val id: String,
    val prescriptionNumber: String,
    val patientId: String,
    val doctorId: String,
    val caseId: String,
    val consultationId: String? = null,
    val medicinesJson: String,
    val clinicalImpression: String,
    val doctorInstructions: String,
    val followUpDate: Long? = null,
    val status: String,
    val createdAt: Long,
    val sentAt: Long? = null,
    val viewedAt: Long? = null,
    val revisedFrom: String? = null,
    val revisionNumber: Int = 1
) 

@Entity(tableName = "follow_ups")
data class FollowUpEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val date: Long,
    val notes: String,
    val status: String // Scheduled, Completed
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorId: String,
    val action: String,
    val targetId: String,
    val timestamp: Long,
    val reason: String? = null
)

@Entity(tableName = "doctor_documents")
data class DoctorDocumentEntity(
    @PrimaryKey val id: String,
    val doctorId: String,
    val type: String,
    val fileName: String,
    val status: String, // PENDING, UNDER_REVIEW, VERIFIED, REJECTED, RE_UPLOAD_REQUIRED
    val uploadedAt: Long,
    val rejectionReason: String? = null,
    val upiId: String? = null,
    val paymentName: String? = null,
    val consultationFee: Double? = null
)

@Entity(tableName = "case_timeline_events")
data class CaseTimelineEventEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val type: String,
    val referenceId: String?,
    val title: String,
    val description: String,
    val createdAt: Long
)

data class Medicine(
    val name: String,
    val potency: String,
    val dosage: String,
    val frequency: String,
    val duration: String,
    val quantity: String,
    val foodInstruction: String,
    val specialInstructions: String
)


@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val doctorId: String,
    val caseId: String? = null,
    val consultationId: String? = null,
    val amount: Double,
    val upiTransactionId: String,
    val paymentDate: Long,
    val status: String, // PENDING_VERIFICATION, VERIFIED, REJECTED
    val screenshotUrl: String? = null,
    val createdAt: Long,
    val verifiedAt: Long? = null,
    val verifiedBy: String? = null
)
