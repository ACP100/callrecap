//package com.example.callrecap.data.local
//
//import androidx.room.Dao
//import androidx.room.Insert
//import androidx.room.OnConflictStrategy
//import androidx.room.Query
//import androidx.room.ColumnInfo
//import com.example.callrecap.data.model.TopContact
//import kotlinx.coroutines.flow.Flow
//
//@Dao
//interface CallLogDao {
//
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insertCallLog(callLog: CallLogEntity)
//
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insertAll(callLogs: List<CallLogEntity>)
//
//    @Query("""
//        SELECT *
//        FROM call_logs
//        WHERE year = :year
//        ORDER BY call_date DESC
//    """)
//    fun getCallLogsByYear(year: Int): Flow<List<CallLogEntity>>
//
//    @Query("""
//        SELECT *
//        FROM call_logs
//        WHERE year = :year
//        AND month = :month
//        ORDER BY call_date DESC
//    """)
//    fun getCallLogsByMonth(year: Int, month: Int): Flow<List<CallLogEntity>>
//
//    @Query("""
//        SELECT COUNT(*)
//        FROM call_logs
//        WHERE year = :year
//    """)
//    suspend fun getTotalCallsCount(year: Int): Int
//
//    @Query("""
//        SELECT SUM(call_duration)
//        FROM call_logs
//        WHERE year = :year
//    """)
//    suspend fun getTotalCallDuration(year: Int): Long?
//
//    @Query("""
//        SELECT COUNT(*)
//        FROM call_logs
//        WHERE year = :year
//        AND call_type = :callType
//    """)
//    suspend fun getCallTypeCount(year: Int, callType: Int): Int
//
//    @Query("""
//        SELECT
//            hour,
//            COUNT(*) AS call_count
//        FROM call_logs
//        WHERE year = :year
//        GROUP BY hour
//        ORDER BY hour
//    """)
//    suspend fun getCallsByHour(year: Int): List<HourData>
//
//    // ✅ FIXED TOP CONTACTS QUERY (NO ROOM ERROR)
////    @Query("""
////    SELECT
////        phone_number AS phone_number,
////        contact_name AS contact_name,
////        COUNT(*) AS call_count
////    FROM call_logs
////    WHERE year = :year
////    GROUP BY phone_number
////    ORDER BY call_count DESC
////    LIMIT 10
////""")
////    suspend fun getTopContacts(year: Int): List<TopContact>
//
//    // Add these queries to CallLogDao.kt
//
//    // Top contacts overall (existing, but needs contact_name fix)
//    @Query("""
//    SELECT
//        COALESCE(contact_name, phone_number) as contact_name,
//        phone_number as phone_number,
//        COUNT(*) as call_count,
//        SUM(call_duration) as total_duration
//    FROM call_logs
//    WHERE year = :year
//    GROUP BY phone_number
//    ORDER BY call_count DESC
//    LIMIT 10
//    """)
//    suspend fun getTopContactsOverall(year: Int): List<TopContact>
//    @Query("""
//SELECT
//    COUNT(DISTINCT phone_number) AS total_unique_contacts
//FROM
//    call_logs
//WHERE year = :year
//""")
//    suspend fun totalUniqueContacts(year: Int): Int
//
//    // Top contacts you called (outgoing calls)
//    // Fix getTopCalledContacts
//    @Query("""
//    SELECT
//        COALESCE(contact_name, phone_number) as contact_name,
//        phone_number as phone_number,
//        COUNT(*) as call_count,
//        SUM(call_duration) as total_duration
//    FROM call_logs
//    WHERE year = :year
//    AND call_type = 2  -- Outgoing calls
//    GROUP BY phone_number
//    ORDER BY call_count DESC
//    LIMIT 10
//    """)
//    suspend fun getTopCalledContacts(year: Int): List<TopContact>
//
//    // Top contacts who called you (incoming calls)
//
//
//    @Query("""
//    SELECT
//        COALESCE(contact_name, phone_number) as contact_name,
//        phone_number as phone_number,
//        COUNT(*) as call_count,
//        SUM(call_duration) as total_duration
//    FROM call_logs
//    WHERE year = :year
//    AND call_type = 1  -- Incoming calls
//    GROUP BY phone_number
//    ORDER BY call_count DESC
//    LIMIT 10
//    """)
//    suspend fun getTopReceivedContacts(year: Int): List<TopContact>
//    @Query("""
//        SELECT
//            month,
//            COUNT(*) AS call_count
//        FROM call_logs
//        WHERE year = :year
//        GROUP BY month
//        ORDER BY month
//    """)
//    suspend fun getCallsByMonth(year: Int): List<MonthData>
//
//    @Query("SELECT MAX(call_duration) FROM call_logs WHERE year = :year")
//    fun getLongestCall(year: Int): Long?
//
//    @Query("""
//    SELECT hour
//    FROM call_logs
//    WHERE year = :year
//    GROUP BY hour
//    ORDER BY COUNT(*) DESC
//    LIMIT 1
//""")
//    fun getBusiestHour(year: Int): Int?
//
//    @Query("""
//    SELECT month
//    FROM call_logs
//    WHERE year = :year
//    GROUP BY month
//    ORDER BY COUNT(*) DESC
//    LIMIT 1
//""")
//    fun getBusiestMonth(year: Int): Int?
//    @Query("""
//    SELECT COUNT(DISTINCT phone_number)
//    FROM call_logs
//    WHERE year = :year AND call_type = 2
//""")
//    fun getUniqueOutgoingContacts(year: Int): Int
//
//    @Query("""
//    SELECT COUNT(DISTINCT phone_number)
//    FROM call_logs
//    WHERE year = :year AND call_type = 1
//""")
//    fun getUniqueIncomingContacts(year: Int): Int
//
//    @Query("""
//    SELECT
//        COALESCE(contact_name, phone_number) as contact_name,
//        phone_number as phone_number,
//        COUNT(*) as call_count,
//        SUM(call_duration) as total_duration
//    FROM call_logs
//    WHERE year = :year AND call_type = 1
//    GROUP BY phone_number
//    ORDER BY call_count DESC
//    LIMIT 10
//    """)
//    fun getTopIncomingCallers(year: Int): List<TopContact> // Remove this if duplicate
//
//    @Query("DELETE FROM call_logs")
//    suspend fun deleteAll()
//
//    @Query("""
//        SELECT
//            CASE
//                WHEN day_of_week = 1 THEN 'Sunday'
//                WHEN day_of_week = 2 THEN 'Monday'
//                WHEN day_of_week = 3 THEN 'Tuesday'
//                WHEN day_of_week = 4 THEN 'Wednesday'
//                WHEN day_of_week = 5 THEN 'Thursday'
//                WHEN day_of_week = 6 THEN 'Friday'
//                WHEN day_of_week = 7 THEN 'Saturday'
//                ELSE 'Unknown'
//            END as busiest_day
//        FROM (
//            SELECT
//                CAST(strftime('%w', datetime(timestamp/1000, 'unixepoch')) AS INTEGER) + 1 as day_of_week,
//                COUNT(*) as call_count
//            FROM call_logs
//            WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
//                AND call_type != 3 -- Exclude missed calls if you want
//            GROUP BY day_of_week
//            ORDER BY call_count DESC
//            LIMIT 1
//        )
//    """)
//    suspend fun getBusiestDayOfWeek(year: String): String?
//
//    // Get the call count for the busiest day
//    @Query("""
//        SELECT MAX(call_count) as max_calls
//        FROM (
//            SELECT
//                COUNT(*) as call_count
//            FROM call_logs
//            WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
//                AND call_type != 3 -- Exclude missed calls
//            GROUP BY CAST(strftime('%w', datetime(timestamp/1000, 'unixepoch')) AS INTEGER)
//        )
//    """)
//    suspend fun getBusiestDayCallCount(year: String): Int?
//
//    // Get contact name for the longest call
//    @Query("""
//        SELECT contact_name
//        FROM call_logs
//        WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
//            AND duration = (
//                SELECT MAX(duration)
//                FROM call_logs
//                WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
//                    AND call_type != 3 -- Exclude missed calls
//            )
//        ORDER BY timestamp DESC
//        LIMIT 1
//    """)
//    suspend fun getLongestCallContact(year: String): String?
//
//    // You already have getLongestCall - ensure it exists:
//    @Query("""
//
//
//
//
//data class MonthData(
//    val month: Int,
//
//    @ColumnInfo(name = "call_count")
//    val callCount: Int
//)
//
//data class HourData(
//    val hour: Int,
//
//    @ColumnInfo(name = "call_count")
//    val callCount: Int
//)

