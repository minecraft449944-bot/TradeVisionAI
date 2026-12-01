package com.tradevision.ai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trade_records")
data class TradeEntity(
    @PrimaryKey val id: String,
    val createdAt: Long,
    val imageId: String,
    val symbol: String,
    val timeframe: String,
    val signal: String,          // TradeSignal.apiValue
    val modelConfidence: Double,
    val winProbability: Double,  // from the 10k-path simulation
    val tp2Probability: Double,
    val tp3Probability: Double,
    val stopProbability: Double,
    val noTouchProbability: Double,
    val averageWinR: Double,
    val pathsRun: Int,
    val entry: String,
    val stopLoss: String,
    val tp1: String,
    val tp2: String,
    val tp3: String,
    val rr: String,
    val expectedValueR: Double,
    val marketStructure: String,
    val reasoning: List<String>,
    val patterns: List<String>,
    val supports: List<String>,
    val resistances: List<String>,
    val indicators: List<String>,
    val liquidityNotes: String,
    val summary: String,
    val riskNote: String,
    val volatilityPct: Double,
    val horizonBars: Int,
    val modelName: String,
    val outcome: String? = null // WIN | LOSS | null (open)
)
