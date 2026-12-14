// SPDX-FileCopyrightText: 2026 Rekindle OS
// SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only
package org.rekindle.phone.wear

import android.app.Activity
import android.app.KeyguardManager
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.ScrollView
import android.widget.TextView

/** Einfache Infoseite auf der Uhr: ist alles bereit? */
class StatusActivity : Activity() {
    private lateinit var text: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (resources.displayMetrics.widthPixels * 0.15).toInt()
        text = TextView(this).apply {
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setPadding(pad, pad, pad, pad)
        }
        setContentView(ScrollView(this).apply { isFillViewport = true; addView(text) })
    }

    override fun onResume() {
        super.onResume()
        val secure = getSystemService(KeyguardManager::class.java).isDeviceSecure
        text.setText(if (secure) R.string.status_ready else R.string.status_no_lock)
    }
}
