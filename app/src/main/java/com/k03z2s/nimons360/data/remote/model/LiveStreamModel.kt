package com.k03z2s.nimons360.data.remote.model

// Client to server

data class StartLivestreamPayload(
    val familyId: Int,
    val userId: Int,
    val userName: String
)

data class StopLivestreamPayload(
    val familyId: Int,
    val userId: Int
)

// WebRTC SDP Offer
data class SdpOfferPayload(
    val familyId: Int,
    val fromUserId: Int,
    val toUserId: Int,
    val sdp: String
)

// WebRTC SDP Answer
data class SdpAnswerPayload(
    val familyId: Int,
    val fromUserId: Int,
    val toUserId: Int,
    val sdp: String
)

// ICE Candidate
data class IceCandidatePayload(
    val familyId: Int,
    val fromUserId: Int,
    val toUserId: Int,
    val candidate: String,
    val sdpMid: String,
    val sdpMLineIndex: Int
)

// Server to Client

// Notif start livestream
data class LivestreamStartedPayload(
    val familyId: Int,
    val userId: Int,
    val userName: String
)

// Notif end livestream
data class LivestreamStoppedPayload(
    val familyId: Int,
    val userId: Int
)

// Constants

object LivestreamMessageType {
    // Client to server
    const val START_LIVESTREAM = "start_livestream"
    const val STOP_LIVESTREAM = "stop_livestream"
    const val SDP_OFFER = "sdp_offer"
    const val SDP_ANSWER = "sdp_answer"
    const val ICE_CANDIDATE = "ice_candidate"

    // Server to client
    const val LIVESTREAM_STARTED = "livestream_started"
    const val LIVESTREAM_STOPPED = "livestream_stopped"
}