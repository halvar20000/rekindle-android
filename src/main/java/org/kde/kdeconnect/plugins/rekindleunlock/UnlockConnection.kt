/*
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.rekindleunlock

import android.content.Context
import android.util.Base64
import android.util.Log
import org.json.JSONObject
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.helpers.security.RsaHelper
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.security.SecureRandom
import java.security.Signature
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager
import kotlin.concurrent.thread

/** Verbindung zu rekindle-unlockd auf dem Mac (JSON-Zeilen über TLS, Mac-Zertifikat aus der Kopplung). */
class UnlockConnection(private val context: Context, val device: Device) {
    @Volatile private var running = false
    @Volatile private var socket: SSLSocket? = null
    private var writer: OutputStreamWriter? = null
    var macId: String = ""
        private set

    val deviceId: String get() = device.deviceId
    val deviceName: String get() = device.name

    fun start() {
        running = true
        thread(name = "RekindleUnlock-${device.deviceId}", isDaemon = true) {
            var delayMs = 5_000L
            while (running) {
                try {
                    if (runOnce()) delayMs = 5_000L
                } catch (e: Exception) {
                    Log.i(TAG, "Verbindung zum Mac nicht möglich: ${e.javaClass.simpleName} ${e.message}")
                }
                closeSocket()
                if (!running) break
                try { Thread.sleep(delayMs) } catch (_: InterruptedException) { break }
                delayMs = (delayMs * 2).coerceAtMost(300_000L)
            }
        }
    }

    fun stop() {
        running = false
        closeSocket()
    }

    private fun closeSocket() {
        try { socket?.close() } catch (_: Exception) {}
        socket = null
        writer = null
    }

    /** true, wenn die Verbindung stand (dann schnell neu versuchen). */
    private fun runOnce(): Boolean {
        val address = device.lanAddress ?: return false
        val pinned = device.certificate.encoded
        val trust = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) =
                throw CertificateException("nicht vorgesehen")
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                if (chain.isNullOrEmpty() || !chain[0].encoded.contentEquals(pinned)) {
                    throw CertificateException("Zertifikat passt nicht zur Kopplung")
                }
            }
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        }
        val tls = SSLContext.getInstance("TLS")
        tls.init(null, arrayOf(trust), SecureRandom())
        val s = tls.socketFactory.createSocket() as SSLSocket
        socket = s
        s.connect(InetSocketAddress(address, PORT), 5_000)
        s.soTimeout = 40_000
        s.startHandshake()
        val reader = BufferedReader(InputStreamReader(s.inputStream, Charsets.UTF_8))
        writer = OutputStreamWriter(s.outputStream, Charsets.UTF_8)

        send(JSONObject().put("t", "hello").put("v", 1)
            .put("id", DeviceHelper.getDeviceId(context))
            .put("watch", WatchBridge.hasWatch(context)))
        val hello = JSONObject(reader.readLine() ?: return false)
        macId = hello.optString("id")
        if (hello.optString("t") != "hello" || macId != device.deviceId) {
            Log.w(TAG, "Unerwartete Antwort vom Mac")
            return false
        }
        val challenge = hello.getString("challenge")
        send(JSONObject().put("t", "proof").put("sig", sign(context, "$PROTO|hello|$macId|$challenge")))
        Log.i(TAG, "Mit ${device.name} zum Entsperren verbunden")

        while (running) {
            val line = try {
                reader.readLine()
            } catch (_: SocketTimeoutException) {
                send(JSONObject().put("t", "ping"))
                continue
            } ?: break
            val msg = JSONObject(line)
            when (msg.optString("t")) {
                "unlock" -> UnlockRequests.onRequest(context, this, msg.getString("nonce"))
            }
        }
        return true
    }

    @Synchronized
    private fun send(obj: JSONObject) {
        val w = writer ?: return
        w.write(obj.toString())
        w.write("\n")
        w.flush()
    }

    /** Antwort auf eine Anfrage; by = "watch" oder "phone". Läuft auf einem eigenen Thread (kein Netz im UI-Thread). */
    fun sendResult(nonce: String, ok: Boolean, by: String) {
        thread {
            try {
                send(JSONObject().put("t", "result").put("nonce", nonce).put("ok", ok).put("by", by)
                    .put("sig", sign(context, "$PROTO|$macId|$nonce|$by")))
            } catch (e: Exception) {
                Log.w(TAG, "Antwort an den Mac fehlgeschlagen", e)
            }
        }
    }

    companion object {
        private const val TAG = "RekindleUnlock"
        const val PORT = 1765
        const val PROTO = "rekindle-unlock-v1"

        /** Unterschrift mit dem KDE-Connect-Schlüssel dieses Handys (der Mac kennt das Zertifikat aus der Kopplung). */
        fun sign(context: Context, text: String): String {
            val key = RsaHelper.getPrivateKey(context)
            val algorithm = if (key.algorithm.equals("RSA", ignoreCase = true)) "SHA256withRSA" else "SHA256withECDSA"
            val sig = Signature.getInstance(algorithm)
            sig.initSign(key)
            sig.update(text.toByteArray(Charsets.UTF_8))
            return Base64.encodeToString(sig.sign(), Base64.NO_WRAP)
        }
    }
}
