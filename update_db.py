with open('app/src/main/java/com/example/data/AppDatabase.kt', 'r') as f:
    content = f.read()

content = content.replace("DoctorDocumentEntity::class,", "DoctorDocumentEntity::class,\n        PaymentEntity::class,")
# update version if needed, but maybe not necessary for demo

with open('app/src/main/java/com/example/data/AppDatabase.kt', 'w') as f:
    f.write(content)
