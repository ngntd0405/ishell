package com.ngntd.standbydroid.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ngntd.standbydroid.di.AppContainer
import com.ngntd.standbydroid.presentation.main.MainScreen
import com.ngntd.standbydroid.presentation.main.MainViewModel
import com.ngntd.standbydroid.presentation.settings.SettingsScreen
import com.ngntd.standbydroid.presentation.settings.SettingsViewModel
import com.ngntd.standbydroid.presentation.standby.StandByScreen
import com.ngntd.standbydroid.presentation.standby.StandByViewModel
import com.ngntd.standbydroid.presentation.util.Factory

object Routes {
    const val Main = "main"
    const val StandBy = "standby"
    const val Settings = "settings"
}

@Composable
fun StandByNavGraph(
    navController: NavHostController,
    container: AppContainer
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Main
    ) {
        composable(Routes.Main) {
            val viewModel: MainViewModel = viewModel(
                factory = Factory {
                    MainViewModel(
                        settingsRepository = container.settingsRepository,
                        batteryMonitor = container.batteryMonitor,
                        orientationMonitor = container.orientationMonitor
                    )
                }
            )
            MainScreen(
                viewModel = viewModel,
                onOpenStandBy = { navController.navigate(Routes.StandBy) },
                onOpenSettings = { navController.navigate(Routes.Settings) }
            )
        }

        composable(Routes.StandBy) {
            val viewModel: StandByViewModel = viewModel(
                factory = Factory {
                    StandByViewModel(
                        settingsRepository = container.settingsRepository,
                        batteryMonitor = container.batteryMonitor,
                        timeProvider = container.timeProvider,
                        liveActivityProvider = container.liveActivityProvider
                    )
                }
            )
            StandByScreen(
                viewModel = viewModel,
                onExit = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Settings) {
            val viewModel: SettingsViewModel = viewModel(
                factory = Factory {
                    SettingsViewModel(settingsRepository = container.settingsRepository)
                }
            )
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
