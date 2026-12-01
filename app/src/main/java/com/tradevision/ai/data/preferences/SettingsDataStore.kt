package com.tradevision.ai.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tradevision.ai.core.ApiConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "tradevision_settings"
)

data class AppSettings(
    val apiKey: String = "",
    val model: String = ApiConfig.DEFAULT_MODEL,
    val temperature: Float = 0.2f,
    val advancedPrompt: Boolean = true
) {
    val hasApiKey: Boolean get() = apiKey.isNotBlank()
}

/** Locally persisted user configuration (API key, model, prompt tuning). */
class SettingsDataStore private constructor(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("gemini_api_key")
        val MODEL = stringPreferencesKey("gemini_model")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val ADVANCED_PROMPT = stringPreferencesKey("advanced_prompt")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsStore.data.map { prefs ->
        AppSettings(
            apiKey = prefs[Keys.API_KEY].orEmpty(),
            model = prefs[Keys.MODEL]?.takeIf { it.isNotBlank() } ?: ApiConfig.DEFAULT_MODEL,
            temperature = (prefs[Keys.TEMPERATURE] ?: 0.2f).coerceIn(0f, 1f),
            advancedPrompt = prefs[Keys.ADVANCED_PROMPT] != "off"
        )
    }

    suspend fun setApiKey(value: String) {
        context.settingsStore.edit { it[Keys.API_KEY] = value.trim() }
    }

    suspend fun setModel(value: String) {
        context.settingsStore.edit { it[Keys.MODEL] = value.trim().ifBlank { ApiConfig.DEFAULT_MODEL } }
    }

    suspend fun setTemperature(value: Float) {
        context.settingsStore.edit { it[Keys.TEMPERATURE] = value.coerceIn(0f, 1f) }
    }

    suspend fun setAdvancedPrompt(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.ADVANCED_PROMPT] = if (enabled) "on" else "off" }
    }

    companion object {
        fun create(context: Context): SettingsDataStore = SettingsDataStore(context.applicationContext)
    }
}
