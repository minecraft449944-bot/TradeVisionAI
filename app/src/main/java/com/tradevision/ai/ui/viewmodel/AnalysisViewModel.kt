package com.tradevision.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.core.AnalysisStage
import com.tradevision.ai.core.AppError
import com.tradevision.ai.core.AppResult
import com.tradevision.ai.data.repository.AnalysisRepository
import com.tradevision.ai.data.repository.TradeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AnalysisUiState {
    data class Running(val stage: AnalysisStage) : AnalysisUiState
    data class Complete(val recordId: String) : AnalysisUiState
    data class Failed(val error: AppError) : AnalysisUiState
}

/** Drives the animated multi-stage analysis and persists the finished setup. */
class AnalysisViewModel(
    private val imageId: String,
    app: Application
) : AndroidViewModel(app) {

    private val container = (app as TradeVisionApplication).container
    private val analysisRepository: AnalysisRepository = container.analysisRepository
    private val tradeRepository: TradeRepository = container.tradeRepository

    private val _uiState = MutableStateFlow<AnalysisUiState>(
        AnalysisUiState.Running(AnalysisStage.EXTRACTING)
    )
    val uiState = _uiState.asStateFlow()

    private var job: Job? = null

    init {
        start()
    }

    fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            _uiState.value = AnalysisUiState.Running(AnalysisStage.EXTRACTING)
            when (val result = analysisRepository.analyze(imageId) { stage ->
                _uiState.value = AnalysisUiState.Running(stage)
            }) {
                is AppResult.Success -> {
                    val recordId = tradeRepository.save(result.data, imageId)
                    _uiState.value = AnalysisUiState.Complete(recordId)
                }

                is AppResult.Failure -> _uiState.value = AnalysisUiState.Failed(result.error)
                AppResult.Loading -> Unit
            }
        }
    }

    fun cancel() = job?.cancel()

    companion object {
        fun factory(imageId: String, app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AnalysisViewModel(imageId, app) as T
            }
    }
}
