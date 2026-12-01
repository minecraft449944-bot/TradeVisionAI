package com.tradevision.ai.util

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

/**
 * The vision model is instructed to return plain numeric strings (no symbols or
 * separators), but real-world output varies. This parser is deliberately lenient.
 */
fun parsePrice(raw: String?): Double? {
    if (raw.isNullOrBlank()) return null
    val cleaned = raw.trim()
        .replace("\u00A0", "")
        .replace(" ", "")
        .replace(",", "")
        .replace("$", "")
        .replace("USDT", "", ignoreCase = true)
        .replace("USD", "", ignoreCase = true)
        .replace("€", "")
        .replace("£", "")
    val value = cleaned.toDoubleOrNull() ?: return null
    return value.takeIf { it.isFinite() && it > 0.0 }
}

/** Plain decimal notation (never scientific), e.g. 0.00003452. */
fun formatPrice(value: Double?): String {
    if (value == null || !value.isFinite()) return "—"
    return BigDecimal.valueOf(value)
        .stripTrailingZeros()
        .toPlainString()
}

/** "1 : 2.5" style R:R formatting. */
fun formatMultiple(value: Double): String = when {
    !value.isFinite() -> "—"
    else -> BigDecimal.valueOf(value)
        .setScale(2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
}

fun formatPercent(value: Double, digits: Int = 1): String = String.format(
    java.util.Locale.US,
    "%.${digits}f",
    value
)

fun Double.roundToIntSafe(): Int = roundToInt().coerceAtLeast(0)
