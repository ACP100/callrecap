package com.example.callrecap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.callrecap.data.repository.CallLogRepository
import com.example.callrecap.data.model.YearRecap
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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

    private var loadJob: Job? = null

    /**
     * Load year recap with intelligent caching
     * This will be fast after the first load
     */
    fun loadYearRecap(year: Int) {
        startLoad(_isLoading, "Failed to load call log") { repository.getYearRecap(year) }
    }

    /**
     * Force refresh - useful for pull-to-refresh
     * This will re-read from system call logs
     */
    fun refreshYearRecap(year: Int) {
        startLoad(_isRefreshing, "Failed to refresh") { repository.forceRefresh(year) }
    }

    // Only the newest request may update the screen, so a slow older year can't overwrite it
    private fun startLoad(
        progress: MutableStateFlow<Boolean>,
        errorPrefix: String,
        load: suspend () -> YearRecap
    ) {
        loadJob?.cancel()
        _isLoading.value = false
        _isRefreshing.value = false
        progress.value = true
        _errorMessage.value = null

        loadJob = viewModelScope.launch {
            try {
                _yearRecap.value = load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "$errorPrefix: ${e.message}"
            } finally {
                if (coroutineContext[Job] === loadJob) progress.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
