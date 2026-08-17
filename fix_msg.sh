#!/bin/bash
sed -i -E 's/fun addMessage\(senderId: String, receiverId: String, text: String\)/fun addMessage\(senderId: String, receiverId: String, text: String, attachmentUrl: String? = null\)/g' app/src/main/java/com/example/data/AppRepository.kt
sed -i -E 's/isRead = false/isRead = false,\n            attachmentUrl = attachmentUrl/g' app/src/main/java/com/example/data/AppRepository.kt
