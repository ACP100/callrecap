//package com.example.callrecap.data.repository
//
//import com.example.callrecap.data.local.AppDatabase
//import com.example.callrecap.data.model.YearRecap
//import com.example.callrecap.util.CallLogReader
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//import javax.inject.Inject
//import javax.inject.Singleton
//
//@Singleton
//class CallLogRepository @Inject constructor(
//    private val callLogReader: CallLogReader,
//    database: AppDatabase
//) {
//    private val dao = database.callLogDao()
//
//    suspend fun refreshCallLogs(year: Int) = withContext(Dispatchers.IO) {
//        val callLogs = callLogReader.readCallLogsForYear(year)
//        dao.deleteAll()
//        dao.insertAll(callLogs)
//    }
//
//    suspend fun getYearRecap(year: Int): YearRecap = withContext(Dispatchers.IO) {
//        val totalDuration = dao.getTotalCallDuration(year) ?: 0L
//        val longestCallDuration = dao.getLongestCallDuration(year) ?: 0L
//        val busiestHour = dao.getBusiestHour(year)
//        val busiestMonth = dao.getBusiestMonth(year)
//
//        YearRecap(
//            year = year,
//            totalCalls = dao.getTotalCallsCount(year),
//            totalDuration = totalDuration,
//            incomingCalls = dao.getCallTypeCount(year, 1),
//            outgoingCalls = dao.getCallTypeCount(year, 2),
//            missedCalls = dao.getCallTypeCount(year, 3),
//            totalUniqueContacts = dao.getTotalUniqueContacts(year),
//            topContactsOverall = dao.getTopContactsOverall(year),
//            topCalledContacts = dao.getTopCalledContacts(year),
//            topReceivedContacts = dao.getTopReceivedContacts(year),
//            longestCallDuration = longestCallDuration,
//            busiestHour = busiestHour,
//            busiestMonth = busiestMonth,
//            totalHoursTalked = totalDuration / 3600,
//            differentPeopleCalled = dao.getUniqueOutgoingContacts(year),
//            differentPeopleCalledYou = dao.getUniqueIncomingContacts(year)
//            // Note: Some DAO functions from your original code don't exist in the cleaned version
//            // You'll need to add them back or remove them from YearRecap model
//        )
//    }
//}
//
package com.example.callrecap.data.repository

import com.example.callrecap.data.local.AppDatabase
import com.example.callrecap.data.model.YearRecap
import com.example.callrecap.util.CallLogReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallLogRepository @Inject constructor(
    private val callLogReader: CallLogReader,
    database: AppDatabase
) {
    private val dao = database.callLogDao()

    suspend fun refreshCallLogs(year: Int) = withContext(Dispatchers.IO) {
        val callLogs = callLogReader.readCallLogsForYear(year)
        dao.deleteAll()
        dao.insertAll(callLogs)
    }

    suspend fun getYearRecap(year: Int): YearRecap = withContext(Dispatchers.IO) {
        val totalDuration = dao.getTotalCallDuration(year) ?: 0L
        val longestCallDuration = dao.getLongestCallDuration(year) ?: 0L
        val busiestHour = dao.getBusiestHour(year)
        val busiestMonth = dao.getBusiestMonth(year)
        val busiestDay = dao.getBusiestDayOfWeek(year.toString()) ?: "Unknown"
        val busiestDayCallCount = dao.getBusiestDayCallCount(year.toString()) ?: 0
        val longestCallContact = dao.getLongestCallContact(year.toString()) ?: "Unknown"

        YearRecap(
            year = year,
            totalCalls = dao.getTotalCallsCount(year),
            totalDuration = totalDuration,
            incomingCalls = dao.getCallTypeCount(year, 1),
            outgoingCalls = dao.getCallTypeCount(year, 2),
            missedCalls = dao.getCallTypeCount(year, 3),
            totalUniqueContacts = dao.getTotalUniqueContacts(year),
            topContactsOverall = dao.getTopContactsOverall(year),
            topCalledContacts = dao.getTopCalledContacts(year),
            topReceivedContacts = dao.getTopReceivedContacts(year),
            topCallers = dao.getTopIncomingCallers(year),  // Added this line
            longestCallDuration = longestCallDuration,
            busiestHour = busiestHour,
            busiestMonth = busiestMonth,
            totalHoursTalked = totalDuration / 3600,
            differentPeopleCalled = dao.getUniqueOutgoingContacts(year),
            differentPeopleCalledYou = dao.getUniqueIncomingContacts(year),
            busiestDay = busiestDay,
            busiestDayCallCount = busiestDayCallCount,
            longestCallContact = longestCallContact
        )
    }
}