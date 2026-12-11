package com.ngntd.standbydroid

import android.content.Context
import android.content.Intent

object StandByEntry {
    fun createIntent(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }
}
