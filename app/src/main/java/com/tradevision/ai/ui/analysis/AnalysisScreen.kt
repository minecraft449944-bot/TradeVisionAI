package com.tradevision.ai.ui.analysis
import androidx.compose.ui.unit.sp

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.core.AnalysisStage
import com.tradevision.ai.image.ImageProcessor
import com.tradevision.ai.ui.components.DashboardCard
import com.tradevision.ai.ui.components.ErrorStateCard
import com.tradevision.ai.ui.theme.TVColors
import com.tradevision.ai.ui.viewmodel.AnalysisUiState
import com.tradevision.ai.ui.viewmodel.AnalysisViewModel

/** High-tech multi-stage progress screen while Gemini + the simulator work. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    viewModel: AnalysisViewModel,
    imageId: String,
    onBack: () -> Unit,
    onResult: (String) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TradeVisionApplication
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val screenshot = remember(imageId) {
        ImageProcessor.decodePreview(app.container.imageStore.pathFor(imageId), 1200)
            ?.asImageBitmap()
    }

    LaunchedEffect(state) {
        if (state is AnalysisUiState.Complete) {
            onResult((state as AnalysisUiState.Complete).recordId)
        }
    }

    val currentIndex = when (state) {
        is AnalysisUiState.Running -> (state as AnalysisUiState.Running).stage.ordinal
        is AnalysisUiState.Complete -> AnalysisStage.entries.size
        is AnalysisUiState.Failed -> -1
    }
    val progress by animateFloatAsState(
        targetValue = ((currentIndex + 1).coerceAtLeast(0).toFloat() / AnalysisStage.entries.size),
        animationSpec = tween(700),
        label = "analysis-progress"
    )
    val scan by rememberInfiniteTransition(label = "scan").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan-line"
    )

    Column(modifier = Modifier.fillMaxSize().background(TVColors.Background)) {
        TopAppBar(
            title = {
                Text(
                    "AI Analysis",
                    style = MaterialTheme.typography.titleLarge,
                    color = TVColors.TextPrimary
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = TVColors.TextPrimary)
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
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Screenshot preview with a subtle scanning line.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(TVColors.Surface)
                    .border(1.dp, TVColors.Border, RoundedCornerShape(16.dp))
            ) {
                if (screenshot != null) {
                    androidx.compose.foundation.Image(
                        bitmap = screenshot,
                        contentDescription = "Uploaded chart screenshot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * scan
                        drawLine(
                            color = TVColors.Accent.copy(alpha = 0.65f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            when (val ui = state) {
                is AnalysisUiState.Failed -> {
                    ErrorStateCard(error = ui.error, onRetry = { viewModel.start() })
                    Spacer(Modifier.height(16.dp))
                }

                else -> Unit
            }

            DashboardCard {
                Text(
                    "ANALYSIS PIPELINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TVColors.TextMuted,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(18.dp))

                AnalysisStage.entries.forEachIndexed { index, stage ->
                    val done = state is AnalysisUiState.Complete || (index < currentIndex && currentIndex >= 0)
                    val active = index == currentIndex && state is AnalysisUiState.Running

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        done -> TVColors.Green.copy(alpha = 0.16f)
                                        active -> TVColors.Accent.copy(alpha = 0.16f)
                                        else -> TVColors.SurfaceElevated
                                    }
                                )
                                .border(
                                    1.dp,
                                    when {
                                        done -> TVColors.Green.copy(alpha = 0.5f)
                                        active -> TVColors.Accent.copy(alpha = 0.5f)
                                        else -> TVColors.Border
                                    },
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                done -> Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = TVColors.Green,
                                    modifier = Modifier.size(14.dp)
                                )

                                active -> CircularProgressIndicator(
                                    color = TVColors.Accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(15.dp)
                                )

                                else -> Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TVColors.TextMuted
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stage.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (done || active) TVColors.TextPrimary else TVColors.TextMuted,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                stage.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = TVColors.TextSecondary
                            )
                        }
                    }
                    if (index < AnalysisStage.entries.lastIndex) Spacer(Modifier.height(20.dp))
                }

                Spacer(Modifier.height(24.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                    color = TVColors.Accent,
                    trackColor = TVColors.SurfaceElevated
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    when (state) {
                        is AnalysisUiState.Running -> "Vision models can take 15–40 seconds. Keep the app open."
                        is AnalysisUiState.Complete -> "Complete — opening your signal…"
                        is AnalysisUiState.Failed -> "Analysis stopped. Fix the issue above and retry."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextMuted
                )
            }
        }
    }
}
