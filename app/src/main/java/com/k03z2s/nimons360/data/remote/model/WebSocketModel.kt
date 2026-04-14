package com.k03z2s.nimons360.data.remote.model

// Client to Server

data class WsClientMessage(
    val type: String,
    val payload: Any,
    val timestamp: String
)

data class PresencePayload(
    val name: String,
    val langitude: Double,
    val longitude: Double,
    val rotation: Float,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val metadata: Map<String, Any> = emptyMap()
)

class PingPayload

// Server to Client

data class WsServerMessage(
    val type: String,
    val payload: Any,
    val timestamp: String
)

data class MemberPresencePayload(
    val userId: Int,
    val email: String,
    val fullName: String,
    val langitude: Double,
    val longitude: Double,
    val rotation: Float,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val metadata: Map<String, Any> = emptyMap()
)

// Constants

object WsMessageType {
    // Client to server
    const val PING = "ping"
    const val UPDATE_PRESENCE = "update_presence"

    // Server to client
    const val PONG = "pong"
    const val MEMBER_PRESENCE_UPDATED = "member_presence_updated"
}

object InternetStatus {
    const val WIFI = "wifi"
    const val MOBILE = "mobile"
}