with open('app/src/main/java/com/example/data/AppRepository.kt', 'r') as f:
    content = f.read()

if "insertRelationship" not in content:
    content = content.replace("fun getFollowUpsForCase(caseId: String) = dao.getFollowUpsForCase(caseId)", "fun getFollowUpsForCase(caseId: String) = dao.getFollowUpsForCase(caseId)\n    suspend fun insertRelationship(relationship: DoctorPatientRelationshipEntity) = dao.insertRelationship(relationship)")

with open('app/src/main/java/com/example/data/AppRepository.kt', 'w') as f:
    f.write(content)
