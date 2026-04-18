package com.k03z2s.nimons360.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.k03z2s.nimons360.data.remote.model.MemberPresencePayload
import com.k03z2s.nimons360.data.remote.model.PresencePayload
import com.k03z2s.nimons360.data.remote.model.WsClientMessage
import com.k03z2s.nimons360.data.remote.model.WsMessageType
import okhttp3.*
import okhttp3.WebSocketListener
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit


class WebSocketManager (private val listener: WebSocketEventListener) {
    companion object{
        private const val TAG = "WebSocketManager"
        private const val WS_URL = "wss://mad.labpro.hmif.dev/ws/live"
        private const val SEND_INTERVAL_MS = 1000L
    }

    interface WebSocketEventListener{
        fun onConnected()
        fun onMemberPresenceUpdated(payload: MemberPresencePayload)
        fun onDisconnected(reason: String)
        fun onError(error: String)
        fun getCurrentPresencePayload(): PresencePayload?
    }

    private val client = OkHttpClient.Builder().readTimeout(0, TimeUnit.MILLISECONDS).build()

    private val gson = Gson()
    private var webSocket: WebSocket? = null
    private var scheduler: ScheduledExecutorService? = null
    private var isConnected = false

    fun connect(token: String){
        if (isConnected) return

        val request = Request.Builder().url(WS_URL).addHeader("Authorization", "Bearer $token").build()

        webSocket = client.newWebSocket(request, object: WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected")
                isConnected = true
                listener.onConnected()
                startPresenceTimer()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String){
                Log.d(TAG, "WebSocket closing: $code $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code $reason")
                isConnected = false
                stopPresenceTimer()
                listener.onDisconnected(reason)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure", t)
                isConnected = false
                stopPresenceTimer()
                listener.onError(t.message ?: "Unknown error")
            }
        })
    }

    fun disconnect(){
        stopPresenceTimer()
        webSocket?.close(1000, "User left")
        webSocket = null
        isConnected = false
    }

    private fun startPresenceTimer(){
        stopPresenceTimer()
        scheduler = Executors.newSingleThreadScheduledExecutor()
        scheduler?.scheduleWithFixedDelay({
            sendPresenceUpdate()
        }, 0, SEND_INTERVAL_MS, TimeUnit.MILLISECONDS)
    }

    private fun stopPresenceTimer(){
        scheduler?.shutdown()
        scheduler = null
    }

    // kirim message update_presence ke server
    private fun sendPresenceUpdate(){
        val payload = listener.getCurrentPresencePayload() ?: return

        val message = WsClientMessage(
            type = WsMessageType.UPDATE_PRESENCE,
            payload = payload,
            timestamp = Instant.now().toString()
        )
        val json = gson.toJson(message)
        val success = webSocket?.send(json) ?: false
        if (success) {
            Log.v(TAG, "Sent update_presence")
        } else {
            Log.w(TAG, "Failed to send update_presence")
        }
    }

    fun sendPing() {
        val message = WsClientMessage(
            type = WsMessageType.PING,
            payload = emptyMap<String,Any>(),
            timestamp = Instant.now().toString()
        )
        webSocket?.send(gson.toJson(message))
    }

    fun getConnectionStatus(): Boolean = isConnected

    // Parse message dari server dan dispatch ke listener
    private fun handleMessage(text: String){
        try{
            val json = gson.fromJson(text, JsonObject::class.java)
            val type = json.get("type")?.asString ?: return

            when (type){
                WsMessageType.PONG -> {
                    Log.d(TAG, "Received pong")
                }
                WsMessageType.MEMBER_PRESENCE_UPDATED -> {
                    val payload = gson.fromJson(
                        json.getAsJsonObject("payload"),
                        MemberPresencePayload::class.java
                    )
                    listener.onMemberPresenceUpdated(payload)
                }
                "error" -> {
                    val errorMessage = json.get("message")?.asString ?: "Unknown error"
                    val errorCode = json.get("code")?.asString ?: ""
                    Log.e(TAG, "Server error [$errorCode]: $errorMessage")
                    listener.onError(errorMessage)
                }
                else -> {
                    Log.d(TAG, "Unknown message type: $type")
                }
            }
        } catch(e: Exception){
            Log.e(TAG, "Failed to parse message: $text", e)
        }
    }
}