package com.tradevision.ai.data.remote

import kotlinx.serialization.Serializable

/* ----------------------------- Wire DTOs -------------------------------- */

@Serializable
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null,
    val promptFeedback: GeminiFeedback? = null,
    val usageMetadata: GeminiUsage? = null
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null,
    val index: Int = 0
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>? = null,
    val role: String? = null
)

@Serializable
data class GeminiPart(val text: String? = null)

@Serializable
data class GeminiFeedback(val blockReason: String? = null)

@Serializable
data class GeminiUsage(
    val promptTokenCount: Int = 0,
    val candidatesTokenCount: Int = 0,
    val totalTokenCount: Int = 0
)

@Serializable
data class GeminiErrorResponse(val error: GeminiErrorDetail? = null)

@Serializable
data class GeminiErrorDetail(
    val message: String? = null,
    val status: String? = null,
    val code: Int? = null
)

/* ---------------------- Structured analysis payload ---------------------- */

/**
 * Mirrors the responseSchema sent with every request. All fields are nullable
 * with defaults so a partial model response never crashes the parser.
 */
@Serializable
data class GeminiAnalysisDto(
    val symbol: String? = null,
    val timeframe: String? = null,
    val signal: String? = null,
    val confidence: Double? = null,
    val marketStructure: String? = null,
    val patterns: List<String>? = null,
    val supportZones: List<String>? = null,
    val resistanceZones: List<String>? = null,
    val liquidityNotes: String? = null,
    val indicators: List<String>? = null,
    val entryZone: String? = null,
    val stopLoss: String? = null,
    val tp1: String? = null,
    val tp2: String? = null,
    val tp3: String? = null,
    val reasoning: List<String>? = null,
    val estimatedVolatilityPct: Double? = null,
    val expectedBars: Int? = null,
    val summary: String? = null,
    val riskNote: String? = null
)
