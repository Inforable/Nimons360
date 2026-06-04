package com.k03z2s.nimons360.data.remote.model

// POST /api/notifications/subscribe
// field name "fcmToken" sesuai kontrak backend (bukan "token")
data class FcmSubscribeRequest(val fcmToken: String)

// POST /api/notifications/send
data class SendNotificationRequest(val familyId: Int, val message: String)

// POST /api/notifications/greeting
// butuh 3 field: familyId, targetUserId, message
data class SendGreetingRequest(
    val familyId: Int,
    val targetUserId: Int,
    val message: String
)

// Response wrappers — backend format: { "data": { ... } }
data class NotifDataResponse<T>(val data: T)

data class SubscribeResponse(val subscribed: Boolean)

data class UnsubscribeResponse(val unsubscribed: Boolean)

data class SendNotifResponse(val sent: Boolean)

// delivered bisa false dengan reason "no_fcm_token" atau "send_failed" — bukan error 4xx
data class GreetingResponse(
    val delivered: Boolean,
    val reason: String? = null
)
