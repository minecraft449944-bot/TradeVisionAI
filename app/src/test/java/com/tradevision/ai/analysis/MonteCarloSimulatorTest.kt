package com.tradevision.ai.analysis

import com.tradevision.ai.data.model.TradeSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MonteCarloSimulatorTest {

    private fun analysis(signal: TradeSignal = TradeSignal.STRONG_BUY) = com.tradevision.ai.data.model.TradeAnalysis(
        symbol = "BTCUSDT",
        timeframe = "1H",
        signal = signal,
        modelConfidence = 80.0,
        marketStructure = "HH / HL",
        patterns = listOf("Bullish engulfing"),
        supports = listOf("64000"),
        resistances = listOf("67000"),
        liquidityNotes = "Sweep below previous low",
        indicators = emptyList(),
        entry = "65000",
        stopLoss = "64200",
        tp1 = "66600",
        tp2 = "67400",
        tp3 = "69000",
        reasoning = listOf("Test"),
        volatilityPct = 0.6,
        expectedBars = 24,
        summary = "Test setup",
        riskNote = "Test risk",
        modelName = "test"
    )

    @Test
    fun `simulation runs exactly ten thousand paths with bounded outputs`() {
        val result = MonteCarloSimulator().simulate(analysis(), paths = 10_000)
        assertEquals(10_000, result.pathsRun)
        assertTrue(result.winProbability in 0.0..100.0)
        assertTrue(result.stopProbability in 0.0..100.0)
        assertTrue(result.noTouchProbability in 0.0..100.0)
        assertTrue(result.expectedValueR.isFinite())
    }

    @Test
    fun `no trade setup yields a neutral result`() {
        val result = MonteCarloSimulator().simulate(analysis(TradeSignal.NO_TRADE))
        assertEquals(50.0, result.winProbability, 0.0)
        assertEquals(0.0, result.expectedValueR, 0.0)
    }

    @Test
    fun `short setups are simulated in the mirrored direction`() {
        val short = analysis(TradeSignal.STRONG_SELL).copy(
            entry = "65000",
            stopLoss = "65800",
            tp1 = "63400",
            tp2 = "62600",
            tp3 = "61000"
        )
        val result = MonteCarloSimulator().simulate(short, paths = 2_000)
        assertTrue(result.winProbability > 0.0)
        assertTrue(result.winProbability <= 100.0)
    }
}
