/*
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.rekindleunlock

import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin
import org.kde.kdeconnect_tp.R

/**
 * Rekindle: Mac mit dem Handy oder der Galaxy Watch entsperren.
 *
 * Solange der Mac erreichbar ist, hält das Plugin eine eigene TLS-Verbindung zu rekindle-unlockd (Port 1765).
 * Will der Sperrbildschirm entsperren, fragt das Handy zuerst die Uhr (am Handgelenk und entsperrt = sofort ja),
 * sonst erscheint eine Mitteilung, die mit Fingerabdruck bestätigt wird.
 */
@LoadablePlugin
class RekindleUnlockPlugin : Plugin() {
    private var connection: UnlockConnection? = null

    override val displayName: String
        get() = context.getString(R.string.rekindle_unlock_title)

    override val description: String
        get() = context.getString(R.string.rekindle_unlock_desc)

    override fun onCreate() {
        connection = UnlockConnection(context.applicationContext, device).also { it.start() }
    }

    override fun onDestroy() {
        connection?.stop()
        connection = null
    }

    // Eigene Verbindung, keine KDE-Connect-Pakete. "kdeconnect.ping" nur, damit das Plugin für jeden
    // Desktop mit KDE Connect geladen wird (Auswahl nach Fähigkeiten in PluginFactory).
    override val supportedPacketTypes: Array<String> = emptyArray()
    override val outgoingPacketTypes: Array<String> = arrayOf("kdeconnect.ping")
}
