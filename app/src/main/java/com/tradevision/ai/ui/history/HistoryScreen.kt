package com.tradevision.ai.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.tradevision.ai.data.local.TradeEntity
import com.tradevision.ai.data.model.TradeSignal
import com.tradevision.ai.image.ImageProcessor
import com.tradevision.ai.ui.components.BadgeSize
import com.tradevision.ai.ui.components.DashboardCard
import com.tradevision.ai.ui.components.RiskDisclaimer
import com.tradevision.ai.ui.components.SignalBadge
import com.tradevision.ai.ui.components.StatPill
import com.tradevision.ai.ui.components.Tag
import com.tradevision.ai.ui.theme.TVColors
import com.tradevision.ai.ui.viewmodel.HistoryFilter
import com.tradevision.ai.ui.viewmodel.HistoryViewModel
import com.tradevision.ai.util.formatPercent
import com.tradevision.ai.util.formatRelativeTime

/** Locally stored setups with outcome tracking and accuracy stats. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onOpenResult: (String) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TradeVisionApplication
    val records by viewModel.records.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }

    val filtered = when (filter) {
        HistoryFilter.ALL -> records
        HistoryFilter.WIN -> records.filter { it.outcome == "WIN" }
        HistoryFilter.LOSS -> records.filter { it.outcome == "LOSS" }
        HistoryFilter.OPEN -> records.filter { it.outcome == null }
    }
    val (wins, graded) = HistoryViewModel.accuracy(records)
    val accuracy = if (graded > 0) wins.toDouble() / graded * 100.0 else 0.0

    Column(modifier = Modifier.fillMaxSize().background(TVColors.Background)) {
        TopAppBar(
            title = {
                Text("Trade History", style = MaterialTheme.typography.titleLarge, color = TVColors.TextPrimary)
            },
            actions = {
                IconButton(onClick = { confirmClear = true }) {
                    Icon(Icons.Default.DeleteSweep, "Clear history", tint = TVColors.TextSecondary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = TVColors.Background,
                titleContentColor = TVColors.TextPrimary
            )
        )

        Column(Modifier.padding(horizontal = 20.dp)) {
            DashboardCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill("ANALYSES", "${records.size}", TVColors.Accent)
                    StatPill("GRADED", "$graded", TVColors.Purple)
                    StatPill("ACCURACY", "${formatPercent(accuracy, 0)}%", TVColors.Green)
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HistoryFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { viewModel.setFilter(option) },
                        label = {
                            Text(
                                when (option) {
                                    HistoryFilter.ALL -> "All"
                                    HistoryFilter.WIN -> "Wins"
                                    HistoryFilter.LOSS -> "Losses"
                                    HistoryFilter.OPEN -> "Open"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TVColors.Accent.copy(alpha = 0.18f),
                            selectedLabelColor = TVColors.Accent,
                            containerColor = TVColors.Surface,
                            labelColor = TVColors.TextSecondary
                        )
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(
                    when {
                        records.isEmpty() -> "No setups saved yet. Analyze a chart to start your log."
                        else -> "No setups match this filter."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TVColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = filtered, key = { it.id }) { record ->
                    HistoryRow(
                        record = record,
                        imagePath = app.container.imageStore.pathFor(record.imageId),
                        onOpen = { onOpenResult(record.id) },
                        onDelete = { viewModel.delete(record.id) },
                        onOutcome = { viewModel.markOutcome(record.id, it) }
                    )
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    RiskDisclaimer()
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all history?", color = TVColors.TextPrimary) },
            text = { Text("All saved signals and screenshots will be permanently deleted.", color = TVColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    viewModel.clearAll()
                }) { Text("Clear all", color = TVColors.Red) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
            containerColor = TVColors.Surface
        )
    }
}

@Composable
private fun HistoryRow(
    record: TradeEntity,
    imagePath: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onOutcome: (String?) -> Unit
) {
    val thumbnail = remember(record.imageId) {
        ImageProcessor.decodePreview(imagePath, 160)?.asImageBitmap()
    }
    val signal = TradeSignal.from(record.signal)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TVColors.Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TVColors.SurfaceElevated)
            ) {
                if (thumbnail != null) {
                    Image(thumbnail, null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${record.symbol}  •  ${record.timeframe}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TVColors.TextPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "${formatRelativeTime(record.createdAt)}   ${formatPercent(record.winProbability)}%   ${record.rr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SignalBadge(signal, BadgeSize.SMALL)
                    if (record.outcome != null) {
                        Tag(
                            record.outcome,
                            color = if (record.outcome == "WIN") TVColors.Green else TVColors.Red
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Delete", tint = TVColors.TextMuted, modifier = Modifier.size(17.dp))
                }
                if (record.outcome == null) {
                    TextButton(onClick = { onOutcome("WIN") }) {
                        Text("W", style = MaterialTheme.typography.labelSmall, color = TVColors.Green)
                    }
                }
            }
        }
    }
}
