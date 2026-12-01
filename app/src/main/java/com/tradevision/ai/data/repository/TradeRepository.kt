package com.tradevision.ai.data.repository

import com.tradevision.ai.data.local.TradeDao
import com.tradevision.ai.data.local.TradeEntity
import com.tradevision.ai.data.model.AnalysisOutcome
import com.tradevision.ai.data.model.SimulationResult
import com.tradevision.ai.data.model.TradeAnalysis
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.image.ImageStore
import com.tradevision.ai.util.formatMultiple
import com.tradevision.ai.util.parsePrice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import kotlin.math.abs

/** Local trade log: Room metadata + private screenshot files. */
class TradeRepository(
    private val dao: TradeDao,
    private val imageStore: ImageStore
) {
    fun observeAll(): Flow<List<TradeEntity>> = dao.observeAll()

    suspend fun save(outcome: AnalysisOutcome, imageId: String): String {
        val a = outcome.analysis
        val s = outcome.simulation
        val id = UUID.randomUUID().toString()
        val entry = parsePrice(a.entry)
        val stop = parsePrice(a.stopLoss)
        val tp1 = parsePrice(a.tp1)
        val risk = if (entry != null && stop != null) abs(entry - stop) else 0.0
        val reward = if (entry != null && tp1 != null) abs(tp1 - entry) else 0.0

        dao.upsert(
            TradeEntity(
                id = id,
                createdAt = System.currentTimeMillis(),
                imageId = imageId,
                symbol = a.symbol,
                timeframe = a.timeframe,
                signal = a.signal.apiValue,
                modelConfidence = a.modelConfidence,
                winProbability = s.winProbability,
                tp2Probability = s.tp2Probability,
                tp3Probability = s.tp3Probability,
                stopProbability = s.stopProbability,
                noTouchProbability = s.noTouchProbability,
                averageWinR = s.averageWinR,
                pathsRun = s.pathsRun,
                entry = a.entry.orEmpty(),
                stopLoss = a.stopLoss.orEmpty(),
                tp1 = a.tp1.orEmpty(),
                tp2 = a.tp2.orEmpty(),
                tp3 = a.tp3.orEmpty(),
                rr = if (risk > 0 && reward > 0) "1 : ${formatMultiple(reward / risk)}" else "—",
                expectedValueR = s.expectedValueR,
                marketStructure = a.marketStructure,
                reasoning = a.reasoning,
                patterns = a.patterns,
                supports = a.supports,
                resistances = a.resistances,
                indicators = a.indicators,
                liquidityNotes = a.liquidityNotes,
                summary = a.summary,
                riskNote = a.riskNote,
                volatilityPct = a.volatilityPct,
                horizonBars = s.horizonBars,
                modelName = a.modelName
            )
        )
        return id
    }

    suspend fun get(id: String): TradeEntity? = dao.getById(id)

    suspend fun setOutcome(id: String, outcome: String?) = dao.setOutcome(id, outcome)

    suspend fun delete(id: String) {
        val record = dao.getById(id)
        dao.delete(id)
        record?.let { imageStore.delete(it.imageId) }
    }

    suspend fun clearAll() {
        dao.observeAll().first().forEach { imageStore.delete(it.imageId) }
        dao.clearAll()
    }
}

/* --------------------- Entity → domain for detail UI ---------------------- */

fun TradeEntity.toAnalysis(): TradeAnalysis = TradeAnalysis(
    symbol = symbol,
    timeframe = timeframe,
    signal = TradeSignal.from(signal),
    modelConfidence = modelConfidence,
    marketStructure = marketStructure,
    patterns = patterns,
    supports = supports,
    resistances = resistances,
    liquidityNotes = liquidityNotes,
    indicators = indicators,
    entry = entry.takeIf { it.isNotBlank() },
    stopLoss = stopLoss.takeIf { it.isNotBlank() },
    tp1 = tp1.takeIf { it.isNotBlank() },
    tp2 = tp2.takeIf { it.isNotBlank() },
    tp3 = tp3.takeIf { it.isNotBlank() },
    reasoning = reasoning,
    volatilityPct = volatilityPct,
    expectedBars = horizonBars,
    summary = summary,
    riskNote = riskNote,
    modelName = modelName
)

fun TradeEntity.toSimulation(): SimulationResult = SimulationResult(
    pathsRun = pathsRun,
    winProbability = winProbability,
    tp2Probability = tp2Probability,
    tp3Probability = tp3Probability,
    stopProbability = stopProbability,
    noTouchProbability = noTouchProbability,
    expectedValueR = expectedValueR,
    averageWinR = averageWinR,
    horizonBars = horizonBars
)
