package com.example.callrecap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.callrecap.data.repository.CallLogRepository
import com.example.callrecap.data.model.YearRecap
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CallLogViewModel @Inject constructor(
    private val repository: CallLogRepository
) : ViewModel() {

    private val _yearRecap = MutableStateFlow<YearRecap?>(null)
    val yearRecap: StateFlow<YearRecap?> = _yearRecap.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Load year recap with intelligent caching
     * This will be fast after the first load
     */
    fun loadYearRecap(year: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Use the cached version if available
                val recap = repository.getYearRecap(year, forceRefresh = false)
                _yearRecap.value = recap
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load call log: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Force refresh - useful for pull-to-refresh
     * This will re-read from system call logs
     */
    fun refreshYearRecap(year: Int) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null

            try {
                repository.forceRefresh(year)
                val recap = repository.getYearRecap(year, forceRefresh = false)
                _yearRecap.value = recap
            } catch (e: Exception) {
                _errorMessage.value = "Failed to refresh: ${e.message}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    /**
     * Preload data for adjacent years (optional optimization)
     */
    fun preloadAdjacentYears(currentYear: Int) {
        viewModelScope.launch {
            try {
                // Preload previous and next year in background
                launch { repository.preloadYear(currentYear - 1) }
                launch { repository.preloadYear(currentYear + 1) }
            } catch (e: Exception) {
                // Silent failure for background preloading
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
