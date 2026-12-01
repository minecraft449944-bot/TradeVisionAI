package com.tradevision.ai.ui.result

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.data.repository.toAnalysis
import com.tradevision.ai.image.ImageProcessor
import com.tradevision.ai.ui.components.BadgeSize
import com.tradevision.ai.ui.components.BulletPoint
import com.tradevision.ai.ui.components.CopyableLevelRow
import com.tradevision.ai.ui.components.DashboardCard
import com.tradevision.ai.ui.components.ProbabilityGauge
import com.tradevision.ai.ui.components.RiskDisclaimer
import com.tradevision.ai.ui.components.SectionTitle
import com.tradevision.ai.ui.components.SignalBadge
import com.tradevision.ai.ui.components.StatPill
import com.tradevision.ai.ui.components.Tag
import com.tradevision.ai.ui.theme.TVColors
import com.tradevision.ai.ui.viewmodel.ResultUiState
import com.tradevision.ai.ui.viewmodel.ResultViewModel
import com.tradevision.ai.util.copyToClipboard
import com.tradevision.ai.util.formatMultiple
import com.tradevision.ai.util.formatPercent
import com.tradevision.ai.util.formatTimestamp

/** The actionable signal dashboard. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: ResultViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TradeVisionApplication
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(TVColors.Background)) {
        when (val ui = state) {
            ResultUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = TVColors.Accent)
            }

            ResultUiState.Missing -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text("This analysis is no longer available.", color = TVColors.TextPrimary)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Go back") }
            }

            is ResultUiState.Loaded -> {
                val record = ui.record
                val analysis = remember(record.id) { record.toAnalysis() }
                val tone = when (analysis.signal) {
                    TradeSignal.STRONG_BUY -> TVColors.Green
                    TradeSignal.STRONG_SELL -> TVColors.Red
                    TradeSignal.NO_TRADE -> TVColors.Amber
                }
                val screenshot = remember(record.imageId) {
                    ImageProcessor.decodePreview(
                        app.container.imageStore.pathFor(record.imageId),
                        1200
                    )?.asImageBitmap()
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    TopAppBar(
                        title = {
                            Text(
                                "Trade Signal",
                                style = MaterialTheme.typography.titleLarge,
                                color = TVColors.TextPrimary
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, "Back", tint = TVColors.TextPrimary)
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                val text = buildString {
                                    appendLine("TradeVision AI — ${analysis.symbol} ${analysis.timeframe}")
                                    appendLine(analysis.signal.displayName)
                                    appendLine("Win probability: ${formatPercent(record.winProbability)}% (${record.pathsRun} simulations)")
                                    appendLine("Entry: ${record.entry}")
                                    appendLine("Stop loss: ${record.stopLoss}")
                                    appendLine("TP1: ${record.tp1} | TP2: ${record.tp2} | TP3: ${record.tp3}")
                                    appendLine("R:R ${record.rr} | EV ${formatMultiple(record.expectedValueR)}R")
                                    appendLine()
                                    analysis.reasoning.forEach { appendLine("• $it") }
                                    appendLine()
                                    appendLine("Educational analysis only — not financial advice.")
                                }
                                if (context.copyToClipboard("TradeVision signal", text)) {
                                    Toast.makeText(context, "Signal copied", Toast.LENGTH_SHORT).show()
                                }
                            }) {
                                Icon(Icons.Default.ContentCopy, "Copy signal", tint = TVColors.TextSecondary)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = TVColors.Background,
                            titleContentColor = TVColors.TextPrimary
                        )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        // Primary signal
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SignalBadge(analysis.signal, BadgeSize.LARGE)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "${analysis.symbol}  •  ${analysis.timeframe}  •  ${formatTimestamp(record.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TVColors.TextSecondary
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        DashboardCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ProbabilityGauge(
                                    probability = record.winProbability,
                                    signal = analysis.signal,
                                    caption = if (analysis.signal == TradeSignal.NO_TRADE) {
                                        "NO CLEAR EDGE"
                                    } else "WIN PROBABILITY"
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    if (analysis.signal == TradeSignal.NO_TRADE) {
                                        "No high-probability edge detected — standing aside."
                                    } else {
                                        "${formatPercent(record.winProbability)}% probability of ${
                                            if (analysis.signal == TradeSignal.STRONG_BUY) "an upward" else "a downward"
                                        } move based on ${record.pathsRun} pattern simulations."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TVColors.TextPrimary
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                                    StatPill("STOP RISK", "${formatPercent(record.stopProbability, 0)}%", TVColors.Red)
                                    StatPill("TP2 HIT", "${formatPercent(record.tp2Probability, 0)}%", TVColors.Green)
                                    StatPill("EXPECTED VALUE", "${formatMultiple(record.expectedValueR)}R", tone)
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        SectionTitle("EXACT TRADE LEVELS")
                        Spacer(Modifier.height(10.dp))

                        DashboardCard {
                            if (analysis.hasActionableLevels) {
                                CopyableLevelRow("ENTRY ZONE", record.entry, TVColors.Accent, onCopy = {
                                    copyLevel(context, "Entry zone", record.entry)
                                })
                                Spacer(Modifier.height(10.dp))
                                CopyableLevelRow("STOP LOSS", record.stopLoss, TVColors.Red, onCopy = {
                                    copyLevel(context, "Stop loss", record.stopLoss)
                                })
                                Spacer(Modifier.height(10.dp))
                                CopyableLevelRow("TP1 • CONSERVATIVE", record.tp1, TVColors.Green, onCopy = {
                                    copyLevel(context, "Take profit 1", record.tp1)
                                })
                                Spacer(Modifier.height(10.dp))
                                CopyableLevelRow("TP2 • MODERATE", record.tp2, TVColors.Green, onCopy = {
                                    copyLevel(context, "Take profit 2", record.tp2)
                                })
                                Spacer(Modifier.height(10.dp))
                                CopyableLevelRow("TP3 • EXTENDED", record.tp3, TVColors.Green, onCopy = {
                                    copyLevel(context, "Take profit 3", record.tp3)
                                })
                                Spacer(Modifier.height(14.dp))
                                Row {
                                    Tag("R:R ${record.rr}", color = TVColors.Accent)
                                    Spacer(Modifier.width(8.dp))
                                    Tag("HORIZON ~${record.horizonBars} BARS", color = TVColors.TextSecondary)
                                }
                            } else {
                                Text(
                                    "No validated entry / stop / target geometry was found in this screenshot. " +
                                        "Do not force a trade from this analysis.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TVColors.TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        SectionTitle("MARKET READ")
                        Spacer(Modifier.height(10.dp))

                        DashboardCard {
                            Text("STRUCTURE", style = MaterialTheme.typography.labelSmall, color = TVColors.TextMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(record.marketStructure, style = MaterialTheme.typography.bodyMedium, color = TVColors.TextPrimary)
                            Spacer(Modifier.height(14.dp))

                            if (record.patterns.isNotEmpty()) {
                                Text("CANDLESTICK PATTERNS", style = MaterialTheme.typography.labelSmall, color = TVColors.TextMuted)
                                Spacer(Modifier.height(6.dp))
                                FlowRowTags(record.patterns, TVColors.Accent)
                                Spacer(Modifier.height(14.dp))
                            }

                            Text("SUPPORT", style = MaterialTheme.typography.labelSmall, color = TVColors.Green)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                record.supports.joinToString("  ·  ").ifBlank { "Not readable" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TVColors.TextSecondary
                            )
                            Spacer(Modifier.height(12.dp))

                            Text("RESISTANCE", style = MaterialTheme.typography.labelSmall, color = TVColors.Red)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                record.resistances.joinToString("  ·  ").ifBlank { "Not readable" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TVColors.TextSecondary
                            )
                            Spacer(Modifier.height(12.dp))

                            Text("LIQUIDITY", style = MaterialTheme.typography.labelSmall, color = TVColors.Purple)
                            Spacer(Modifier.height(4.dp))
                            Text(record.liquidityNotes, style = MaterialTheme.typography.bodyMedium, color = TVColors.TextSecondary)
                            if (record.indicators.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("INDICATORS", style = MaterialTheme.typography.labelSmall, color = TVColors.TextMuted)
                                Spacer(Modifier.height(6.dp))
                                FlowRowTags(record.indicators, TVColors.TextSecondary)
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        SectionTitle("WHY THIS SIGNAL")
                        Spacer(Modifier.height(10.dp))

                        DashboardCard {
                            record.reasoning.forEachIndexed { index, bullet ->
                                if (index > 0) Spacer(Modifier.height(10.dp))
                                BulletPoint(bullet)
                            }
                            Spacer(Modifier.height(14.dp))
                            Text("RISK NOTE", style = MaterialTheme.typography.labelSmall, color = TVColors.Amber)
                            Spacer(Modifier.height(4.dp))
                            Text(record.riskNote, style = MaterialTheme.typography.bodyMedium, color = TVColors.TextSecondary)
                        }

                        if (screenshot != null) {
                            Spacer(Modifier.height(18.dp))
                            SectionTitle("ANALYZED SCREENSHOT")
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TVColors.Surface)
                            ) {
                                androidx.compose.foundation.Image(
                                    bitmap = screenshot,
                                    contentDescription = "Analyzed chart",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        SectionTitle("TRACK THIS SETUP")
                        Spacer(Modifier.height(10.dp))
                        DashboardCard {
                            Text(
                                "Was this call useful after price played out?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TVColors.TextSecondary
                            )
                            Spacer(Modifier.height(12.dp))
                            Row {
                                Button(
                                    onClick = { viewModel.markOutcome("WIN") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TVColors.Green.copy(alpha = 0.18f),
                                        contentColor = TVColors.Green
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Mark Win") }
                                Spacer(Modifier.width(10.dp))
                                OutlinedButton(
                                    onClick = { viewModel.markOutcome("LOSS") },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TVColors.Red),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Mark Loss") }
                            }
                            if (record.outcome != null) {
                                Spacer(Modifier.height(12.dp))
                                Tag("OUTCOME: ${record.outcome}", color = tone)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = { showDeleteDialog = true }) {
                            Text("Delete this analysis", color = TVColors.Red)
                        }
                        Spacer(Modifier.height(12.dp))
                        RiskDisclaimer()
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete analysis?", color = TVColors.TextPrimary) },
            text = { Text("The stored signal and its screenshot will be removed from this device.", color = TVColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(onBack)
                }) { Text("Delete", color = TVColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
            containerColor = TVColors.Surface
        )
    }
}

@Composable
private fun FlowRowTags(items: List<String>, color: androidx.compose.ui.graphics.Color) {
    // Lightweight wrapping tag row (no FlowLayout dependency required).
    val rows = items.chunked(3)
    rows.forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            row.forEach { Tag(it.trim(), color = color) }
        }
        Spacer(Modifier.height(4.dp))
    }
}

private fun copyLevel(context: android.content.Context, label: String, value: String) {
    if (context.copyToClipboard(label, value)) {
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }
}
