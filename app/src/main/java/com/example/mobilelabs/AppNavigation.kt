package com.example.mobilelabs

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private object AppRoute {
    const val START = "start"
    const val REGISTRATION = "registration"
    const val CONTENT = "content"
    const val SETTINGS = "settings"
}

@Composable
internal fun AppNavigation(
    characterDataSource: CharacterDataSource = CharacterRepository
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppRoute.START) {
        composable(AppRoute.START) {
            ScreenLifecycleLogger("StartFragment")
            StartScreen(
                onRegistrationClick = { navController.navigate(AppRoute.REGISTRATION) },
                onLoginClick = {
                    navController.navigate(AppRoute.CONTENT) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoute.REGISTRATION) {
            ScreenLifecycleLogger("RegistrationFragment")
            RegistrationScreen(onRegistrationComplete = { navController.popBackStack() })
        }

        composable(AppRoute.CONTENT) {
            ScreenLifecycleLogger("ContentFragment")
            ContentScreen(
                onSettingsClick = { navController.navigate(AppRoute.SETTINGS) },
                characterDataSource = characterDataSource
            )
        }

        composable(AppRoute.SETTINGS) {
            ScreenLifecycleLogger("SettingsFragment")
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
