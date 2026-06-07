package com.k03z2s.nimons360.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.utils.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NimonsFirebaseService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "NimonsFirebaseService"
    }

    // Dipanggil saat FCM me-refresh token. Re-subscribe ke server jika user login.
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed")

        val tokenManager = TokenManager(this)
        if (!tokenManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, skip re-subscribe")
            return
        }

        if (!RetrofitClient.isInitialized()) {
            RetrofitClient.initialize(this)
        }
        val notificationRepository = ServiceLocator.getNotificationRepository(this)
        CoroutineScope(Dispatchers.IO).launch {
            notificationRepository.subscribeToken(token).onFailure {
                Log.w(TAG, "Re-subscribe on new token failed: ${it.message}")
            }
        }
    }

    // TODO (Anggota C): tampilkan notifikasi saat app foreground
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "FCM message received: ${message.notification?.body}")

        // Respect the user's local "Notification Preferences" toggle. Server-side unsubscribe
        // is best-effort, so guard here too to guarantee no notification slips through.
        if (!TokenManager(this).isNotificationsEnabled()) {
            Log.d(TAG, "Notifications disabled by user, suppressing message")
            return
        }

        val title = message.notification?.title ?: message.data["title"] ?: "Nimons360"
        val body = message.notification?.body ?: message.data["body"] ?: return

        val nm = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "nimons_fcm_channel"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Nimons Notifications",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Notifikasi dari Nimons360" }
            nm.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(com.k03z2s.nimons360.R.drawable.ic_message)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .build()

        nm.notify(System.currentTimeMillis().toInt(), notification)
    }
}
