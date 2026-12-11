package com.example.iberia.data.repository

import android.os.SystemClock
import javax.inject.Inject

class SystemTimeSource @Inject constructor() : TimeSource {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
}
