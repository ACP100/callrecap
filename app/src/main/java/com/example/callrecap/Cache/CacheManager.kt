package com.example.callrecap.cache

import android.content.Context
import com.example.callrecap.data.model.YearRecap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CacheManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("call_log_cache", Context.MODE_PRIVATE)
    
    // In-memory cache for YearRecap data
    private val recapCache = mutableMapOf<Int, CachedRecap>()
    private val cacheMutex = Mutex()
    
    // Cache validity duration (24 hours by default)
    private val defaultCacheValidityMs = 24 * 60 * 60 * 1000L
    
    data class CachedRecap(
        val recap: YearRecap,
        val timestamp: Long
    )
    
    /**
     * Get cached YearRecap if available and valid
     */
    suspend fun getCachedRecap(year: Int): YearRecap? = cacheMutex.withLock {
        val cached = recapCache[year]
        if (cached != null && !isExpired(cached.timestamp)) {
            return cached.recap
        }
        return null
    }
    
    /**
     * Store YearRecap in memory cache
     */
    suspend fun cacheRecap(year: Int, recap: YearRecap) = cacheMutex.withLock {
        recapCache[year] = CachedRecap(
            recap = recap,
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Check if we need to refresh call logs from system
     */
    fun shouldRefreshCallLogs(year: Int, refreshIntervalMs: Long = defaultCacheValidityMs): Boolean {
        val lastSync = getLastSyncYear(year)
        return lastSync == 0L || System.currentTimeMillis() - lastSync > refreshIntervalMs
    }
    
    /**
     * Get the last sync timestamp for a specific year
     */
    fun getLastSyncYear(year: Int): Long {
        return prefs.getLong("last_sync_$year", 0L)
    }
    
    /**
     * Update the last sync timestamp for a specific year
     */
    fun updateLastSyncYear(year: Int) {
        prefs.edit()
            .putLong("last_sync_$year", System.currentTimeMillis())
            .apply()
    }
    
    /**
     * Get the call logs count stored in database for a year
     */
    fun getStoredCallCount(year: Int): Int {
        return prefs.getInt("call_count_$year", 0)
    }
    
    /**
     * Update the stored call count for a year
     */
    fun updateStoredCallCount(year: Int, count: Int) {
        prefs.edit()
            .putInt("call_count_$year", count)
            .apply()
    }
    
    /**
     * Clear in-memory cache for a specific year
     */
    suspend fun invalidateRecapCache(year: Int) = cacheMutex.withLock {
        recapCache.remove(year)
    }
    
    /**
     * Clear all in-memory caches
     */
    suspend fun clearAllRecapCaches() = cacheMutex.withLock {
        recapCache.clear()
    }
    
    /**
     * Force refresh flag - useful for pull-to-refresh
     */
    fun markForceRefresh(year: Int) {
        prefs.edit()
            .putLong("last_sync_$year", 0L)
            .apply()
    }
    
    /**
     * Check if cached data is expired
     */
    private fun isExpired(timestamp: Long, validityMs: Long = defaultCacheValidityMs): Boolean {
        return System.currentTimeMillis() - timestamp > validityMs
    }
    
    /**
     * Get cache statistics for debugging
     */
    suspend fun getCacheStats(): CacheStats = cacheMutex.withLock {
        CacheStats(
            cachedYears = recapCache.keys.toList(),
            totalCachedRecaps = recapCache.size
        )
    }
    
    data class CacheStats(
        val cachedYears: List<Int>,
        val totalCachedRecaps: Int
    )
}
