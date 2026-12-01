package com.tradevision.ai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.ui.theme.TVColors
import kotlin.math.roundToInt

/** Circular win-probability meter with an animated sweep. */
@Composable
fun ProbabilityGauge(
    probability: Double,
    signal: TradeSignal,
    modifier: Modifier = Modifier,
    caption: String = "WIN PROBABILITY"
) {
    val animated by animateFloatAsState(
        targetValue = probability.coerceIn(0.0, 100.0).toFloat() / 100f,
        animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
        label = "probability-sweep"
    )
    val tone: Color = when (signal) {
        TradeSignal.STRONG_BUY -> TVColors.Green
        TradeSignal.STRONG_SELL -> TVColors.Red
        TradeSignal.NO_TRADE -> TVColors.Amber
    }

    Box(modifier = modifier.size(230.dp), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 16.dp.toPx()
            val topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
            val arcSize = androidx.compose.ui.geometry.Size(
                size.width - stroke,
                size.height - stroke
            )

            // Soft outer glow.
            drawArc(
                color = tone.copy(alpha = 0.07f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke + 14.dp.toPx(), cap = StrokeCap.Round)
            )

            // Track.
            drawArc(
                color = TVColors.SurfaceElevated,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Animated value.
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(tone.copy(alpha = 0.45f), tone)
                ),
                startAngle = 135f,
                sweepAngle = 270f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${probability.roundToInt()}%",
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                color = tone
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = TVColors.TextSecondary,
                letterSpacing = 2.sp
            )
        }
    }
}
