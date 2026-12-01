package com.tradevision.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.data.local.TradeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ResultUiState {
    data object Loading : ResultUiState
    data class Loaded(val record: TradeEntity) : ResultUiState
    data object Missing : ResultUiState
}

/** Loads one stored setup and supports outcome tracking / deletion. */
class ResultViewModel(
    private val recordId: String,
    app: Application
) : AndroidViewModel(app) {

    private val repository = (app as TradeVisionApplication).container.tradeRepository

    private val _state = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val state = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _state.value = repository.get(recordId)?.let { ResultUiState.Loaded(it) }
                ?: ResultUiState.Missing
        }
    }

    fun markOutcome(outcome: String?) {
        viewModelScope.launch {
            repository.setOutcome(recordId, outcome)
            reload()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(recordId)
            onDeleted()
        }
    }

    companion object {
        fun factory(recordId: String, app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ResultViewModel(recordId, app) as T
            }
    }
}
