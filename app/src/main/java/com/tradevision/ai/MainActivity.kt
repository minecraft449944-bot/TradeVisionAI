package com.tradevision.ai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.tradevision.ai.core.AppContainer
import com.tradevision.ai.ui.TradeVisionApp
import com.tradevision.ai.ui.theme.TradeVisionTheme

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = (application as TradeVisionApplication).container
        enableEdgeToEdge()
        setContent {
            TradeVisionTheme {
                TradeVisionApp(
                    container = container,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    /** Accepts ACTION_SEND / ACTION_SEND_MULTIPLE image URIs from trading apps. */
    private fun handleIncomingIntent(intent: Intent) {
        val uri: Uri? = when (intent.action) {
            Intent.ACTION_SEND -> runCatching {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            }.getOrNull()

            Intent.ACTION_SEND_MULTIPLE -> runCatching {
                @Suppress("DEPRECATION")
                intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.firstOrNull()
            }.getOrNull()

            else -> null
        }
        uri?.let { container.incomingImages.trySend(it) }
    }
}
