package com.tradevision.ai.data.remote

import com.tradevision.ai.data.model.TradeAnalysis
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.util.parsePrice

/** Maps an untrusted model DTO into a validated domain object. */
fun GeminiAnalysisDto.toDomain(modelName: String): TradeAnalysis {
    var signal = TradeSignal.from(signal)
    val problems = mutableListOf<String>()

    val entryPrice = parsePrice(entryZone)
    val stopPrice = parsePrice(stopLoss)
    val tp1Price = parsePrice(tp1)

    if (entryPrice == null || stopPrice == null || tp1Price == null) {
        signal = TradeSignal.NO_TRADE
        problems += "Key price levels were not clearly readable from the chart's Y axis."
    } else {
        when (signal) {
            TradeSignal.STRONG_BUY -> if (stopPrice >= entryPrice || tp1Price <= entryPrice) {
                signal = TradeSignal.NO_TRADE
                problems += "Long setup geometry was invalid (stop and target must straddle entry)."
            }

            TradeSignal.STRONG_SELL -> if (stopPrice <= entryPrice || tp1Price >= entryPrice) {
                signal = TradeSignal.NO_TRADE
                problems += "Short setup geometry was invalid (stop and target must straddle entry)."
            }

            TradeSignal.NO_TRADE -> Unit
        }
    }

    val bullets = reasoning.orEmpty()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .take(4)
        .toMutableList()
    if (bullets.isEmpty()) {
        bullets += summary?.takeIf { it.isNotBlank() }?.trim()
            ?: "Insufficient readable evidence in the screenshot."
    }
    bullets += problems

    return TradeAnalysis(
        symbol = symbol?.trim()?.takeIf { it.isNotBlank() } ?: "UNKNOWN",
        timeframe = timeframe?.trim()?.takeIf { it.isNotBlank() } ?: "—",
        signal = signal,
        modelConfidence = (confidence ?: 0.0).coerceIn(0.0, 100.0),
        marketStructure = marketStructure?.trim()?.takeIf { it.isNotBlank() }
            ?: "Structure not clearly readable",
        patterns = cleanList(patterns),
        supports = cleanList(supportZones),
        resistances = cleanList(resistanceZones),
        liquidityNotes = liquidityNotes?.trim()?.takeIf { it.isNotBlank() }
            ?: "No liquidity event detected",
        indicators = cleanList(indicators),
        entry = entryZone?.trim()?.takeIf { it.isNotBlank() },
        stopLoss = stopLoss?.trim()?.takeIf { it.isNotBlank() },
        tp1 = tp1?.trim()?.takeIf { it.isNotBlank() },
        tp2 = tp2?.trim()?.takeIf { it.isNotBlank() },
        tp3 = tp3?.trim()?.takeIf { it.isNotBlank() },
        reasoning = bullets.take(5),
        volatilityPct = (estimatedVolatilityPct ?: 0.6).takeIf { it.isFinite() }?.coerceIn(0.05, 10.0)
            ?: 0.6,
        expectedBars = (expectedBars ?: 24).coerceIn(6, 120),
        summary = summary?.trim()?.takeIf { it.isNotBlank() }
            ?: "No clear high-probability setup was identified.",
        riskNote = riskNote?.trim()?.takeIf { it.isNotBlank() }
            ?: "Wait for confirmation before taking any position.",
        modelName = modelName
    )
}

private fun cleanList(items: List<String>?): List<String> = items.orEmpty()
    .map { it.trim() }
    .filter { it.isNotBlank() }
    .take(6)
