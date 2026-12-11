package com.ngntd.standbydroid.core.time

import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow

interface TimeProvider {
    fun observeTime(): Flow<LocalDateTime>
}
