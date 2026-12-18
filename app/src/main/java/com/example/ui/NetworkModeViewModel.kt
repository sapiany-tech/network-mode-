package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.DeviceInfoProvider
import com.example.data.DeviceSystemInfo
import com.example.data.LiveNetworkStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
    val selectedTab: Int = 0,
    val networkStatus: LiveNetworkStatus? = null,
    val deviceInfo: DeviceSystemInfo? = null,
    val isRefreshing: Boolean = false,
    val completedSteps: Set<Int> = emptySet(),
    val appLanguage: AppLanguage = AppLanguage.SYSTEM
)

class NetworkModeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        MainUiState(appLanguage = loadSavedLanguage())
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index.coerceIn(0, 3))
        if (index == 0) refreshNetworkOnly()
        if (index == 2) refreshDeviceInfoOnly()
    }

    fun toggleStep(stepNumber: Int) {
        val current = _uiState.value.completedSteps
        val updated = if (stepNumber in current) current - stepNumber else current + stepNumber
        _uiState.value = _uiState.value.copy(completedSteps = updated)
    }

    fun resetSteps() {
        _uiState.value = _uiState.value.copy(completedSteps = emptySet())
    }

    fun setAppLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _uiState.value = _uiState.value.copy(appLanguage = language)
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            val context = getApplication<Application>()
            val info = withContext(Dispatchers.IO) {
                DeviceInfoProvider.readDeviceSystemInfo(context)
            }
            _uiState.value = _uiState.value.copy(
                networkStatus = info.networkStatus,
                deviceInfo = info,
                isRefreshing = false
            )
        }
    }

    fun refreshNetworkOnly() {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val status = withContext(Dispatchers.IO) {
                DeviceInfoProvider.readLiveNetworkStatus(context)
            }
            _uiState.value = _uiState.value.copy(networkStatus = status)
        }
    }

    fun refreshDeviceInfoOnly() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            val context = getApplication<Application>()
            val info = withContext(Dispatchers.IO) {
                DeviceInfoProvider.readDeviceSystemInfo(context)
            }
            _uiState.value = _uiState.value.copy(
                networkStatus = info.networkStatus,
                deviceInfo = info,
                isRefreshing = false
            )
        }
    }

    private fun loadSavedLanguage(): AppLanguage {
        val saved = prefs.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.code)
        return AppLanguage.entries.firstOrNull { it.code == saved } ?: AppLanguage.SYSTEM
    }

    companion object {
        private const val PREFS_NAME = "network_mode_prefs"
        private const val KEY_LANGUAGE = "app_language"
    }
}
