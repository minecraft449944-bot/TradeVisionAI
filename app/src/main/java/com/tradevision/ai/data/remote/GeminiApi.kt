package com.tradevision.ai.data.remote

import com.tradevision.ai.core.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Thin, dependency-free OkHttp client for Gemini's generateContent endpoint. */
class GeminiApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .callTimeout(200, TimeUnit.SECONDS)
        .build()
) {

    /** Thrown for any non-2xx response; carries the API's own error message. */
    class GeminiHttpException(val code: Int, val detail: String) : IOException("$code: $detail")

    suspend fun generateContent(
        model: String,
        apiKey: String,
        jsonBody: String
    ): GeminiResponse = withContext(Dispatchers.IO) {
        val url = "${ApiConfig.BASE_URL}${model}:generateContent"
        val request = Request.Builder()
            .url(url)
            // Header instead of query parameter: keys are not written to access logs.
            .header("x-goog-api-key", apiKey)
            .post(jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string().orEmpty()

        if (!response.isSuccessful) {
            val detail = runCatching {
                GeminiJson.decodeFromString<GeminiErrorResponse>(body).error?.message
            }.getOrNull()?.takeIf { it.isNotBlank() }
                ?: body.take(300).ifBlank { "empty error response" }
            throw GeminiHttpException(response.code, detail)
        }

        GeminiJson.decodeFromString<GeminiResponse>(body)
    }
}
