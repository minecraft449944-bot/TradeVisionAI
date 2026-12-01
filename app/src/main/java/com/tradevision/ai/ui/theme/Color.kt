package com.tradevision.ai.ui.theme

import androidx.compose.ui.graphics.Color

/** TradingView / Binance-inspired dark financial palette. */
object TVColors {
    val Background = Color(0xFF080B12)
    val Surface = Color(0xFF0F1522)
    val SurfaceElevated = Color(0xFF151D2E)
    val Border = Color(0xFF1F2A3D)
    val TextPrimary = Color(0xFFE8EDF7)
    val TextSecondary = Color(0xFF8B98AD)
    val TextMuted = Color(0xFF5C6880)

    val Green = Color(0xFF0ECB81)
    val GreenSoft = Color(0xFF123D33)
    val Red = Color(0xFFF6465D)
    val RedSoft = Color(0xFF3D1B25)
    val Amber = Color(0xFFF0B90B)
    val AmberSoft = Color(0xFF3B3215)
    val Accent = Color(0xFF4C8DFF)
    val Purple = Color(0xFF9B6DFF)

    fun forSignal(isBuy: Boolean, isSell: Boolean): Color = when {
        isBuy -> Green
        isSell -> Red
        else -> Amber
    }
}
