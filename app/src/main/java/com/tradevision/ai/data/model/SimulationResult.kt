package com.tradevision.ai.data.model

/** Output of the local 10,000-path barrier-hit simulation. */
data class SimulationResult(
    val pathsRun: Int,
    val winProbability: Double,      // % of paths touching TP1 before stop
    val tp2Probability: Double,
    val tp3Probability: Double,
    val stopProbability: Double,
    val noTouchProbability: Double,
    val expectedValueR: Double,      // average R multiple across all paths
    val averageWinR: Double,
    val horizonBars: Int
)
