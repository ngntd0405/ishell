package com.ngntd.standbydroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ngntd.standbydroid.di.AppContainer
import com.ngntd.standbydroid.presentation.StandByApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as? StandByDroidApplication)?.appContainer
            ?: AppContainer(applicationContext)
        setContent {
            StandByApp(container = container)
        }
    }
}
