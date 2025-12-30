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
     * Get YearRecap with intelligent caching
     * 1. Check in-memory cache first
     * 2. If not in memory, check if DB is fresh enough
     * 3. If DB is stale, refresh from system call logs
     */
    suspend fun getYearRecap(year: Int, forceRefresh: Boolean = false): YearRecap = withContext(Dispatchers.IO) {
        // Step 1: Check in-memory cache (fastest)
        if (!forceRefresh) {
            cacheManager.getCachedRecap(year)?.let { cachedRecap ->
                return@withContext cachedRecap
            }
        }
        
        // Step 2: Check if we need to refresh from system call logs
        if (forceRefresh || cacheManager.shouldRefreshCallLogs(year)) {
            refreshCallLogsFromSystem(year)
        }
        
        // Step 3: Compute recap from database
        val recap = computeYearRecap(year)
        
        // Step 4: Cache the result in memory
        cacheManager.cacheRecap(year, recap)
        
        return@withContext recap
    }

    /**
     * Refresh call logs from system (only for specific year)
     * This is optimized to only delete/insert data for the specific year
     */
    private suspend fun refreshCallLogsFromSystem(year: Int) = withContext(Dispatchers.IO) {
        // Read fresh call logs from system
        val callLogs = callLogReader.readCallLogsForYear(year)
        
        // Delete only the specific year's data instead of all data
        dao.deleteCallLogsByYear(year)
        
        // Insert new data
        dao.insertAll(callLogs)
        
        // Update cache metadata
        cacheManager.updateLastSyncYear(year)
        cacheManager.updateStoredCallCount(year, callLogs.size)
    }

    /**
     * Compute YearRecap from database (no system call log access)
     */
    private suspend fun computeYearRecap(year: Int): YearRecap = withContext(Dispatchers.IO) {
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
            topCallers = dao.getTopIncomingCallers(year),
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

    /**
     * Force refresh - useful for pull-to-refresh
     */
    suspend fun forceRefresh(year: Int) = withContext(Dispatchers.IO) {
        cacheManager.invalidateRecapCache(year)
        cacheManager.markForceRefresh(year)
        getYearRecap(year, forceRefresh = true)
    }

    /**
     * Clear all cached data (for settings/debugging)
     */
    suspend fun clearAllCache() = withContext(Dispatchers.IO) {
        cacheManager.clearAllRecapCaches()
        dao.deleteAll()
    }
    
    /**
     * Pre-load data for a year in background
     */
    suspend fun preloadYear(year: Int) = withContext(Dispatchers.IO) {
        getYearRecap(year)
    }
}
