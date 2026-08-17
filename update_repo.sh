#!/bin/bash
sed -i '/fun getDocumentsForDoctor/a \
    fun getTimelineEventsForCase(caseId: String) = dao.getTimelineEventsForCase(caseId)\n    suspend fun insertTimelineEvent(event: CaseTimelineEventEntity) = dao.insertTimelineEvent(event)' app/src/main/java/com/example/data/AppRepository.kt
