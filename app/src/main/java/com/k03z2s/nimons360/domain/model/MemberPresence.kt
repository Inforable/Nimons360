package com.k03z2s.nimons360.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MemberPresence(
    val userId: Int,
    val fullName: String,
    val email: String,
    val latitude: Double,
    val longitude: Double,
    val rotation: Float = 0f,
    val batteryLevel: Int = 0,
    val isCharging: Boolean = false,
    val internetStatus: String = "wifi" // "wifi" or "mobile"
) : Parcelable
