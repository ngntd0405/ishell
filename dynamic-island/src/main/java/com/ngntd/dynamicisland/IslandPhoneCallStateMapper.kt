package com.ngntd.dynamicisland

import android.telephony.TelephonyManager

internal object IslandPhoneCallStateMapper {
    const val CALL_STATE_IDLE = TelephonyManager.CALL_STATE_IDLE
    const val CALL_STATE_RINGING = TelephonyManager.CALL_STATE_RINGING
    const val CALL_STATE_OFFHOOK = TelephonyManager.CALL_STATE_OFFHOOK

    fun toEvent(state: Int, nowMs: Long): IslandEvent? {
        return when (state) {
            CALL_STATE_OFFHOOK -> IslandEvent.OnCallOngoing(nowMs)
            CALL_STATE_IDLE -> IslandEvent.OnCallEnded
            else -> null
        }
    }
}
