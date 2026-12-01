package com.tradevision.ai.core

object ApiConfig {
    const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    const val DEFAULT_MODEL = "gemini-3.8-flash"

    /** Number of random price paths simulated locally for every analysis. */
    const val SIMULATION_PATHS = 10_000

    val SUGGESTED_MODELS = listOf(
        "gemini-3.8-flash",
        "gemini-1.5-pro",
        "gemini-3.8-flash-lite"
    )
}

object Storage {
    const val IMAGE_DIR = "images"
    const val CAMERA_DIR = "camera"
}

/** Stages shown in the high-tech analysis animation. */
enum class AnalysisStage(val headline: String, val caption: String) {
    EXTRACTING(
        "Extracting Candlestick Patterns",
        "Reading candle bodies, wicks and visible volume…"
    ),
    STRUCTURE(
        "Identifying Support / Resistance & Trendlines",
        "Mapping market structure, zones and liquidity…"
    ),
    SIMULATING(
        "Running 10,000 Monte Carlo Simulations",
        "Exploring 10,000 possible price paths using the extracted volatility…"
    ),
    COMPLETE("Analysis Complete", "Trade setup ready.");
}
