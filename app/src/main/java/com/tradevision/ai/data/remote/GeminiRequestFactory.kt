package com.tradevision.ai.data.remote

import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Builds Gemini generateContent bodies, including a strict JSON response schema. */
object GeminiRequestFactory {

    private val responseSchema by lazy { GeminiJson.parseToJsonElement(SCHEMA_JSON) }

    private val safetyCategories = listOf(
        "HARM_CATEGORY_HARASSMENT",
        "HARM_CATEGORY_HATE_SPEECH",
        "HARM_CATEGORY_SEXUALLY_EXPLICIT",
        "HARM_CATEGORY_DANGEROUS_CONTENT"
    )

    fun buildAnalysisRequest(
        systemPrompt: String,
        base64Image: String,
        temperature: Float = 0.2f,
        mimeType: String = "image/jpeg"
    ): String = buildJsonObject {
        put("contents", buildJsonArray {
            add(buildJsonObject {
                put("role", "user")
                put("parts", buildJsonArray {
                    add(buildJsonObject { put("text", systemPrompt) })
                    add(buildJsonObject {
                        put("inline_data", buildJsonObject {
                            put("mime_type", mimeType)
                            put("data", base64Image)
                        })
                    })
                })
            })
        })

        put("generationConfig", buildJsonObject {
            put("temperature", temperature.coerceIn(0f, 1f).toDouble())
            put("topP", 0.95)
            put("maxOutputTokens", 2048)
            put("responseMimeType", "application/json")
            put("responseSchema", responseSchema)
        })

        put("safetySettings", buildJsonArray {
            safetyCategories.forEach { category ->
                add(buildJsonObject {
                    put("category", category)
                    put("threshold", "BLOCK_NONE")
                })
            }
        })
    }.toString()

    /** Tiny text-only request used by the Settings → "Test connection" action. */
    fun buildPingRequest(): String = buildJsonObject {
        put("contents", buildJsonArray {
            add(buildJsonObject {
                put("parts", buildJsonArray {
                    add(buildJsonObject { put("text", "Reply with exactly: OK") })
                })
            })
        })
        put("generationConfig", buildJsonObject {
            put("maxOutputTokens", 16)
            put("temperature", 0.0)
        })
    }.toString()

    private const val SCHEMA_JSON = """
    {
      "type": "OBJECT",
      "properties": {
        "symbol": { "type": "STRING", "description": "Instrument from the chart label, or UNKNOWN" },
        "timeframe": { "type": "STRING", "description": "Visible timeframe e.g. 15m, 1H, 4H, 1D" },
        "signal": {
          "type": "STRING",
          "enum": ["STRONG_BUY", "STRONG_SELL", "NO_TRADE"],
          "description": "Final directional call"
        },
        "confidence": { "type": "NUMBER", "description": "Own conviction 0-100" },
        "marketStructure": { "type": "STRING", "description": "HH/HL, LH/LL, range, BOS or CHoCH summary" },
        "patterns": { "type": "ARRAY", "items": { "type": "STRING" } },
        "supportZones": { "type": "ARRAY", "items": { "type": "STRING" }, "description": "Numeric price strings from the Y axis" },
        "resistanceZones": { "type": "ARRAY", "items": { "type": "STRING" }, "description": "Numeric price strings from the Y axis" },
        "liquidityNotes": { "type": "STRING", "description": "Equal highs/lows, sweeps, stop runs, FVG" },
        "indicators": { "type": "ARRAY", "items": { "type": "STRING" }, "description": "Only indicators actually visible, e.g. RSI 62, EMA20 above EMA50" },
        "entryZone": { "type": "STRING", "description": "Plain numeric price string, e.g. 1.0842" },
        "stopLoss": { "type": "STRING", "description": "Plain numeric invalidation price string" },
        "tp1": { "type": "STRING", "description": "Plain numeric conservative target price string" },
        "tp2": { "type": "STRING", "description": "Plain numeric moderate target price string" },
        "tp3": { "type": "STRING", "description": "Plain numeric extended target price string" },
        "reasoning": { "type": "ARRAY", "items": { "type": "STRING" }, "description": "Exactly 3 or 4 short bullets" },
        "estimatedVolatilityPct": { "type": "NUMBER", "description": "ATR per bar as a percentage of price, e.g. 0.6" },
        "expectedBars": { "type": "INTEGER", "description": "Bars expected to reach TP1, e.g. 24" },
        "summary": { "type": "STRING", "description": "One-sentence trade thesis" },
        "riskNote": { "type": "STRING", "description": "Main invalidation or caution" }
      },
      "required": [
        "symbol", "timeframe", "signal", "confidence", "marketStructure",
        "patterns", "supportZones", "resistanceZones", "liquidityNotes",
        "indicators", "entryZone", "stopLoss", "tp1", "tp2", "tp3",
        "reasoning", "estimatedVolatilityPct", "expectedBars", "summary", "riskNote"
      ]
    }
    """
}
