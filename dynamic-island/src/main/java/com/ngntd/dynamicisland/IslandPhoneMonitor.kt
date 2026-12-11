@file:Suppress("DEPRECATION")

package com.ngntd.dynamicisland

import android.content.Context
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager

internal class IslandPhoneMonitor(
    private val context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android(),
    private val now: () -> Long = System::currentTimeMillis
) : IslandMonitor {
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    private var telephonyCallback: TelephonyCallback? = null
    private var phoneStateListener: PhoneStateListener? = null

    override fun start() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val callback = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                    override fun onCallStateChanged(state: Int) {
                        handleCallState(state)
                    }
                }
                telephonyCallback = callback
                telephonyManager.registerTelephonyCallback(context.mainExecutor, callback)
            } else {
                val listener = object : PhoneStateListener() {
                    @Deprecated("Deprecated in Java")
                    override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                        handleCallState(state)
                    }
                }
                phoneStateListener = listener
                telephonyManager.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
            }
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Telephony error", e)
        }
    }

    override fun stop() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                telephonyCallback?.let { telephonyManager.unregisterTelephonyCallback(it) }
            } else {
                telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
            }
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Telephony monitor stop failed: ${e.message}", e)
        } finally {
            telephonyCallback = null
            phoneStateListener = null
        }
    }

    private fun handleCallState(state: Int) {
        when (val event = IslandPhoneCallStateMapper.toEvent(state, now())) {
            is IslandEvent.OnCallOngoing -> {
                monitorContext.logger.debug("DI_TELEPHONY", "Offhook (Active)")
                monitorContext.dispatchEvent(event)
            }
            IslandEvent.OnCallEnded -> {
                monitorContext.logger.debug("DI_TELEPHONY", "Idle (End)")
                monitorContext.dispatchEvent(event)
            }
            else -> Unit
        }
    }
}
