package com.tradevision.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tradevision.ai.R
import com.tradevision.ai.core.AppError
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.ui.theme.PriceStyle
import com.tradevision.ai.ui.theme.TVColors

@Composable
fun DashboardCard(
    modifier: Modifier = Modifier,
    containerColor: Color = TVColors.Surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, TVColors.Border, RoundedCornerShape(18.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = TVColors.TextPrimary)
        action?.invoke()
    }
}

@Composable
fun PrimaryActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    badge: String? = null,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TVColors.Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TVColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TVColors.TextSecondary)
            }
            if (badge != null) {
                Tag(text = badge, color = tint)
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = TVColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

enum class BadgeSize { SMALL, MEDIUM, LARGE }

@Composable
fun SignalBadge(
    signal: TradeSignal,
    size: BadgeSize = BadgeSize.MEDIUM,
    modifier: Modifier = Modifier
) {
    val color = when (signal) {
        TradeSignal.STRONG_BUY -> TVColors.Green
        TradeSignal.STRONG_SELL -> TVColors.Red
        TradeSignal.NO_TRADE -> TVColors.Amber
    }
    val fontSize = when (size) {
        BadgeSize.SMALL -> 10.sp
        BadgeSize.MEDIUM -> 13.sp
        BadgeSize.LARGE -> 27.sp
    }
    val radius = when (size) {
        BadgeSize.SMALL -> 8.dp
        BadgeSize.MEDIUM -> 10.dp
        BadgeSize.LARGE -> 18.dp
    }
    val horizontal = when (size) {
        BadgeSize.SMALL -> 8.dp
        BadgeSize.MEDIUM -> 12.dp
        BadgeSize.LARGE -> 20.dp
    }
    val vertical = when (size) {
        BadgeSize.SMALL -> 4.dp
        BadgeSize.MEDIUM -> 7.dp
        BadgeSize.LARGE -> 18.dp
    }
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = if (size == BadgeSize.LARGE) 0.12f else 0.14f))
            .border(1.dp, color.copy(alpha = 0.55f), shape)
            .padding(horizontal = horizontal, vertical = vertical),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = signal.displayName,
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Tag(
    text: String,
    color: Color = TVColors.Accent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun CopyableLevelRow(
    label: String,
    value: String,
    tint: Color,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TVColors.TextSecondary)
        Spacer(Modifier.width(8.dp))
        Text(
            value,
            style = PriceStyle,
            color = tint,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.ContentCopy,
                contentDescription = "Copy $label",
                tint = TVColors.TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun BulletPoint(text: String, color: Color = TVColors.TextSecondary) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(TVColors.Accent)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color)
    }
}

@Composable
fun RiskDisclaimer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TVColors.Surface.copy(alpha = 0.7f))
            .padding(12.dp)
    ) {
        Icon(
            Icons.Default.Info,
            contentDescription = null,
            tint = TVColors.TextMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = TVColors.TextMuted
        )
    }
}

@Composable
fun ErrorStateCard(error: AppError, onRetry: (() -> Unit)? = null) {
    DashboardCard(containerColor = TVColors.RedSoft.copy(alpha = 0.45f)) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = TVColors.Red,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Analysis failed", color = TVColors.Red, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(error.message, color = TVColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                if (onRetry != null && error.retryable) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.clickable(onClick = onRetry),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Refresh, null, tint = TVColors.Accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Try again", color = TVColors.Accent, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TVColors.SurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(value, color = color, style = MaterialTheme.typography.titleMedium)
        Text(label, color = TVColors.TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}
