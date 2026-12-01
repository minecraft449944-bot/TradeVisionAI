package com.tradevision.ai.data.model

/** The three outcomes the analyst model is allowed to emit. */
enum class TradeSignal(val displayName: String, val apiValue: String) {
    STRONG_BUY("STRONG BUY (UP)", "STRONG_BUY"),
    STRONG_SELL("STRONG SELL (DOWN)", "STRONG_SELL"),
    NO_TRADE("NO TRADE / WAIT", "NO_TRADE");

    companion object {
        fun from(value: String?): TradeSignal = when (value?.trim()?.uppercase()?.replace('-', '_')) {
            "STRONG_BUY", "BUY", "LONG" -> STRONG_BUY
            "STRONG_SELL", "SELL", "SHORT" -> STRONG_SELL
            else -> NO_TRADE
        }
    }
}

/** Clean, validated domain model consumed by the UI and database. */
data class TradeAnalysis(
    val symbol: String,
    val timeframe: String,
    val signal: TradeSignal,
    val modelConfidence: Double,          // 0..100, model's own conviction
    val marketStructure: String,
    val patterns: List<String>,
    val supports: List<String>,
    val resistances: List<String>,
    val liquidityNotes: String,
    val indicators: List<String>,
    val entry: String?,
    val stopLoss: String?,
    val tp1: String?,
    val tp2: String?,
    val tp3: String?,
    val reasoning: List<String>,
    val volatilityPct: Double,            // ATR per bar, as % of price
    val expectedBars: Int,
    val summary: String,
    val riskNote: String,
    val modelName: String
) {
    val direction: Int
        get() = when (signal) {
            TradeSignal.STRONG_BUY -> 1
            TradeSignal.STRONG_SELL -> -1
            TradeSignal.NO_TRADE -> 0
        }

    val hasActionableLevels: Boolean
        get() = signal != TradeSignal.NO_TRADE &&
            listOf(entry, stopLoss, tp1).all { !it.isNullOrBlank() }
}
