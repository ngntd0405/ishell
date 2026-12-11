package com.ngntd.standbydroid.core.time

import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SystemTimeProvider : TimeProvider {
    override fun observeTime(): Flow<LocalDateTime> = flow {
        while (true) {
            val now = LocalDateTime.now()
            emit(now)
            delay(StandByClockTickPolicy.delayUntilNextMinute(second = now.second, nano = now.nano))
        }
    }
}
