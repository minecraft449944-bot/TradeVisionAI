package com.tradevision.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.data.local.TradeEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryFilter { ALL, WIN, LOSS, OPEN }

/** Trade history stream plus outcome tracking and accuracy stats. */
class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = (app as TradeVisionApplication).container.tradeRepository

    val records: StateFlow<List<TradeEntity>> = repository.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _filter = MutableStateFlow(HistoryFilter.ALL)
    val filter: StateFlow<HistoryFilter> = _filter

    fun setFilter(filter: HistoryFilter) {
        _filter.value = filter
    }

    fun markOutcome(id: String, outcome: String?) {
        viewModelScope.launch { repository.setOutcome(id, outcome) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    companion object {
        fun accuracy(records: List<TradeEntity>): Pair<Int, Int> {
            val graded = records.filter { it.outcome != null }
            val wins = graded.count { it.outcome == "WIN" }
            return wins to graded.size
        }
    }
}
