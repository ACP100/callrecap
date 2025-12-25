//package com.example.callrecap.data.local
//
//import androidx.room.Database
//import androidx.room.Room
//import androidx.room.RoomDatabase
//import android.content.Context
//import androidx.room.TypeConverters
//
//@Database(
//    entities = [CallLogEntity::class],
//    version = 1,
//    exportSchema = false
//)
//@TypeConverters(DateConverters::class) // <--- Add this line
//abstract class AppDatabase : RoomDatabase() {
//    abstract fun callLogDao(): CallLogDao
//
//    companion object {
//        @Volatile
//        private var INSTANCE: AppDatabase? = null
//
//        fun getDatabase(context: Context): AppDatabase {
//            return INSTANCE ?: synchronized(this) {
//                val instance = Room.databaseBuilder(
//                    context.applicationContext,
//                    AppDatabase::class.java,
//                    "call_log_database"
//                ).build()
//                INSTANCE = instance
//                instance
//            }
//        }
//    }
//}
package com.example.callrecap.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import androidx.room.TypeConverters

@Database(
    entities = [CallLogEntity::class],
    version = 2,  // Incremented from 1 to 2
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun callLogDao(): CallLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from version 1 to 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE call_logs ADD COLUMN timestamp INTEGER DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "call_log_database"
                )
                    .addMigrations(MIGRATION_1_2)  // Add migration
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}