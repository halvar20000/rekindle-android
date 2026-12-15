/*
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.rekindleunlock

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.kde.kdeconnect.helpers.NotificationHelper
import org.kde.kdeconnect_tp.R
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/** Offene Entsperr-Anfragen der Macs: zuerst Uhr fragen, sonst Mitteilung mit Fingerabdruck. */
object UnlockRequests {
    private const val TTL_MS = 30_000L

    class Pending(val connection: UnlockConnection, val nonce: String, val until: Long)

    private val pending = ConcurrentHashMap<String, Pending>()

    fun onRequest(context: Context, connection: UnlockConnection, nonce: String) {
        val id = connection.deviceId
        if (pending[id]?.nonce == nonce) return
        thread(name = "RekindleUnlockRequest") {
            if (WatchBridge.askWatch(context, nonce)) {
                connection.sendResult(nonce, true, "watch")
                return@thread
            }
            pending[id] = Pending(connection, nonce, SystemClock.elapsedRealtime() + TTL_MS)
            showNotification(context, connection, nonce)
            Handler(Looper.getMainLooper()).postDelayed({
                if (pending[id]?.nonce == nonce) {
                    pending.remove(id)
                    NotificationManagerCompat.from(context).cancel(notificationId(id))
                }
            }, TTL_MS)
        }
    }

    fun get(deviceId: String, nonce: String): Pending? =
        pending[deviceId]?.takeIf { it.nonce == nonce && it.until > SystemClock.elapsedRealtime() }

    fun answer(context: Context, deviceId: String, nonce: String, ok: Boolean) {
        val p = get(deviceId, nonce) ?: return
        pending.remove(deviceId)
        NotificationManagerCompat.from(context).cancel(notificationId(deviceId))
        p.connection.sendResult(nonce, ok, "phone")
    }

    private fun notificationId(deviceId: String) = 0x5EC0 + (deviceId.hashCode() and 0xFF)

    private fun showNotification(context: Context, connection: UnlockConnection, nonce: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val intent = Intent(context, UnlockActivity::class.java)
            .putExtra(UnlockActivity.EXTRA_DEVICE, connection.deviceId)
            .putExtra(UnlockActivity.EXTRA_NONCE, nonce)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(
            context, notificationId(connection.deviceId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = context.getString(R.string.rekindle_unlock_notification, connection.deviceName)
        val n = NotificationCompat.Builder(context, NotificationHelper.Channels.HIGHPRIORITY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.rekindle_unlock_title))
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setTimeoutAfter(TTL_MS)
            .setAutoCancel(true)
            // Nicht auf die Uhr spiegeln: dort würde „Entsperren“ nur das Handy öffnen, ohne Fingerabdruck
            .setLocalOnly(true)
            .setContentIntent(pi)
            .addAction(0, context.getString(R.string.rekindle_unlock_action), pi)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId(connection.deviceId), n)
    }
}
