package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DriverProfileEntity::class,
        RideEntity::class,
        PayoutTransactionEntity::class,
        KycDocumentEntity::class,
        SafetyAlertEntity::class,
        CommunityEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class Cap10Database : RoomDatabase() {
    abstract fun cap10Dao(): Cap10Dao

    companion object {
        @Volatile
        private var INSTANCE: Cap10Database? = null

        fun getInstance(context: Context): Cap10Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Cap10Database::class.java,
                    "cap10_driver.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).cap10Dao()
                                dao.upsertProfile(SeedData.defaultProfile)
                                dao.insertRides(SeedData.initialRides())
                                dao.insertTransactions(SeedData.initialTransactions())
                                dao.insertKycDocuments(SeedData.initialKycDocs())
                                dao.insertSafetyAlerts(SeedData.initialSafetyAlerts())
                                dao.insertCommunityEvents(SeedData.initialCommunityEvents())
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
