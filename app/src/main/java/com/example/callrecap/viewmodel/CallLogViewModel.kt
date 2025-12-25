package com.example.callrecap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.callrecap.data.repository.CallLogRepository
import com.example.callrecap.data.model.YearRecap  // Changed from .repository to .model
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

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadYearRecap(year: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Refresh data from call log
                repository.refreshCallLogs(year)

                // Get recap
                val recap = repository.getYearRecap(year)
                _yearRecap.value = recap
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load call log: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}