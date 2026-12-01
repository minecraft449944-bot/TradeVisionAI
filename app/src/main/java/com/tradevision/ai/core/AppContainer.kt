package com.tradevision.ai.core

import android.content.Context
import android.net.Uri
import androidx.room.Room
import com.tradevision.ai.analysis.MonteCarloSimulator
import com.tradevision.ai.data.local.TradeDatabase
import com.tradevision.ai.data.preferences.SettingsDataStore
import com.tradevision.ai.data.repository.AnalysisRepository
import com.tradevision.ai.data.repository.SettingsRepository
import com.tradevision.ai.data.repository.TradeRepository
import com.tradevision.ai.image.ImageStore
import com.tradevision.ai.data.remote.GeminiApi
import kotlinx.coroutines.channels.Channel

/** Lightweight manual dependency graph (no Hilt/KSP boilerplate at runtime). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val imageStore = ImageStore(appContext)
    val settingsStore = SettingsDataStore.create(appContext)
    val settingsRepository = SettingsRepository(settingsStore)

    private val database = Room.databaseBuilder(
        appContext,
        TradeDatabase::class.java,
        "tradevision.db"
    ).fallbackToDestructiveMigration().build()

    val tradeRepository = TradeRepository(database.tradeDao(), imageStore)

    private val geminiApi = GeminiApi()
    private val simulator = MonteCarloSimulator()

    val analysisRepository = AnalysisRepository(
        imageStore = imageStore,
        api = geminiApi,
        settings = settingsStore,
        simulator = simulator
    )

    /** Latest image shared from another app; conflated so nothing is lost while backgrounded. */
    val incomingImages = Channel<Uri>(Channel.CONFLATED)
}
