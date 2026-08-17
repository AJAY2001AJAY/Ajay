import re

with open('app/src/main/java/com/example/data/Entities.kt', 'r') as f:
    content = f.read()

# Add upiId, paymentName, consultationFee to UserEntity
content = content.replace("val rejectionReason: String? = null", "val rejectionReason: String? = null,\n    val upiId: String? = null,\n    val paymentName: String? = null,\n    val consultationFee: Double? = null")

# Add PaymentEntity
payment_entity = """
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
"""

if "PaymentEntity" not in content:
    content = content + "\n" + payment_entity

with open('app/src/main/java/com/example/data/Entities.kt', 'w') as f:
    f.write(content)
