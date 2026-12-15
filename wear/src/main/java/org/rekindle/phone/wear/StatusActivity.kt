// SPDX-FileCopyrightText: 2026 Rekindle OS
// SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only
package org.rekindle.phone.wear

import android.app.Activity
import android.app.KeyguardManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Einfache Infoseite auf der Uhr: ist alles bereit? Rekindle-Farben (Orange auf Schwarz). */
class StatusActivity : Activity() {
    private lateinit var text: TextView
    private lateinit var badge: TextView

    private fun dp(v: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (resources.displayMetrics.widthPixels * 0.14).toInt()
        badge = TextView(this).apply {
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ORANGE)
            }
        }
        val title = TextView(this).apply {
            gravity = Gravity.CENTER
            setText(R.string.app_name)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
            setTextColor(ORANGE_LIGHT)
            setPadding(0, dp(8f), 0, dp(4f))
        }
        text = TextView(this).apply {
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(STONE_LIGHT)
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            addView(badge, LinearLayout.LayoutParams(dp(48f), dp(48f)))
            addView(title)
            addView(text)
        }
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.BLACK)
            addView(column)
        })
    }

    override fun onResume() {
        super.onResume()
        val secure = getSystemService(KeyguardManager::class.java).isDeviceSecure
        badge.text = if (secure) "✓" else "!"
        text.setText(if (secure) R.string.status_ready else R.string.status_no_lock)
    }

    private companion object {
        val ORANGE = Color.parseColor("#EA580C")
        val ORANGE_LIGHT = Color.parseColor("#FB923C")
        val STONE_LIGHT = Color.parseColor("#D6D3D1")
    }
}
