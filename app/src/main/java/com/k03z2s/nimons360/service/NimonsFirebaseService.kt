package com.k03z2s.nimons360.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class NimonsFirebaseService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "NimonsFirebaseService"
    }

    // TODO (Anggota B — task #8): cek isLoggedIn(), lalu subscribeToken(newToken)
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed: $token")
    }

    // TODO (Anggota C): tampilkan notifikasi saat app foreground
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "FCM message received: ${message.notification?.body}")
    }
}
