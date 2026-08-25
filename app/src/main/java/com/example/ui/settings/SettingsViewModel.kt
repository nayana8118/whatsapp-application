package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.repository.SettingsRepository
import com.example.service.WhatsAppCloudApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isTestingApi: Boolean = false,
    val testApiResult: String? = null,
    val testApiSuccess: Boolean? = null,
    val isSaved: Boolean = false
)

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _isTestingApi = MutableStateFlow(false)
    private val _testApiResult = MutableStateFlow<String?>(null)
    private val _testApiSuccess = MutableStateFlow<Boolean?>(null)
    private val _isSaved = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settings,
        _isTestingApi,
        _testApiResult,
        _testApiSuccess,
        _isSaved
    ) { settings, testing, result, success, saved ->
        SettingsUiState(
            settings = settings ?: AppSettings(),
            isTestingApi = testing,
            testApiResult = result,
            testApiSuccess = success,
            isSaved = saved
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun updateSettings(newSettings: AppSettings) {
        viewModelScope.launch {
            repository.saveSettings(newSettings)
            _isSaved.value = true
        }
    }

    fun testCloudApiConnection(phoneNumberId: String, accessToken: String) {
        if (phoneNumberId.isBlank() || accessToken.isBlank()) {
            _testApiResult.value = "Please provide both Phone Number ID and Access Token."
            _testApiSuccess.value = false
            return
        }

        viewModelScope.launch {
            _isTestingApi.value = true
            _testApiResult.value = null
            _testApiSuccess.value = null

            val result = WhatsAppCloudApiClient.testConnection(phoneNumberId, accessToken)
            _isTestingApi.value = false
            if (result.isSuccess) {
                _testApiSuccess.value = true
                _testApiResult.value = "Connection successful! Verified Phone Number ID: $phoneNumberId"
            } else {
                _testApiSuccess.value = false
                _testApiResult.value = "Connection failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun clearApiTestResult() {
        _testApiResult.value = null
        _testApiSuccess.value = null
    }

    fun clearSavedNotification() {
        _isSaved.value = false
    }

    class Factory(private val repository: SettingsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }
}
