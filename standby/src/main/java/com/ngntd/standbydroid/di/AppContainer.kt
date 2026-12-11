package com.ngntd.standbydroid.di

import android.content.Context
import com.ngntd.standbydroid.BuildConfig
import com.ngntd.standbydroid.core.battery.AndroidBatteryMonitor
import com.ngntd.standbydroid.core.battery.BatteryMonitor
import com.ngntd.standbydroid.core.orientation.AndroidOrientationMonitor
import com.ngntd.standbydroid.core.orientation.OrientationMonitor
import com.ngntd.standbydroid.core.time.SystemTimeProvider
import com.ngntd.standbydroid.core.time.TimeProvider
import com.ngntd.standbydroid.data.settings.SettingsDataStore
import com.ngntd.standbydroid.domain.repository.SettingsRepository
import com.ngntd.standbydroid.presentation.liveactivity.EmptyStandByLiveActivityProvider
import com.ngntd.standbydroid.presentation.liveactivity.LiveActivityCoreProviderLoader
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val liveActivityCoreProviderLoader = LiveActivityCoreProviderLoader()

    val settingsRepository: SettingsRepository = SettingsDataStore(appContext)
    val batteryMonitor: BatteryMonitor = AndroidBatteryMonitor(appContext)
    val orientationMonitor: OrientationMonitor = AndroidOrientationMonitor(appContext)
    val timeProvider: TimeProvider = SystemTimeProvider()
    val liveActivityProvider: StandByLiveActivityProvider = createStandByLiveActivityProvider()

    private fun createStandByLiveActivityProvider(): StandByLiveActivityProvider {
        liveActivityCoreProviderLoader.createProviderOrNull(appScope)?.let { provider ->
            return provider
        }

        if (BuildConfig.DEBUG) {
            createDebugLiveActivityProviderOrNull()?.let { provider ->
                return provider
            }
        }

        return EmptyStandByLiveActivityProvider()
    }

    private fun createDebugLiveActivityProviderOrNull(): StandByLiveActivityProvider? {
        return runCatching {
            Class.forName(DEBUG_PROVIDER_CLASS_NAME)
                .getDeclaredConstructor()
                .newInstance() as StandByLiveActivityProvider
        }.getOrNull()
    }

    private companion object {
        const val DEBUG_PROVIDER_CLASS_NAME =
            "com.ngntd.standbydroid.presentation.liveactivity.DebugStandByLiveActivityProvider"
    }
}
