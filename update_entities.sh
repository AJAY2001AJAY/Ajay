#!/bin/bash
sed -i 's/val isRead: Boolean/val isRead: Boolean,\n    val attachmentUrl: String? = null/g' app/src/main/java/com/example/data/Entities.kt

cat << 'INNER_EOF' >> app/src/main/java/com/example/data/Entities.kt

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
INNER_EOF
