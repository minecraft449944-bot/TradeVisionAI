package com.tradevision.ai.core

import java.io.IOException

/** Typed errors with human-readable, user-facing messages. */
sealed class AppError(
    open val message: String,
    open val retryable: Boolean = true
) {
    data object MissingApiKey : AppError(
        "Add your Gemini API key in Settings before analysing a chart.",
        retryable = false
    )

    data object InvalidApiKey : AppError(
        "The API key was rejected. Check it in Settings (Google AI Studio → Get API key).",
        retryable = false
    )

    data class Network(val detail: String) : AppError("Network error: $detail")

    data class Http(val code: Int, val detail: String) : AppError(
        when (code) {
            401, 403 -> "Access denied by the API ($code). Check your key and model access."
            429 -> "Rate limit reached. Wait a moment and try again."
            in 500..599 -> "Gemini service is temporarily unavailable ($code)."
            else -> "API request failed ($code): $detail"
        },
        retryable = code != 401 && code != 403
    )

    data class Parsing(val detail: String) : AppError(
        "The model returned an unexpected format. Try again. ($detail)"
    )

    data class Safety(val reason: String) : AppError(
        "The request was blocked by the model safety filter: $reason",
        retryable = false
    )

    data object NoImage : AppError("The screenshot could not be read. Please try another image.")

    data class InvalidImage(val detail: String) : AppError(
        "Unsupported image: $detail",
        retryable = false
    )

    data class Unknown(val detail: String) : AppError("Something went wrong: $detail")
}

/** Maps low-level exceptions to [AppError] so the UI never leaks stack traces. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppErrorException -> error
    is IOException -> AppError.Network(localizedMessage ?: "no connection")
    else -> AppError.Unknown(localizedMessage ?: javaClass.simpleName)
}

class AppErrorException(val error: AppError) : Exception(error.message)
