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

// Manager untuk WebSocket connection
class WebSocketManager (private val listener: WebSocketEventListener) {
    companion object {
        private const val TAG = "WebSocketManager"
        private const val WS_URL = "wss://mad.labpro.hmif.dev/ws/live"
        private const val SEND_INTERVAL_MS = 1000L
        
        // Retry configuration dengan exponential backoff
        private const val MAX_RETRY_ATTEMPTS = 5
        private const val INITIAL_RETRY_DELAY_MS = 1000L    // 1 second
        private const val MAX_RETRY_DELAY_MS = 30000L        // 30 seconds
    }

    // Interface untuk listen WebSocket events (connect, disconnect, messages, errors)
    interface WebSocketEventListener {
        fun onConnected()
        fun onMemberPresenceUpdated(payload: MemberPresencePayload)
        fun onDisconnected(reason: String)
        fun onError(error: String)
        fun getCurrentPresencePayload(): PresencePayload?
    }

    private val client = OkHttpClient.Builder().readTimeout(0, TimeUnit.MILLISECONDS).build()
    private val gson = Gson()
    
    // WebSocket instance dan schedulers
    private var webSocket: WebSocket? = null
    private var scheduler: ScheduledExecutorService? = null         // Timer untuk presence updates
    private var retryScheduler: ScheduledExecutorService? = null    // Timer untuk retry reconnection
    
    // Connection state tracking
    private var isConnected = false
    private var retryCount = 0
    private var lastToken: String? = null

    // Menghubungkan ke WebSocket server dengan auth token
    fun connect(token: String) {
        if (isConnected) return  // Prevent duplicate connections

        lastToken = token
        
        // Build WebSocket request dengan authorization header
        val request = Request.Builder()
            .url(WS_URL)
            .addHeader("Authorization", "Bearer $token")
            .build()

        // Create WebSocket dengan custom listener
        webSocket = client.newWebSocket(request, object: WebSocketListener() {
            
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected")
                isConnected = true
                retryCount = 0 
                cancelRetry()
                listener.onConnected()
                startPresenceTimer()  // Start sending location updates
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
                
                // Attempt auto-reconnection
                if (retryCount < MAX_RETRY_ATTEMPTS) {
                    scheduleRetry()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}", t)
                isConnected = false
                stopPresenceTimer()
                listener.onError(t.message ?: "Unknown error")
                
                // Attempt auto-reconnection
                if (retryCount < MAX_RETRY_ATTEMPTS) {
                    scheduleRetry()
                } else {
                    Log.e(TAG, "Max retry attempts ($MAX_RETRY_ATTEMPTS) reached, stopping reconnection")
                }
            }
        })
    }

    // Memutus WebSocket connection
    fun disconnect() {
        stopPresenceTimer()
        cancelRetry() 
        webSocket?.close(1000, "User left")
        webSocket = null
        isConnected = false
        lastToken = null
        retryCount = 0
    }

    // Memulai timer untuk mengirim location update setiap SEND_INTERVAL_MS
    private fun startPresenceTimer() {
        stopPresenceTimer()
        scheduler = Executors.newSingleThreadScheduledExecutor()
        scheduler?.scheduleWithFixedDelay({
            sendPresenceUpdate()
        }, 0, SEND_INTERVAL_MS, TimeUnit.MILLISECONDS)
    }

    // Menghentikan presence timer
    private fun stopPresenceTimer() {
        scheduler?.shutdown()
        scheduler = null
    }

    // Schedule retry connection dengan exponential backoff
    // Delay: 1s -> 2s -> 4s -> 8s -> 16s (max 30s)
    private fun scheduleRetry() {
        cancelRetry()
        
        // Calculate exponential backoff: 2^retryCount * INITIAL_RETRY_DELAY_MS
        val delayMs = INITIAL_RETRY_DELAY_MS * (1 shl retryCount)
        val cappedDelayMs = delayMs.coerceAtMost(MAX_RETRY_DELAY_MS)
        
        retryCount++
        Log.d(TAG, "Scheduling WebSocket reconnection attempt $retryCount/$MAX_RETRY_ATTEMPTS after ${cappedDelayMs}ms")
        
        retryScheduler = Executors.newSingleThreadScheduledExecutor()
        retryScheduler?.schedule({
            val token = lastToken
            if (token != null && !isConnected) {
                Log.d(TAG, "Attempting WebSocket reconnection (attempt $retryCount)")
                connect(token)
            }
        }, cappedDelayMs, TimeUnit.MILLISECONDS)
    }

    // Membatalkan pending retry attempts
    private fun cancelRetry() {
        retryScheduler?.shutdown()
        retryScheduler = null
    }

    // Mengirim location update (presence) ke server setiap detik
    private fun sendPresenceUpdate() {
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

    // Mengirim ping ke server untuk keep-alive
    fun sendPing() {
        val message = WsClientMessage(
            type = WsMessageType.PING,
            payload = emptyMap<String,Any>(),
            timestamp = Instant.now().toString()
        )
        webSocket?.send(gson.toJson(message))
    }

    // Mendapatkan status koneksi WebSocket
    fun getConnectionStatus(): Boolean = isConnected

    // Parse dan dispatch server messages ke listener
    private fun handleMessage(text: String) {
        try {
            val json = gson.fromJson(text, JsonObject::class.java)
            val type = json.get("type")?.asString ?: return

            when (type) {
                // Server ping pong for keep-alive
                WsMessageType.PONG -> {
                    Log.d(TAG, "Received pong")
                }
                
                // Member location update dari server
                WsMessageType.MEMBER_PRESENCE_UPDATED -> {
                    val payload = gson.fromJson(
                        json.getAsJsonObject("payload"),
                        MemberPresencePayload::class.java
                    )
                    listener.onMemberPresenceUpdated(payload)
                }
                
                // Server error response
                "error" -> {
                    val errorMessage = json.get("message")?.asString ?: "Unknown error"
                    val errorCode = json.get("code")?.asString ?: ""
                    Log.e(TAG, "Server error [$errorCode]: $errorMessage")
                    listener.onError(errorMessage)
                }
                
                // Unknown message type
                else -> {
                    Log.d(TAG, "Unknown message type: $type")
                }
            }
        } catch(e: Exception) {
            Log.e(TAG, "Failed to parse message: $text", e)
        }
    }
}