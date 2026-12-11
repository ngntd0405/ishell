package com.ngntd.standbydroid.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.ngntd.standbydroid.di.AppContainer
import com.ngntd.standbydroid.presentation.navigation.StandByNavGraph
import com.ngntd.standbydroid.presentation.theme.StandByDroidTheme

@Composable
fun StandByApp(container: AppContainer) {
    val navController = rememberNavController()
    StandByDroidTheme {
        StandByNavGraph(
            navController = navController,
            container = container
        )
    }
}
