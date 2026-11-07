package com.example.callrecap.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import androidx.room.TypeConverters
import com.example.callrecap.util.deviceCountryIso
import com.example.callrecap.util.normalizeNumber

@Database(
    entities = [CallLogEntity::class],
    version = 4,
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

        // Removes duplicate calls, then makes the database refuse new ones
        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "DELETE FROM call_logs WHERE id NOT IN " +
                        "(SELECT MIN(id) FROM call_logs GROUP BY timestamp, phone_number)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_call_logs_timestamp_phone_number " +
                        "ON call_logs (timestamp, phone_number)"
                )
            }
        }

        // E.164 needs the phone's country, so this can't be plain SQL
        internal fun migration3To4(countryIso: String) = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE call_logs ADD COLUMN normalized_number TEXT NOT NULL DEFAULT ''")
                val numbers = database.query("SELECT DISTINCT phone_number FROM call_logs").use { cursor ->
                    buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
                }
                numbers.forEach { number ->
                    database.execSQL(
                        "UPDATE call_logs SET normalized_number = ? WHERE phone_number = ?",
                        arrayOf(normalizeNumber(number, countryIso), number)
                    )
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "call_log_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, migration3To4(deviceCountryIso(context)))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}