package com.example.callrecap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.callrecap.data.model.TopContact
import kotlinx.coroutines.flow.Flow
import androidx.room.ColumnInfo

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

    @Query("SELECT COUNT(*) FROM call_logs WHERE year = :year")
    suspend fun getTotalCallsCount(year: Int): Int

    @Query("SELECT SUM(call_duration) FROM call_logs WHERE year = :year")
    suspend fun getTotalCallDuration(year: Int): Long?

    @Query("SELECT COUNT(*) FROM call_logs WHERE year = :year AND call_type = :callType")
    suspend fun getCallTypeCount(year: Int, callType: Int): Int

    @Query("""
        SELECT 
            hour, 
            COUNT(*) AS call_count
        FROM call_logs 
        WHERE year = :year 
        GROUP BY hour 
        ORDER BY hour
    """)
    suspend fun getCallsByHour(year: Int): List<HourData>

    @Query("""
        SELECT 
            month, 
            COUNT(*) AS call_count
        FROM call_logs 
        WHERE year = :year 
        GROUP BY month 
        ORDER BY month
    """)
    suspend fun getCallsByMonth(year: Int): List<MonthData>

    // Top contacts overall
    @Query("""
        SELECT 
            COALESCE(contact_name, phone_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year
        GROUP BY phone_number
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopContactsOverall(year: Int): List<TopContact>

    @Query("SELECT COUNT(DISTINCT phone_number) FROM call_logs WHERE year = :year")
    suspend fun getTotalUniqueContacts(year: Int): Int

    // Top contacts you called (outgoing calls)
    @Query("""
        SELECT 
            COALESCE(contact_name, phone_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year AND call_type = 2
        GROUP BY phone_number
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopCalledContacts(year: Int): List<TopContact>

    // Top contacts who called you (incoming calls)
    @Query("""
        SELECT 
            COALESCE(contact_name, phone_number) as contact_name,
            phone_number as phone_number,
            COUNT(*) as call_count,
            SUM(call_duration) as total_duration
        FROM call_logs
        WHERE year = :year AND call_type = 1
        GROUP BY phone_number
        ORDER BY call_count DESC
        LIMIT 10
    """)
    suspend fun getTopReceivedContacts(year: Int): List<TopContact>

    @Query("SELECT MAX(call_duration) FROM call_logs WHERE year = :year")
    suspend fun getLongestCallDuration(year: Int): Long?

    @Query("""
        SELECT hour 
        FROM call_logs 
        WHERE year = :year 
        GROUP BY hour 
        ORDER BY COUNT(*) DESC 
        LIMIT 1
    """)
    suspend fun getBusiestHour(year: Int): Int?

    @Query("""
        SELECT month 
        FROM call_logs 
        WHERE year = :year 
        GROUP BY month 
        ORDER BY COUNT(*) DESC 
        LIMIT 1
    """)
    suspend fun getBusiestMonth(year: Int): Int?

    @Query("SELECT COUNT(DISTINCT phone_number) FROM call_logs WHERE year = :year AND call_type = 2")
    suspend fun getUniqueOutgoingContacts(year: Int): Int

    @Query("SELECT COUNT(DISTINCT phone_number) FROM call_logs WHERE year = :year AND call_type = 1")
    suspend fun getUniqueIncomingContacts(year: Int): Int

    @Query("DELETE FROM call_logs")
    suspend fun deleteAll()

    // Add these functions to your CallLogDao interface:

    @Query("""
    SELECT 
        COALESCE(contact_name, phone_number) as contact_name,
        phone_number as phone_number,
        COUNT(*) as call_count,
        SUM(call_duration) as total_duration
    FROM call_logs
    WHERE year = :year AND call_type = 1
    GROUP BY phone_number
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
            CAST(strftime('%w', datetime(timestamp/1000, 'unixepoch')) AS INTEGER) + 1 as day_of_week,
            COUNT(*) as call_count
        FROM call_logs 
        WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
            AND call_type != 3
        GROUP BY day_of_week
        ORDER BY call_count DESC
        LIMIT 1
    )
""")
    suspend fun getBusiestDayOfWeek(year: String): String?

    @Query("""
    SELECT MAX(call_count) as max_calls
    FROM (
        SELECT 
            COUNT(*) as call_count
        FROM call_logs 
        WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
            AND call_type != 3
        GROUP BY CAST(strftime('%w', datetime(timestamp/1000, 'unixepoch')) AS INTEGER)
    )
""")
    suspend fun getBusiestDayCallCount(year: String): Int?

    @Query("""
    SELECT COALESCE(contact_name, phone_number) as contact_name
    FROM call_logs 
    WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
        AND call_duration = (
            SELECT MAX(call_duration) 
            FROM call_logs 
            WHERE strftime('%Y', datetime(timestamp/1000, 'unixepoch')) = :year
                AND call_type != 3
        )
    ORDER BY timestamp DESC 
    LIMIT 1
""")
    suspend fun getLongestCallContact(year: String): String?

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