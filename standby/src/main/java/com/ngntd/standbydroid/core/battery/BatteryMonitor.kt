package com.ngntd.standbydroid.core.battery

import kotlinx.coroutines.flow.Flow

interface BatteryMonitor {
    fun observeBatteryState(): Flow<BatteryState>
}
