#!/bin/bash
cat << 'INNER_EOF' >> app/src/main/java/com/example/data/Daos.kt

    // Timeline Events
    @Query("SELECT * FROM case_timeline_events WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun getTimelineEventsForCase(caseId: String): Flow<List<CaseTimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: CaseTimelineEventEntity)
}
INNER_EOF
# Remove the old closing brace that was at the end of the file
sed -i -e '/^}$/d' app/src/main/java/com/example/data/Daos.kt
# Add the closing brace back at the end
echo "}" >> app/src/main/java/com/example/data/Daos.kt
