/*
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.rekindleunlock

import android.content.Context
import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Fragt die Rekindle-App auf der Galaxy Watch (Wear OS Data Layer). Die Uhr sagt nur „ja“,
 * wenn sie am Handgelenk getragen wird und entsperrt ist. Nur blockierend von Hintergrund-Threads aufrufen.
 */
object WatchBridge {
    private const val TAG = "RekindleWatch"
    const val CAPABILITY = "rekindle_unlock"
    const val PATH_REQUEST = "/rekindle/unlock"
    const val PATH_REPLY = "/rekindle/unlock/reply"

    // Alle verbundenen Uhren fragen (nicht nur per Fähigkeit gefundene): eine Uhr ohne Rekindle-App antwortet
    // einfach nicht. Die Fähigkeit allein hat auf der Galaxy Watch nicht zuverlässig gemeldet.
    private fun watches(context: Context): Set<Node> = try {
        val byCapability = try {
            Tasks.await(
                Wearable.getCapabilityClient(context).getCapability(CAPABILITY, CapabilityClient.FILTER_REACHABLE),
                2, TimeUnit.SECONDS
            ).nodes
        } catch (_: Exception) {
            emptySet()
        }
        byCapability + Tasks.await(Wearable.getNodeClient(context).connectedNodes, 2, TimeUnit.SECONDS)
            .filter { it.isNearby }
    } catch (e: Exception) {
        // Keine Uhr, keine Google-Play-Dienste oder Zeitüberschreitung
        emptySet()
    }

    fun hasWatch(context: Context): Boolean = watches(context).isNotEmpty()

    fun askWatch(context: Context, nonce: String): Boolean {
        val nodes = watches(context)
        if (nodes.isEmpty()) return false
        val client = Wearable.getMessageClient(context)
        val ok = AtomicBoolean(false)
        val answered = AtomicInteger(0)
        val done = CountDownLatch(1)
        val listener = MessageClient.OnMessageReceivedListener { event ->
            if (event.path != PATH_REPLY) return@OnMessageReceivedListener
            val reply = String(event.data, Charsets.UTF_8)
            when (reply) {
                "ok|$nonce" -> { ok.set(true); done.countDown() }
                "no|$nonce" -> if (answered.incrementAndGet() >= nodes.size) done.countDown()
                else -> Unit
            }
        }
        return try {
            Tasks.await(client.addListener(listener), 2, TimeUnit.SECONDS)
            for (node in nodes) client.sendMessage(node.id, PATH_REQUEST, nonce.toByteArray(Charsets.UTF_8))
            done.await(4, TimeUnit.SECONDS)
            ok.get()
        } catch (e: Exception) {
            Log.i(TAG, "Uhr nicht erreichbar: ${e.message}")
            false
        } finally {
            client.removeListener(listener)
        }
    }
}
