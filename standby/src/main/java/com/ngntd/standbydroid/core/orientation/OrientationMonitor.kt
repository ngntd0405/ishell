package com.ngntd.standbydroid.core.orientation

import kotlinx.coroutines.flow.Flow

interface OrientationMonitor {
    fun observeOrientation(): Flow<OrientationState>
}
