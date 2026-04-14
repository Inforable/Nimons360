package com.k03z2s.nimons360.domain.model

data class LocationState (
    val latitude: Double,
    val longitude: Double,
    val bearing: Float = 0f,
    val accuracy: Float = 0f
)
