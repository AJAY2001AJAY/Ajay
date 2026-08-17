package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CaseEntity::class,
        ComplaintEntity::class,
        MessageEntity::class,
        CallEntity::class,
        PrescriptionEntity::class,
        FollowUpEntity::class,
        DoctorPatientRelationshipEntity::class,
        ConsultationEntity::class,
        AuditLogEntity::class,
        DoctorDocumentEntity::class,
        PaymentEntity::class,
        CaseTimelineEventEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "homeopathy_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
