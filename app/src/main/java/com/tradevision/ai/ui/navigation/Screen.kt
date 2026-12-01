package com.tradevision.ai.ui.navigation

/** Compose navigation routes. */
object Screen {
    const val Home = "home"
    const val Analysis = "analysis"
    const val Result = "result"
    const val History = "history"
    const val Settings = "settings"

    fun analysis(imageId: String) = "$Analysis/$imageId"
    fun result(recordId: String) = "$Result/$recordId"
}
