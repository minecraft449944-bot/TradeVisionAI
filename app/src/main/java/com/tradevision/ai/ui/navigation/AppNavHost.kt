package com.tradevision.ai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.core.AppContainer
import com.tradevision.ai.ui.analysis.AnalysisScreen
import com.tradevision.ai.ui.history.HistoryScreen
import com.tradevision.ai.ui.home.HomeScreen
import com.tradevision.ai.ui.result.ResultScreen
import com.tradevision.ai.ui.settings.SettingsScreen
import com.tradevision.ai.ui.viewmodel.AnalysisViewModel
import com.tradevision.ai.ui.viewmodel.HistoryViewModel
import com.tradevision.ai.ui.viewmodel.ResultViewModel
import com.tradevision.ai.ui.viewmodel.SettingsViewModel

/** Screen graph with argument-aware factories for analysis and result screens. */
@Composable
fun AppNavHost(
    container: AppContainer,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as TradeVisionApplication

    NavHost(
        navController = navController,
        startDestination = Screen.Home,
        modifier = modifier
    ) {
        composable(Screen.Home) {
            HomeScreen(
                onOpenAnalysis = { navController.navigate(Screen.analysis(it)) },
                onOpenHistory = { navController.navigate(Screen.History) },
                onOpenSettings = { navController.navigate(Screen.Settings) }
            )
        }

        composable(
            route = "${Screen.Analysis}/{imageId}",
            arguments = listOf(navArgument("imageId") { type = NavType.StringType })
        ) { entry ->
            val imageId = entry.arguments?.getString("imageId") ?: return@composable
            val vm: AnalysisViewModel = viewModel(factory = AnalysisViewModel.factory(imageId, app))
            AnalysisScreen(
                viewModel = vm,
                imageId = imageId,
                onBack = { navController.popBackStack() },
                onResult = { recordId ->
                    navController.navigate(Screen.result(recordId)) {
                        // Remove the analysis screen so Back never re-runs the API call.
                        popUpTo(Screen.Home) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "${Screen.Result}/{recordId}",
            arguments = listOf(navArgument("recordId") { type = NavType.StringType })
        ) { entry ->
            val recordId = entry.arguments?.getString("recordId") ?: return@composable
            val vm: ResultViewModel = viewModel(factory = ResultViewModel.factory(recordId, app))
            ResultScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Screen.History) {
            HistoryScreen(
                viewModel = viewModel<HistoryViewModel>(),
                onOpenResult = { navController.navigate(Screen.result(it)) }
            )
        }

        composable(Screen.Settings) {
            SettingsScreen(
                viewModel = viewModel<SettingsViewModel>(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
