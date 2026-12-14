/*
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.rekindleunlock

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import org.kde.kdeconnect_tp.R

/** Durchsichtiges Fenster, das nur den Fingerabdruck-Dialog zeigt („Mac entsperren?“). */
class UnlockActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) setShowWhenLocked(true)

        val deviceId = intent.getStringExtra(EXTRA_DEVICE)
        val nonce = intent.getStringExtra(EXTRA_NONCE)
        val request = if (deviceId != null && nonce != null) UnlockRequests.get(deviceId, nonce) else null
        if (request == null) {
            finish()
            return
        }

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                UnlockRequests.answer(applicationContext, deviceId!!, nonce!!, true)
                finish()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode == BiometricPrompt.ERROR_USER_CANCELED || errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    UnlockRequests.answer(applicationContext, deviceId!!, nonce!!, false)
                }
                finish()
            }
        }
        // Android 9/10 erlaubt „stark + Gerätesperre“ nicht zusammen, dort „schwach + Gerätesperre“.
        val authenticators = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        } else {
            BIOMETRIC_WEAK or DEVICE_CREDENTIAL
        }
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.rekindle_unlock_prompt_title))
            .setSubtitle(request.connection.deviceName)
            .setAllowedAuthenticators(authenticators)
            .build()
        BiometricPrompt(this, ContextCompat.getMainExecutor(this), callback).authenticate(info)
    }

    companion object {
        const val EXTRA_DEVICE = "device"
        const val EXTRA_NONCE = "nonce"
    }
}
