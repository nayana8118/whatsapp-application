package com.example.data.repository

import com.example.data.local.SettingsDao
import com.example.data.model.AppSettings
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val settingsDao: SettingsDao
) {
    val settings: Flow<AppSettings?> = settingsDao.getSettings()

    suspend fun getSettingsDirect(): AppSettings {
        return settingsDao.getSettingsDirect() ?: AppSettings()
    }

    suspend fun saveSettings(settings: AppSettings) {
        settingsDao.insertSettings(settings)
    }
}
