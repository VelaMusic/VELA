package com.vela.app.utils.messaging

import android.Manifest
import android.graphics.BitmapFactory
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.vela.app.MainActivity
import com.vela.app.R
import com.vela.app.constants.FcmTokenKey
import com.vela.app.utils.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Firebase Cloud Messaging — GMS flavor only (same pattern as RemoteConfigManager).
 *
 * Receives push notifications sent from the Firebase console (Cloud Messaging >
 * Send your first message). Two paths deliver a notification:
 * - Data messages (and notification messages while the app is in the foreground)
 *   arrive here in [onMessageReceived] and are shown through the "vela" channel
 *   with the clean white mascot silhouette as the small icon and the full-colour
 *   orange (L1) mascot as the large icon; tapping opens the app.
 * - Notification messages while the app is in the background are displayed by
 *   the Firebase SDK itself, using the manifest defaults
 *   (default_notification_icon / default_notification_channel_id /
 *   default_notification_color).
 *
 * The device token is fetched once at startup ([refreshToken], called from
 * App.onCreate) and stored in DataStore; it is shown in Settings > About with
 * copy, so it can be pasted into the Firebase console to send a test push.
 */
class VelaMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.i("FCM token refreshed")
        saveToken(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val notification = message.notification
        val title = notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: return
        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        ensureChannel(this)
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        // Unique id per message so one push never overwrites another.
        val notificationId = System.currentTimeMillis().toInt()
        val pending = PendingIntent.getActivity(
            this, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_mascot)
            .setLargeIcon(
                BitmapFactory.decodeResource(
                    resources,
                    R.drawable.ic_notification_mascot_large,
                ),
            )
            .setColor(ContextCompat.getColor(this, R.color.fcm_notification_color))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(this).notify(notificationId, notification)
        } else {
            Timber.w("FCM notification dropped — POST_NOTIFICATIONS not granted")
        }
    }

    companion object {
        const val CHANNEL_ID = "vela"

        /** Create the general Vela notification channel (idempotent). */
        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.fcm_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.fcm_channel_desc)
            }
            nm.createNotificationChannel(channel)
        }

        /** Fetch the current FCM token and persist it for Settings > About. */
        fun refreshToken(context: Context) {
            try {
                FirebaseMessaging.getInstance().token
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            saveToken(context.applicationContext, task.result)
                        } else {
                            Timber.w(task.exception, "FCM token fetch failed")
                        }
                    }
            } catch (t: Throwable) {
                // A broken/missing Firebase setup must never take the app down.
                Timber.w(t, "VelaMessagingService.refreshToken failed")
            }
        }

        private fun saveToken(context: Context, token: String) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    context.dataStore.edit { settings ->
                        settings[FcmTokenKey] = token
                    }
                } catch (t: Throwable) {
                    Timber.w(t, "Failed to persist FCM token")
                }
            }
        }
    }
}
