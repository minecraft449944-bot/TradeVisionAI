package com.tradevision.ai.data.repository

import com.tradevision.ai.analysis.MonteCarloSimulator
import com.tradevision.ai.analysis.PromptBuilder
import com.tradevision.ai.core.AppError
import com.tradevision.ai.core.AppErrorException
import com.tradevision.ai.core.AnalysisStage
import com.tradevision.ai.core.AppResult
import com.tradevision.ai.data.model.AnalysisOutcome
import com.tradevision.ai.data.preferences.SettingsDataStore
import com.tradevision.ai.data.remote.GeminiApi
import com.tradevision.ai.data.remote.GeminiRequestFactory
import com.tradevision.ai.data.remote.GeminiResponseParser
import com.tradevision.ai.data.remote.toDomain
import com.tradevision.ai.image.ImageProcessor
import com.tradevision.ai.image.ImageStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.io.IOException

/** Orchestrates: image → Gemini vision → validated DTO → 10k-path simulation. */
class AnalysisRepository(
    private val imageStore: ImageStore,
    private val api: GeminiApi,
    private val settings: SettingsDataStore,
    private val simulator: MonteCarloSimulator
) {

    suspend fun analyze(
        imageId: String,
        onStage: (AnalysisStage) -> Unit
    ): AppResult<AnalysisOutcome> {
        val config = settings.settingsFlow.first()
        if (!config.hasApiKey) return AppResult.Failure(AppError.MissingApiKey)
        if (!imageStore.exists(imageId)) return AppResult.Failure(AppError.NoImage)

        val bitmap = ImageProcessor.decodePreview(
            imageStore.pathFor(imageId),
            maxDimension = 2400
        ) ?: return AppResult.Failure(AppError.NoImage)
        val base64 = ImageProcessor.toBase64(bitmap)

        onStage(AnalysisStage.EXTRACTING)

        val response = try {
            api.generateContent(
                model = config.model,
                apiKey = config.apiKey.trim(),
                jsonBody = GeminiRequestFactory.buildAnalysisRequest(
                    systemPrompt = PromptBuilder.build(config.advancedPrompt),
                    base64Image = base64,
                    temperature = config.temperature
                )
            )
        } catch (e: GeminiApi.GeminiHttpException) {
            val error = when (e.code) {
                401, 403 -> AppError.InvalidApiKey
                else -> AppError.Http(e.code, e.detail)
            }
            return AppResult.Failure(error)
        } catch (e: IOException) {
            return AppResult.Failure(AppError.Network(e.localizedMessage ?: "no connection"))
        } catch (e: Exception) {
            return AppResult.Failure(AppError.Unknown(e.localizedMessage ?: e.javaClass.simpleName))
        }

        val rawText = try {
            GeminiResponseParser.extractText(response)
        } catch (e: AppErrorException) {
            return AppResult.Failure(e.error)
        }

        val dto = try {
            GeminiResponseParser.parseAnalysis(rawText)
        } catch (e: AppErrorException) {
            return AppResult.Failure(e.error)
        }

        val analysis = dto.toDomain(config.model)

        onStage(AnalysisStage.STRUCTURE)
        delay(420) // Give the animation room to breathe between stages.
        onStage(AnalysisStage.SIMULATING)
        val simulation = simulator.simulate(analysis)
        delay(480)
        onStage(AnalysisStage.COMPLETE)

        return AppResult.Success(AnalysisOutcome(analysis, simulation))
    }

    /** Settings → Test connection: verifies key + model with a tiny text request. */
    suspend fun testConnection(): AppResult<String> {
        val config = settings.settingsFlow.first()
        if (!config.hasApiKey) return AppResult.Failure(AppError.MissingApiKey)
        return try {
            val response = api.generateContent(
                model = config.model,
                apiKey = config.apiKey.trim(),
                jsonBody = GeminiRequestFactory.buildPingRequest()
            )
            val text = GeminiResponseParser.extractText(response)
            if (text.contains("OK", ignoreCase = true)) {
                AppResult.Success("Connected to ${config.model}")
            } else {
                AppResult.Failure(AppError.Parsing("unexpected reply: ${text.take(40)}"))
            }
        } catch (e: GeminiApi.GeminiHttpException) {
            AppResult.Failure(
                if (e.code in listOf(401, 403)) AppError.InvalidApiKey
                else AppError.Http(e.code, e.detail)
            )
        } catch (e: IOException) {
            AppResult.Failure(AppError.Network(e.localizedMessage ?: "no connection"))
        } catch (e: AppErrorException) {
            AppResult.Failure(e.error)
        } catch (e: Exception) {
            AppResult.Failure(AppError.Unknown(e.localizedMessage ?: e.javaClass.simpleName))
        }
    }
}
