package com.tradevision.ai.data.remote

import kotlinx.serialization.json.Json

/** Tolerant JSON configuration shared by request building and response decoding. */
val GeminiJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
    encodeDefaults = false
}
