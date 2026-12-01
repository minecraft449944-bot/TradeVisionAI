package com.tradevision.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.core.AppError
import com.tradevision.ai.core.AppResult
import com.tradevision.ai.data.preferences.AppSettings
import com.tradevision.ai.data.preferences.SettingsDataStore
import com.tradevision.ai.data.repository.AnalysisRepository
import com.tradevision.ai.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TestState {
    data object Idle : TestState
    data object Running : TestState
    data class Success(val message: String) : TestState
    data class Failed(val error: AppError) : TestState
}

/** API key, model selection and connection test state. */
class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as TradeVisionApplication).container
    private val settingsRepository: SettingsRepository = container.settingsRepository
    private val settingsStore: SettingsDataStore = container.settingsStore
    private val analysisRepository: AnalysisRepository = container.analysisRepository

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    private val _apiKeyDraft = MutableStateFlow("")
    val apiKeyDraft = _apiKeyDraft.asStateFlow()

    private val _modelDraft = MutableStateFlow("")
    val modelDraft = _modelDraft.asStateFlow()

    private val _testState = MutableStateFlow<TestState>(TestState.Idle)
    val testState = _testState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = settingsStore.settingsFlow.first()
            _apiKeyDraft.value = saved.apiKey
            _modelDraft.value = saved.model
        }
    }

    fun onApiKeyChange(value: String) {
        _apiKeyDraft.value = value
    }

    fun onModelChange(value: String) {
        _modelDraft.value = value
    }

    fun saveAll() {
        viewModelScope.launch {
            settingsRepository.saveApiKey(_apiKeyDraft.value)
            settingsRepository.saveModel(_modelDraft.value)
            _message.value = "Settings saved"
        }
    }

    fun setTemperature(value: Float) {
        viewModelScope.launch { settingsRepository.saveTemperature(value) }
    }

    fun setAdvancedPrompt(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveAdvancedPrompt(enabled) }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            settingsRepository.saveApiKey("")
            _apiKeyDraft.value = ""
            _message.value = "API key removed from this device"
        }
    }

    fun clearHistory(onDone: () -> Unit) {
        viewModelScope.launch {
            container.tradeRepository.clearAll()
            onDone()
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            // Persist the current draft first so the test uses exactly what the user pasted.
            settingsRepository.saveApiKey(_apiKeyDraft.value)
            settingsRepository.saveModel(_modelDraft.value)
            _testState.value = TestState.Running
            _testState.value = when (val result = analysisRepository.testConnection()) {
                is AppResult.Success -> TestState.Success(result.data)
                is AppResult.Failure -> TestState.Failed(result.error)
                AppResult.Loading -> TestState.Idle
            }
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
