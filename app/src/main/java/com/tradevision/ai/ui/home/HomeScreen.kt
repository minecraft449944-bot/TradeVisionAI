package com.tradevision.ai.ui.home
import androidx.compose.runtime.LaunchedEffect

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.data.local.TradeEntity
import com.tradevision.ai.ui.components.DashboardCard
import com.tradevision.ai.ui.components.PrimaryActionCard
import com.tradevision.ai.ui.components.RiskDisclaimer
import com.tradevision.ai.ui.components.SectionTitle
import com.tradevision.ai.ui.components.SignalBadge
import com.tradevision.ai.ui.components.BadgeSize
import com.tradevision.ai.ui.theme.TVColors
import com.tradevision.ai.ui.viewmodel.HomeEvent
import com.tradevision.ai.ui.viewmodel.HomeViewModel
import com.tradevision.ai.util.formatPercent
import com.tradevision.ai.util.formatRelativeTime

/** Home dashboard: the single entry point for all image sources. */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onOpenAnalysis: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TradeVisionApplication

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.processUri(uri)
    }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) cameraUri?.let { viewModel.processUri(it, fromCamera = true) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.OpenAnalysis -> onOpenAnalysis(event.imageId)
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    val hasKey by produceState(initialValue = false) {
        app.container.settingsStore.settingsFlow.collect { value = it.hasApiKey }
    }
    val recent by produceState(initialValue = emptyList<TradeEntity>()) {
        app.container.tradeRepository.observeAll().collect { value = it.take(3) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TVColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Brand header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(TVColors.Accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ShowChart,
                    contentDescription = null,
                    tint = TVColors.Accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "TradeVision AI",
                    style = MaterialTheme.typography.titleLarge,
                    color = TVColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Probabilistic price-action engine",
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextSecondary
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, "Settings", tint = TVColors.TextSecondary)
            }
        }

        Spacer(Modifier.height(22.dp))

        // AI engine status
        DashboardCard(containerColor = if (hasKey) TVColors.Surface else TVColors.AmberSoft.copy(alpha = 0.5f)) {
            Row(
                Modifier.clickable(onClick = onOpenSettings),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(if (hasKey) TVColors.Green else TVColors.Amber)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (hasKey) "AI engine ready" else "API key required",
                        style = MaterialTheme.typography.titleMedium,
                        color = TVColors.TextPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (hasKey) "Gemini Vision + 10,000-path simulator" else "Tap to add your Gemini API key",
                        style = MaterialTheme.typography.bodySmall,
                        color = TVColors.TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionTitle("QUICK ANALYZE")
        Spacer(Modifier.height(12.dp))

        PrimaryActionCard(
            icon = Icons.Default.PhotoLibrary,
            title = "Upload Chart Screenshot",
            subtitle = "Choose a wide or zoomed-out candlestick chart",
            tint = TVColors.Accent
        ) { pickImage.launch("image/*") }

        Spacer(Modifier.height(12.dp))

        PrimaryActionCard(
            icon = Icons.Default.ContentPaste,
            title = "Quick Paste / Share Intent",
            subtitle = "Share directly from your trading app, or paste from clipboard",
            tint = TVColors.Purple,
            badge = "SHARE"
        ) { viewModel.processClipboard() }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                cameraUri = viewModel.prepareCameraUri()
                cameraUri?.let { takePicture.launch(it) }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = TVColors.SurfaceElevated,
                contentColor = TVColors.TextSecondary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Take Photo With Camera")
        }

        Spacer(Modifier.height(26.dp))
        SectionTitle(
            text = "RECENT SETUPS",
            action = {
                Text(
                    "View all",
                    style = MaterialTheme.typography.labelLarge,
                    color = TVColors.Accent,
                    modifier = Modifier.clickable(onClick = onOpenHistory)
                )
            }
        )
        Spacer(Modifier.height(12.dp))

        if (recent.isEmpty()) {
            DashboardCard {
                Text(
                    "No analyses yet. Upload a chart to generate your first signal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TVColors.TextSecondary
                )
            }
        } else {
            DashboardCard {
                recent.forEachIndexed { index, record ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${record.symbol}  •  ${record.timeframe}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TVColors.TextPrimary
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "${formatRelativeTime(record.createdAt)}  •  ${formatPercent(record.winProbability)}% win prob.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TVColors.TextSecondary
                            )
                        }
                        SignalBadge(
                            signal = com.tradevision.ai.data.model.TradeSignal.from(record.signal),
                            size = BadgeSize.SMALL
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.clickable(onClick = onOpenHistory),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.History, null, tint = TVColors.TextMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Trade history & accuracy", style = MaterialTheme.typography.labelLarge, color = TVColors.TextSecondary)
        }

        Spacer(Modifier.height(14.dp))
        RiskDisclaimer()
        Spacer(Modifier.height(8.dp))
    }
}
