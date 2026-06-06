package com.k03z2s.nimons360.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.k03z2s.nimons360.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class PinDownloadService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO + Job())

    companion object {
        const val EXTRA_PIN_NAME = "pin_name"
        const val NOTIF_CHANNEL_ID = "pin_download_channel"
        const val NOTIF_ID = 2002
        const val BASE_URL = "https://mad.labpro.hmif.dev/assets/pin/"
        const val PREFS_NAME = "PinPrefs"
        const val PREFS_KEY_PATH = "custom_pin_path"
        const val PREFS_KEY_NAME = "custom_pin_name"

        fun start(context: Context, pinName: String) {
            val intent = Intent(context, PinDownloadService::class.java).apply {
                putExtra(EXTRA_PIN_NAME, pinName)
            }
            context.startForegroundService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pinName = intent?.getStringExtra(EXTRA_PIN_NAME) ?: run {
            stopSelf()
            return START_NOT_STICKY
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID,
                buildNotification(pinName, progress = 0, isIndeterminate = true),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIF_ID, buildNotification(pinName, progress = 0, isIndeterminate = true))
        }

        scope.launch {
            downloadPin(pinName)
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private suspend fun downloadPin(pinName: String) {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        try {
            val url = URL("$BASE_URL$pinName.png")
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val totalBytes = connection.contentLength.toLong()
            val outFile = File(filesDir, "pin_$pinName.png")

            withContext(Dispatchers.IO) {
                connection.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(4096)
                        var downloaded = 0L
                        var bytes: Int
                        var lastUpdateTime = 0L

                        while (input.read(buffer).also { bytes = it } != -1) {
                            output.write(buffer, 0, bytes)
                            downloaded += bytes
                            val progress = if (totalBytes > 0) {
                                ((downloaded * 100) / totalBytes).toInt()
                            } else 0

                            val currentTime = System.currentTimeMillis()
                            if (currentTime - lastUpdateTime > 500) {
                                nm.notify(NOTIF_ID, buildNotification(pinName, progress, isIndeterminate = totalBytes <= 0))
                                lastUpdateTime = currentTime
                            }
                        }
                    }
                }
            }

            getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(PREFS_KEY_PATH, outFile.absolutePath)
                .putString(PREFS_KEY_NAME, pinName)
                .apply()

            nm.notify(
                NOTIF_ID + 1,
                buildFinishNotification(pinName, success = true)
            )

        } catch (e: Exception) {
            nm.notify(
                NOTIF_ID + 1,
                buildFinishNotification(pinName, success = false)
            )
        }
    }

    private fun buildNotification(pinName: String, progress: Int, isIndeterminate: Boolean) = 
        NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location_pin)
            .setContentTitle("Mengunduh pin \"$pinName\"")
            .setContentText("$progress%")
            .setProgress(100, progress, isIndeterminate)
            .setOngoing(true)
            .setSilent(true)
            .build()

    private fun buildFinishNotification(pinName: String, success: Boolean) =
        NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location_pin)
            .setContentTitle(if (success) "Pin \"$pinName\" berhasil diunduh" else "Gagal mengunduh pin \"$pinName\"")
            .setContentText(if (success) "Buka Map untuk melihat pin barumu." else "Cek koneksi internet dan coba lagi.")
            .setAutoCancel(true)
            .build()

    private fun createNotificationChannel() {
        val channel = NotificationChannel(NOTIF_CHANNEL_ID, "Unduh Pin Kustom", NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Notifikasi progress unduh custom map pin" }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }
}
