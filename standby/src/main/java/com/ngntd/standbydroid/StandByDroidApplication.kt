package com.ngntd.standbydroid

import android.app.Application
import com.ngntd.standbydroid.di.AppContainer

class StandByDroidApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
