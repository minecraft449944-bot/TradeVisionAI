package com.tradevision.ai.ui.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tradevision.ai.core.ApiConfig
import com.tradevision.ai.ui.components.DashboardCard
import com.tradevision.ai.ui.components.RiskDisclaimer
import com.tradevision.ai.ui.components.SectionTitle
import com.tradevision.ai.ui.components.Tag
import com.tradevision.ai.ui.theme.TVColors
import com.tradevision.ai.ui.viewmodel.SettingsViewModel
import com.tradevision.ai.ui.viewmodel.TestState

/** User configuration: API key, model, temperature, prompt depth, data cleanup. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val keyDraft by viewModel.apiKeyDraft.collectAsStateWithLifecycle()
    val modelDraft by viewModel.modelDraft.collectAsStateWithLifecycle()
    val testState by viewModel.testState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var showKey by remember { mutableStateOf(false) }
    var temperatureDraft by remember { mutableFloatStateOf(settings.temperature) }
    var confirmClear by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(TVColors.Background)) {
        TopAppBar(
            title = { Text("Settings", style = MaterialTheme.typography.titleLarge, color = TVColors.TextPrimary) },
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
            SectionTitle("AI VISION ENGINE")
            Spacer(Modifier.height(10.dp))

            DashboardCard {
                OutlinedTextField(
                    value = keyDraft,
                    onValueChange = viewModel::onApiKeyChange,
                    label = { Text("Gemini API key") },
                    placeholder = { Text("AIza…") },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showKey) "Hide key" else "Show key",
                                tint = TVColors.TextSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TVColors.Accent,
                        unfocusedBorderColor = TVColors.Border,
                        focusedTextColor = TVColors.TextPrimary,
                        unfocusedTextColor = TVColors.TextPrimary,
                        cursorColor = TVColors.Accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Stored only on this device. Get a key from Google AI Studio → API keys.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextMuted
                )
                if (settings.hasApiKey) {
                    Spacer(Modifier.height(6.dp))
                    Tag("SAVED: ${maskKey(settings.apiKey)}", color = TVColors.Green)
                }
                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = viewModel::saveAll,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TVColors.Accent,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save")
                    }
                    OutlinedButton(
                        onClick = viewModel::clearApiKey,
                        modifier = Modifier.weight(1f)
                    ) { Text("Remove key") }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = viewModel::testConnection,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = testState !is TestState.Running,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TVColors.SurfaceElevated,
                        contentColor = TVColors.TextPrimary
                    )
                ) {
                    if (testState is TestState.Running) {
                        CircularProgressIndicator(
                            color = TVColors.Accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Testing…")
                    } else {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Test Connection")
                    }
                }

                when (val result = testState) {
                    is TestState.Success -> {
                        Spacer(Modifier.height(10.dp))
                        Tag(result.message, color = TVColors.Green)
                    }

                    is TestState.Failed -> {
                        Spacer(Modifier.height(10.dp))
                        Text(result.error.message, style = MaterialTheme.typography.bodySmall, color = TVColors.Red)
                    }

                    else -> Unit
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("MODEL & PROMPT")
            Spacer(Modifier.height(10.dp))

            DashboardCard {
                OutlinedTextField(
                    value = modelDraft,
                    onValueChange = viewModel::onModelChange,
                    label = { Text("Model ID") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TVColors.Accent,
                        unfocusedBorderColor = TVColors.Border,
                        focusedTextColor = TVColors.TextPrimary,
                        unfocusedTextColor = TVColors.TextPrimary,
                        cursorColor = TVColors.Accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Suggested models (tap to use):", style = MaterialTheme.typography.bodySmall, color = TVColors.TextMuted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ApiConfig.SUGGESTED_MODELS.take(2).forEach { model ->
                        Tag(model, color = TVColors.Accent, modifier = Modifier.clickable {
                            viewModel.onModelChange(model)
                        })
                    }
                }
                Spacer(Modifier.height(18.dp))

                Text(
                    "Creativity: ${String.format(java.util.Locale.US, "%.1f", temperatureDraft)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TVColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Lower is more deterministic. Recommended: 0.2",
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextSecondary
                )
                Slider(
                    value = temperatureDraft,
                    onValueChange = { temperatureDraft = it },
                    onValueChangeFinished = { viewModel.setTemperature(temperatureDraft) },
                    valueRange = 0f..0.7f,
                    steps = 6
                )

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Advanced quant prompt", style = MaterialTheme.typography.titleMedium, color = TVColors.TextPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text("Adds divergence, liquidity and R:R rules", style = MaterialTheme.typography.bodySmall, color = TVColors.TextSecondary)
                    }
                    Switch(
                        checked = settings.advancedPrompt,
                        onCheckedChange = viewModel::setAdvancedPrompt
                    )
                }

                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Monte Carlo paths", modifier = Modifier.weight(1f), color = TVColors.TextSecondary)
                    Tag("${ApiConfig.SIMULATION_PATHS} (FIXED)", color = TVColors.Purple)
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("LOCAL DATA")
            Spacer(Modifier.height(10.dp))
            DashboardCard {
                Text(
                    "Analyses and screenshots are stored only on this device in a private Room database and app-private storage.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TVColors.TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { confirmClear = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TVColors.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteSweep, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete All Trade History")
                }
            }

            Spacer(Modifier.height(22.dp))
            DashboardCard {
                Text(
                    "TradeVision AI v1.0",
                    style = MaterialTheme.typography.titleMedium,
                    color = TVColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Multimodal vision analysis + local probabilistic simulation. " +
                        "No trades are placed and no data leaves your device except the screenshot sent to your configured model provider.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TVColors.TextSecondary
                )
            }

            Spacer(Modifier.height(14.dp))
            RiskDisclaimer()
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmClear) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all history?", color = TVColors.TextPrimary) },
            text = { Text("This permanently removes all saved signals and screenshots from this device.", color = TVColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    viewModel.clearHistory {}
                }) { Text("Delete all", color = TVColors.Red) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
            containerColor = TVColors.Surface
        )
    }
}

private fun maskKey(key: String): String = if (key.length <= 8) "••••" else "••••${key.takeLast(4)}"
