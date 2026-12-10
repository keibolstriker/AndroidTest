package com.example.iberia.data.repository

import javax.inject.Inject

class SystemTimeSource @Inject constructor() : TimeSource {
    override fun elapsedRealtimeMillis(): Long = System.nanoTime() / 1_000_000L
}
