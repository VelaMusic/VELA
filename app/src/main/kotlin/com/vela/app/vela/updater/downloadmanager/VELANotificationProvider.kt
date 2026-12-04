package com.vela.app.vela.updater.downloadmanager

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.vela.app.R

@OptIn(UnstableApi::class)
class VELANotificationProvider(
    private val context: Context,
    notificationIdProvider: DefaultMediaNotificationProvider.NotificationIdProvider,
    channelId: String,
    channelNameResourceId: Int,
) : MediaNotification.Provider {

    private val defaultProvider = DefaultMediaNotificationProvider(
        context,
        notificationIdProvider,
        channelId,
        channelNameResourceId
    )

    // Full-colour L1 mascot used as the media notification large icon when the
    // playing track has no album artwork (Media3 otherwise shows no large
    // icon at all). Decoded once and reused across notification updates.
    private var fallbackLargeIcon: Bitmap? = null
    private var fallbackLargeIconTried = false

    private fun largeIconFallback(): Bitmap? {
        if (fallbackLargeIconTried) return fallbackLargeIcon
        fallbackLargeIconTried = true
        fallbackLargeIcon = try {
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.ic_notification_mascot_large,
            )
        } catch (e: Exception) {
            null
        }
        return fallbackLargeIcon
    }

    fun setSmallIcon(iconResId: Int): VELANotificationProvider {
        defaultProvider.setSmallIcon(iconResId)
        return this
    }

    override fun createNotification(
        mediaSession: MediaSession,
        customLayout: ImmutableList<CommandButton>,
        actionFactory: MediaNotification.ActionFactory,
        onNotificationChangedCallback: MediaNotification.Provider.Callback,
    ): MediaNotification {
        val mediaNotification = defaultProvider.createNotification(
            mediaSession,
            customLayout,
            actionFactory,
            onNotificationChangedCallback
        )

        val player = mediaSession.player
        val shouldBeOngoing = player.playWhenReady &&
            player.playbackState != Player.STATE_IDLE &&
            player.playbackState != Player.STATE_ENDED

        val notification = mediaNotification.notification
        // Lock-screen player: neither the channel (VISIBILITY_PRIVATE by
        // default) nor Media3's default provider marks this notification
        // public, so a secure lock screen hides its artwork, title and
        // controls. Marking the notification itself public is what makes it
        // show on the lock screen — and unlike the channel, which Android
        // freezes after first creation, this applies to existing installs
        // on the very next notification update.
        notification.visibility = Notification.VISIBILITY_PUBLIC
        // No album artwork for this track: fall back to the L1 mascot so the
        // media notification still carries a large icon. When artwork does
        // load later, Media3 posts an updated notification with it.
        if (notification.largeIcon == null) {
            largeIconFallback()?.let { notification.largeIcon = it }
        }
        if (shouldBeOngoing) {
            notification.flags = notification.flags or Notification.FLAG_ONGOING_EVENT
        } else {
            notification.flags = notification.flags and Notification.FLAG_ONGOING_EVENT.inv()
        }

        return MediaNotification(mediaNotification.notificationId, notification)
    }

    override fun handleCustomCommand(session: MediaSession, action: String, extras: Bundle): Boolean =
        defaultProvider.handleCustomCommand(session, action, extras)
}
