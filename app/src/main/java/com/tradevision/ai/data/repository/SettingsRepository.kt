package com.tradevision.ai.data.repository

import com.tradevision.ai.data.preferences.AppSettings
import com.tradevision.ai.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val store: SettingsDataStore) {
    val settings: Flow<AppSettings> = store.settingsFlow

    suspend fun saveApiKey(key: String) = store.setApiKey(key)
    suspend fun saveModel(model: String) = store.setModel(model)
    suspend fun saveTemperature(value: Float) = store.setTemperature(value)
    suspend fun saveAdvancedPrompt(enabled: Boolean) = store.setAdvancedPrompt(enabled)
}
