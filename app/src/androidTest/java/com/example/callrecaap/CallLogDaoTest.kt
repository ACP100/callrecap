package com.example.callrecaap

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.callrecap.data.local.AppDatabase
import com.example.callrecap.data.local.CallLogDao
import com.example.callrecap.data.local.CallLogEntity
import com.example.callrecap.util.normalizeNumber
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import java.util.Date

@RunWith(AndroidJUnit4::class)
class CallLogDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: CallLogDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).build()
        dao = db.callLogDao()
    }

    @After
    fun tearDown() = db.close()

    private fun call(
        millis: Long,
        number: String = "111",
        name: String? = null,
        type: Int = 1,
        duration: Long = 60,
        normalized: String = number
    ): CallLogEntity {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        return CallLogEntity(
            phoneNumber = number,
            contactName = name,
            callType = type,
            callDate = Date(millis),
            callDuration = duration,
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            normalizedNumber = normalized
        )
    }

    private fun localTime(hour: Int, minute: Int = 0): Long = Calendar.getInstance().run {
        clear()
        set(2024, Calendar.MARCH, 12, hour, minute) // a Tuesday
        timeInMillis
    }

    @Test
    fun syncingTheSameCallTwiceKeepsOneRow() = runBlocking {
        val calls = listOf(call(localTime(12)))
        dao.insertAll(calls)
        dao.insertAll(calls)
        assertEquals(1, dao.getTotalCallsCount(2024))
    }

    @Test
    fun oneContactWithTwoNumberFormatsIsOnePerson() = runBlocking {
        dao.insertAll(
            listOf(
                call(localTime(12), number = "+919876543210", name = "Asha"),
                call(localTime(13), number = "09876543210", name = "Asha")
            )
        )
        assertEquals(1, dao.getTotalUniqueContacts(2024))
        assertEquals(2, dao.getTopContactsOverall(2024).single().call_count)
    }

    @Test
    fun unsavedNumberInTwoFormatsIsOnePerson() = runBlocking {
        val e164 = normalizeNumber("09876543210", "in")
        assertEquals("+919876543210", e164)
        dao.insertAll(
            listOf(
                call(localTime(12), number = "+919876543210", normalized = e164),
                call(localTime(13), number = "09876543210", normalized = e164)
            )
        )
        assertEquals(1, dao.getTotalUniqueContacts(2024))
        assertEquals(2, dao.getTopContactsOverall(2024).single().call_count)
    }

    @Test
    fun onlyRealCallsCountAsConversations() = runBlocking {
        dao.insertAll(
            listOf(
                call(localTime(9)),
                call(localTime(10), type = 2, duration = 0), // outgoing, not picked up
                call(localTime(11), type = 3, duration = 0), // missed
                call(localTime(12), type = 5, duration = 0), // rejected
                call(localTime(13), type = 6, duration = 0) // blocked
            )
        )
        assertEquals(4, dao.getTotalCallsCount(2024))
        assertEquals(1, dao.getConversationCount(2024))
        assertEquals(2, dao.getCallTypeCount(2024, listOf(3, 4, 5)))
    }

    @Test
    fun longestCallIgnoresVoicemail() = runBlocking {
        dao.insertAll(
            listOf(
                call(localTime(9), name = "Asha", duration = 300),
                call(localTime(10), name = "Voicemail", type = 4, duration = 900)
            )
        )
        assertEquals(300L, dao.getLongestCallDuration(2024))
        assertEquals("Asha", dao.getLongestCallContact(2024))
    }

    @Test
    fun unansweredCallsDoNotCountAsPeopleTalkedTo() = runBlocking {
        dao.insertAll(
            listOf(
                call(localTime(12), number = "111"),
                call(localTime(13), number = "222", type = 3, duration = 0)
            )
        )
        assertEquals(1, dao.getTotalUniqueContacts(2024))
    }

    @Test
    fun upgradeFromVersion2RemovesDuplicatesAndOpens() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test"
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, 0, null).use { old ->
            old.execSQL(
                "CREATE TABLE call_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "phone_number TEXT NOT NULL, contact_name TEXT, call_type INTEGER NOT NULL, " +
                    "call_date INTEGER NOT NULL, call_duration INTEGER NOT NULL, year INTEGER NOT NULL, " +
                    "month INTEGER NOT NULL, day_of_month INTEGER NOT NULL, hour INTEGER NOT NULL, " +
                    "timestamp INTEGER NOT NULL)"
            )
            repeat(2) {
                old.execSQL(
                    "INSERT INTO call_logs (phone_number, call_type, call_date, call_duration, " +
                        "year, month, day_of_month, hour, timestamp) VALUES ('111', 1, 5, 60, 2024, 3, 12, 9, 5)"
                )
            }
            listOf("+919876543210" to 6, "09876543210" to 7).forEach { (number, time) ->
                old.execSQL(
                    "INSERT INTO call_logs (phone_number, call_type, call_date, call_duration, " +
                        "year, month, day_of_month, hour, timestamp) VALUES ('$number', 1, $time, 60, 2024, 3, 12, 9, $time)"
                )
            }
            old.version = 2
        }

        val upgraded = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(AppDatabase.MIGRATION_2_3, AppDatabase.migration3To4("IN"))
            .build()
        // Room checks the upgraded tables against the entity here and throws on a mismatch
        assertEquals(3, upgraded.callLogDao().getTotalCallsCount(2024))
        // Both formats of the same unsaved number become one person
        assertEquals(2, upgraded.callLogDao().getTotalUniqueContacts(2024))
        upgraded.close()
        context.deleteDatabase(name)
        Unit
    }

    @Test
    fun busiestDayUsesLocalTime() = runBlocking {
        // Run at both ends of the day, so any time zone offset moves at least one call
        dao.insertAll(listOf(call(localTime(0, 30)), call(localTime(23, 30), number = "222")))
        assertEquals("Tuesday", dao.getBusiestDayOfWeek(2024))
        assertEquals(2, dao.getBusiestDayCallCount(2024))
    }
}
