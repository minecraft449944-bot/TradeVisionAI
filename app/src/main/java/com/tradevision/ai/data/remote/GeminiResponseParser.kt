package com.tradevision.ai.data.remote

import com.tradevision.ai.core.AppError
import com.tradevision.ai.core.AppErrorException

/** Validates Gemini responses and extracts the structured JSON payload safely. */
object GeminiResponseParser {

    private val blockingFinishReasons = setOf("SAFETY", "BLOCKLIST", "RECITATION")

    fun extractText(response: GeminiResponse): String {
        val blockReason = response.promptFeedback?.blockReason
        if (!blockReason.isNullOrBlank()) {
            throw AppErrorException(AppError.Safety(blockReason))
        }

        val candidate = response.candidates?.firstOrNull()
            ?: throw AppErrorException(AppError.Parsing("no candidates returned"))

        val finishReason = candidate.finishReason.orEmpty()
        if (finishReason in blockingFinishReasons) {
            throw AppErrorException(AppError.Safety(finishReason.ifBlank { "blocked" }))
        }

        return candidate.content?.parts?.mapNotNull { it.text }?.joinToString("\n")?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: throw AppErrorException(AppError.Parsing("empty model response"))
    }

    /** Strips optional markdown fences and decodes the analysis DTO. */
    fun parseAnalysis(text: String): GeminiAnalysisDto {
        var cleaned = text.trim()
        if (cleaned.startsWith("```")) {
            val firstNewline = cleaned.indexOf('\n')
            if (firstNewline >= 0) cleaned = cleaned.substring(firstNewline + 1)
            val closingFence = cleaned.lastIndexOf("```")
            if (closingFence >= 0) cleaned = cleaned.substring(0, closingFence)
        }

        val firstBrace = cleaned.indexOf('{')
        val lastBrace = cleaned.lastIndexOf('}')
        if (firstBrace < 0 || lastBrace <= firstBrace) {
            throw AppErrorException(AppError.Parsing("response was not JSON"))
        }

        return runCatching {
            GeminiJson.decodeFromString<GeminiAnalysisDto>(
                cleaned.substring(firstBrace, lastBrace + 1)
            )
        }.getOrElse { e ->
            throw AppErrorException(AppError.Parsing(e.message ?: "invalid JSON"))
        }
    }
}
