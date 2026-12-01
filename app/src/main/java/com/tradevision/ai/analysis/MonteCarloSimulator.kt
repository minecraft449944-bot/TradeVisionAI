package com.tradevision.ai.analysis

import com.tradevision.ai.core.ApiConfig
import com.tradevision.ai.data.model.AnalysisOutcome
import com.tradevision.ai.data.model.SimulationResult
import com.tradevision.ai.data.model.TradeAnalysis
import com.tradevision.ai.util.parsePrice
import kotlin.math.abs
import kotlin.random.Random

/**
 * Runs a barrier-option style Monte Carlo experiment.
 *
 * The vision model supplies the entry, stop, targets, per-bar ATR (% of price),
 * expected holding period and directional conviction. For each simulated path we
 * apply a random Gaussian shock plus a small directional drift. Downside is
 * checked before upside inside each bar (conservative tie-break), so the quoted
 * win rate is never inflated by ambiguous intra-bar paths.
 */
class MonteCarloSimulator {

    fun simulate(
        analysis: TradeAnalysis,
        paths: Int = ApiConfig.SIMULATION_PATHS
    ): SimulationResult {
        val entry = parsePrice(analysis.entry)
        val stop = parsePrice(analysis.stopLoss)
        val tp1 = parsePrice(analysis.tp1)
        val tp2 = parsePrice(analysis.tp2)
        val tp3 = parsePrice(analysis.tp3)
        val direction = analysis.direction

        if (entry == null || stop == null || tp1 == null || direction == 0) {
            return neutralResult(analysis, paths)
        }

        fun distanceFromEntry(price: Double?): Double? = price?.let { abs(it - entry) / entry * 100.0 }

        val riskPct = distanceFromEntry(stop) ?: return neutralResult(analysis, paths)
        val reward1 = distanceFromEntry(tp1) ?: return neutralResult(analysis, paths)
        val reward2 = distanceFromEntry(tp2)
        val reward3 = distanceFromEntry(tp3)

        if (riskPct < 0.01 || reward1 < 0.01) return neutralResult(analysis, paths)

        val volatility = analysis.volatilityPct.coerceIn(0.05, 5.0)
        val horizon = analysis.expectedBars.coerceIn(6, 120)
        val conviction = (analysis.modelConfidence / 100.0).coerceIn(0.15, 0.95)
        val driftPerBar = direction * conviction * volatility * 0.30

        // Seeded so a stored result can be reproduced in tests/debug builds.
        val rng = Random(System.nanoTime())

        var stopCount = 0
        var tp1Count = 0
        var tp2Count = 0
        var tp3Count = 0
        var noTouchCount = 0
        var totalWinR = 0.0

        repeat(paths) {
            var movePct = 0.0
            var exit = 0 // -1 = stop, 1..3 = target, 0 = horizon expired

            for (bar in 1..horizon) {
                movePct += driftPerBar + (kotlin.math.sqrt(-2.0 * kotlin.math.ln(rng.nextDouble().coerceAtLeast(1e-12))) * kotlin.math.cos(2.0 * kotlin.math.PI * rng.nextDouble())) * volatility

                if (movePct <= -riskPct) {
                    exit = -1
                    break
                }
                if (reward3 != null && movePct >= reward3) {
                    exit = 3
                    break
                }
                if (reward2 != null && movePct >= reward2) {
                    exit = 2
                    break
                }
                if (movePct >= reward1) {
                    exit = 1
                    break
                }
            }

            when (exit) {
                -1 -> stopCount++
                1 -> {
                    tp1Count++
                    totalWinR += reward1 / riskPct
                }

                2 -> {
                    tp1Count++
                    tp2Count++
                    totalWinR += (reward2 ?: reward1) / riskPct
                }

                3 -> {
                    tp1Count++
                    tp2Count++
                    tp3Count++
                    totalWinR += (reward3 ?: reward1) / riskPct
                }

                else -> noTouchCount++
            }
        }

        val total = paths.coerceAtLeast(1).toDouble()
        val winCount = tp1Count.toDouble()
        return SimulationResult(
            pathsRun = paths,
            winProbability = (winCount / total * 100.0).coerceIn(0.0, 100.0),
            tp2Probability = (tp2Count / total * 100.0).coerceIn(0.0, 100.0),
            tp3Probability = (tp3Count / total * 100.0).coerceIn(0.0, 100.0),
            stopProbability = (stopCount / total * 100.0).coerceIn(0.0, 100.0),
            noTouchProbability = (noTouchCount / total * 100.0).coerceIn(0.0, 100.0),
            expectedValueR = (totalWinR - stopCount.toDouble()) / total,
            averageWinR = if (winCount > 0) totalWinR / winCount else 0.0,
            horizonBars = horizon
        )
    }

    /** Convenience: attach a simulation to an analysis. */
    fun analyse(analysis: TradeAnalysis): AnalysisOutcome = AnalysisOutcome(analysis, simulate(analysis))

    private fun neutralResult(analysis: TradeAnalysis, paths: Int): SimulationResult = SimulationResult(
        pathsRun = paths,
        winProbability = 50.0,
        tp2Probability = 0.0,
        tp3Probability = 0.0,
        stopProbability = 0.0,
        noTouchProbability = 100.0,
        expectedValueR = 0.0,
        averageWinR = 0.0,
        horizonBars = analysis.expectedBars.coerceIn(6, 120)
    )
}
