package com.example.iberia.data.repository

interface TimeSource {
    fun elapsedRealtimeMillis(): Long
}
