package com.example.callrecap.data.repository

import com.example.callrecap.cache.CacheManager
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
    private val cacheManager: CacheManager,
    database: AppDatabase
) {
    private val dao = database.callLogDao()

    /**
     * Get YearRecap, syncing first if the phone has calls we haven't stored.
     * forceRefresh re-reads everything so renamed contacts are picked up too.
     */
    suspend fun getYearRecap(year: Int, forceRefresh: Boolean = false): YearRecap = withContext(Dispatchers.IO) {
        val syncedUpTo = if (forceRefresh) 0L else cacheManager.getNewestSyncedCall()
        if (forceRefresh || callLogReader.newestCallTime() > syncedUpTo) {
            syncCalls(syncedUpTo)
        }

        cacheManager.getCachedRecap(year)
            ?: computeYearRecap(year).also { cacheManager.cacheRecap(year, it) }
    }

    /** Copies every call the phone still has, for the daily background sync */
    suspend fun syncAllCalls() = withContext(Dispatchers.IO) { syncCalls(0L) }

    private suspend fun syncCalls(sinceMillis: Long) {
        val calls = callLogReader.readCalls(sinceMillis)

        // Add or update, never delete: the phone drops old calls, so this copy may be the only one left
        dao.insertAll(calls)

        calls.maxOfOrNull { it.timestamp }?.let(cacheManager::updateNewestSyncedCall)
        cacheManager.clearAllRecapCaches()
    }

    /**
     * Compute YearRecap from database (no system call log access)
     */
    private suspend fun computeYearRecap(year: Int): YearRecap = withContext(Dispatchers.IO) {
        val totalDuration = dao.getTotalCallDuration(year) ?: 0L
        val longestCallDuration = dao.getLongestCallDuration(year) ?: 0L
        val busiestHour = dao.getBusiestHour(year)
        val busiestMonth = dao.getBusiestMonth(year)
        val busiestDay = dao.getBusiestDayOfWeek(year) ?: "Unknown"
        val busiestDayCallCount = dao.getBusiestDayCallCount(year) ?: 0
        val longestCallContact = dao.getLongestCallContact(year) ?: "Unknown"

        YearRecap(
            year = year,
            totalCalls = dao.getTotalCallsCount(year),
            conversations = dao.getConversationCount(year),
            totalDuration = totalDuration,
            incomingCalls = dao.getCallTypeCount(year, listOf(1, 7)),
            outgoingCalls = dao.getCallTypeCount(year, listOf(2)),
            missedCalls = dao.getCallTypeCount(year, listOf(3, 4, 5)),
            totalUniqueContacts = dao.getTotalUniqueContacts(year),
            topContactsOverall = dao.getTopContactsOverall(year),
            topCalledContacts = dao.getTopCalledContacts(year),
            topReceivedContacts = dao.getTopReceivedContacts(year),
            topCallers = dao.getTopIncomingCallers(year),
            longestCallDuration = longestCallDuration,
            busiestHour = busiestHour,
            busiestMonth = busiestMonth,
            totalHoursTalked = totalDuration / 3600,
            differentPeopleCalled = dao.getUniqueOutgoingContacts(year),
            differentPeopleCalledYou = dao.getUniqueIncomingContacts(year),
            busiestDay = busiestDay,
            busiestDayCallCount = busiestDayCallCount,
            longestCallContact = longestCallContact,
            callsByMonth = dao.getCallsByMonth(year),
            callsByHour = dao.getCallsByHour(year),
            earliestYear = minOf(dao.getEarliestYear() ?: year, year)
        )
    }

    /**
     * Force refresh - useful for pull-to-refresh
     */
    suspend fun forceRefresh(year: Int) = getYearRecap(year, forceRefresh = true)

    /**
     * Clear all cached data (for settings/debugging)
     */
    suspend fun clearAllCache() = withContext(Dispatchers.IO) {
        cacheManager.clearAllRecapCaches()
        dao.deleteAll()
    }
}
