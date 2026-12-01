package com.tradevision.ai

import android.app.Application
import com.tradevision.ai.core.AppContainer

class TradeVisionApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
