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
     * Time of the newest call already copied into the database
     */
    fun getNewestSyncedCall(): Long = prefs.getLong("newest_synced_call", 0L)

    fun updateNewestSyncedCall(timestamp: Long) {
        prefs.edit()
            .putLong("newest_synced_call", maxOf(timestamp, getNewestSyncedCall()))
            .apply()
    }

    /**
     * Clear all in-memory caches
     */
    suspend fun clearAllRecapCaches() = cacheMutex.withLock {
        recapCache.clear()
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
