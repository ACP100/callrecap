package com.example.callrecap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.callrecap.data.model.TopContact
import kotlinx.coroutines.flow.Flow
import androidx.room.ColumnInfo

// Calls that really happened: incoming, outgoing, answered on another device
private const val TALKED = "call_type IN (1, 2, 7)"

@Dao
interface CallLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(callLogs: List<CallLogEntity>)

    @Query("SELECT * FROM call_logs WHERE year = :year ORDER BY call_date DESC")
    fun getCallLogsByYear(year: Int): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE year = :year AND month = :month ORDER BY call_date DESC")
    fun getCallLogsByMonth(year: Int, month: Int): Flow<List<CallLogEntity>>

    // Blocked calls (type 6) never rang, so they aren't part of the user's year
    @Query("SELECT COUNT(*) FROM call_logs WHERE year = :year AND call_type != 6")
    suspend fun getTotalCallsCount(year: Int): Int

    @Query("SELECT COUNT(*) FROM call_logs WHERE year = :year AND call_duration > 0 AND $TALKED")
    suspend fun getConversationCount(year: Int): Int

    @Query("SELECT SUM(call_duration) FROM call_logs WHERE year = :year AND $TALKED")
    suspend fun getTotalCallDuration(year: Int): Long?

    @Query("SELECT COUNT(*) FROM call_logs WHERE year = :year AND call_type IN (:callTypes)")
    suspend fun getCallTypeCount(year: Int, callTypes: List<Int>): Int

    @Query("SELECT MIN(year) FROM call_logs")
    suspend fun getEarliestYear(): Int?

    @Query("""
        SELECT 
            hour, 
            COUNT(*) AS call_count
        FROM call_logs 
        WHERE year = :year AND $TALKED
        GROUP BY hour 
        ORDER BY hour
    """)
    suspend fun getCallsByHour(year: Int): List<HourData>

    @Query("""
        SELECT 
            month, 
            COUNT(*) AS call_count
        FROM call_logs 
        WHERE year = :year AND $TALKED
        GROUP BY month 
        ORDER BY month
    """)
    suspend fun getCallsByMonth(year: Int): List<MonthData>

    // Top contacts overall
    @Query("""
        SELECT 
            COALESCE(contact_name, normalized_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year AND call_type != 6
        GROUP BY COALESCE(contact_name, normalized_number)
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopContactsOverall(year: Int): List<TopContact>

    // People actually spoken to, so unanswered and missed calls don't count
    @Query("SELECT COUNT(DISTINCT COALESCE(contact_name, normalized_number)) FROM call_logs WHERE year = :year AND call_duration > 0")
    suspend fun getTotalUniqueContacts(year: Int): Int

    // Top contacts you called (outgoing calls)
    @Query("""
        SELECT 
            COALESCE(contact_name, normalized_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year AND call_type = 2
        GROUP BY COALESCE(contact_name, normalized_number)
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopCalledContacts(year: Int): List<TopContact>

    // Top contacts who called you (incoming calls)
    @Query("""
        SELECT 
            COALESCE(contact_name, normalized_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year AND call_type = 1
        GROUP BY COALESCE(contact_name, normalized_number)
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopReceivedContacts(year: Int): List<TopContact>

    @Query("SELECT MAX(call_duration) FROM call_logs WHERE year = :year AND $TALKED")
    suspend fun getLongestCallDuration(year: Int): Long?

    @Query("""
        SELECT hour 
        FROM call_logs 
        WHERE year = :year AND $TALKED
        GROUP BY hour 
        ORDER BY COUNT(*) DESC 
        LIMIT 1
    """)
    suspend fun getBusiestHour(year: Int): Int?

    @Query("""
        SELECT month 
        FROM call_logs 
        WHERE year = :year AND $TALKED
        GROUP BY month 
        ORDER BY COUNT(*) DESC 
        LIMIT 1
    """)
    suspend fun getBusiestMonth(year: Int): Int?

    @Query("SELECT COUNT(DISTINCT COALESCE(contact_name, normalized_number)) FROM call_logs WHERE year = :year AND call_type = 2")
    suspend fun getUniqueOutgoingContacts(year: Int): Int

    @Query("SELECT COUNT(DISTINCT COALESCE(contact_name, normalized_number)) FROM call_logs WHERE year = :year AND call_type = 1")
    suspend fun getUniqueIncomingContacts(year: Int): Int

    @Query("DELETE FROM call_logs")
    suspend fun deleteAll()

    @Query("""
    SELECT 
        COALESCE(contact_name, normalized_number) as contact_name,
        phone_number as phone_number,
        COUNT(*) as call_count,
        SUM(call_duration) as total_duration
    FROM call_logs
    WHERE year = :year AND call_type = 1
    GROUP BY COALESCE(contact_name, normalized_number)
    ORDER BY call_count DESC
    LIMIT 10
""")
    suspend fun getTopIncomingCallers(year: Int): List<TopContact>

    @Query("""
    SELECT 
        CASE 
            WHEN day_of_week = 1 THEN 'Sunday'
            WHEN day_of_week = 2 THEN 'Monday'
            WHEN day_of_week = 3 THEN 'Tuesday'
            WHEN day_of_week = 4 THEN 'Wednesday'
            WHEN day_of_week = 5 THEN 'Thursday'
            WHEN day_of_week = 6 THEN 'Friday'
            WHEN day_of_week = 7 THEN 'Saturday'
            ELSE 'Unknown'
        END as busiest_day
    FROM (
        SELECT 
            CAST(strftime('%w', timestamp/1000, 'unixepoch', 'localtime') AS INTEGER) + 1 as day_of_week,
            COUNT(*) as call_count
        FROM call_logs
        WHERE year = :year
            AND $TALKED
        GROUP BY day_of_week
        ORDER BY call_count DESC
        LIMIT 1
    )
""")
    suspend fun getBusiestDayOfWeek(year: Int): String?

    @Query("""
    SELECT MAX(call_count) as max_calls
    FROM (
        SELECT 
            COUNT(*) as call_count
        FROM call_logs 
        WHERE year = :year
            AND $TALKED
        GROUP BY strftime('%w', timestamp/1000, 'unixepoch', 'localtime')
    )
""")
    suspend fun getBusiestDayCallCount(year: Int): Int?

    @Query("""
    SELECT COALESCE(contact_name, normalized_number) as contact_name
    FROM call_logs 
    WHERE year = :year AND $TALKED
    ORDER BY call_duration DESC, timestamp DESC
    LIMIT 1
""")
    suspend fun getLongestCallContact(year: Int): String?

}

data class MonthData(
    val month: Int,

    @ColumnInfo(name = "call_count")
    val callCount: Int
)

data class HourData(
    val hour: Int,

    @ColumnInfo(name = "call_count")
    val callCount: Int
)