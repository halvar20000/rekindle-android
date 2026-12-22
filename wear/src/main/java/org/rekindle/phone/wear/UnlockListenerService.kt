// SPDX-FileCopyrightText: 2026 Rekindle OS
// SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only
package org.rekindle.phone.wear

import android.app.KeyguardManager
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import java.util.concurrent.TimeUnit

/**
 * Anfrage vom Handy: „Darf der Mac entsperren?“ Ja nur, wenn die Uhr eine Displaysperre hat und gerade entsperrt
 * ist. Galaxy Watches sperren sich, sobald man sie abnimmt, also heißt das: am Handgelenk und vom Besitzer entsperrt.
 */
class UnlockListenerService : WearableListenerService() {
    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != PATH_REQUEST) return
        val nonce = String(event.data, Charsets.UTF_8)
        val keyguard = getSystemService(KeyguardManager::class.java)
        val ok = keyguard.isDeviceSecure && !keyguard.isDeviceLocked
        val reply = (if (ok) "ok|" else "no|") + nonce
        try {
            Tasks.await(
                Wearable.getMessageClient(this).sendMessage(event.sourceNodeId, PATH_REPLY, reply.toByteArray(Charsets.UTF_8)),
                3, TimeUnit.SECONDS
            )
        } catch (_: Exception) {
            return
        }
        if (ok) {
            getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(applicationContext, R.string.unlocked_toast, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val PATH_REQUEST = "/rekindle/unlock"
        const val PATH_REPLY = "/rekindle/unlock/reply"
    }
}
