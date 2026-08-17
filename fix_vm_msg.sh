#!/bin/bash
sed -i -E 's/fun sendMessage\(peerId: String, text: String\)/fun sendMessage\(peerId: String, text: String, attachmentUrl: String? = null\)/g' app/src/main/java/com/example/ui/AppViewModel.kt
sed -i -E 's/repository.addMessage\(myId, peerId, text\)/repository.addMessage\(myId, peerId, text, attachmentUrl\)/g' app/src/main/java/com/example/ui/AppViewModel.kt
