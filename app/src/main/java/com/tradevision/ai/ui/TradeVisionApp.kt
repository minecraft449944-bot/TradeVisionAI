package com.tradevision.ai.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tradevision.ai.core.AppContainer
import com.tradevision.ai.ui.navigation.AppNavHost
import com.tradevision.ai.ui.navigation.Screen
import com.tradevision.ai.ui.theme.TVColors

/** App shell: bottom navigation is hidden during analysis / detail screens. */
@Composable
fun TradeVisionApp(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    val showBottomBar = route == Screen.Home || route == Screen.History || route == Screen.Settings

    Scaffold(
        modifier = modifier,
        containerColor = TVColors.Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = TVColors.Surface,
                    contentColor = TVColors.TextSecondary
                ) {
                    val items = listOf(
                        Triple(Screen.Home, "Home", Icons.Default.Home),
                        Triple(Screen.History, "History", Icons.Default.History),
                        Triple(Screen.Settings, "Settings", Icons.Default.Settings)
                    )
                    items.forEach { (destination, label, icon) ->
                        NavigationBarItem(
                            selected = route == destination,
                            onClick = {
                                if (route != destination) {
                                    navController.navigate(destination) {
                                        popUpTo(Screen.Home) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TVColors.Accent,
                                selectedTextColor = TVColors.Accent,
                                unselectedIconColor = TVColors.TextMuted,
                                unselectedTextColor = TVColors.TextMuted,
                                indicatorColor = TVColors.Accent.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        AppNavHost(
            container = container,
            navController = navController,
            modifier = Modifier.padding(padding)
        )
    }
}
