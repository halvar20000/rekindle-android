# Rekindle für Android

Verbindet dein Android-Handy mit [Rekindle OS](https://github.com/halvar20000/rekindle-os): Dateien und Fotos in
beide Richtungen, Zwischenablage, Mitteilungen des Handys am Mac, Akku, Handy klingeln lassen. Am Mac gehört die
App **Handy** (`rekindle-phone`) dazu.

Die App ist ein Fork von [KDE Connect für Android](https://invent.kde.org/network/kdeconnect-android) (GPL) und
spricht dasselbe Protokoll. Sie funktioniert deshalb auch mit KDE Connect auf anderen Linux- und Windows-Rechnern.

| | |
|---|---|
| Paket | `org.rekindle.phone` (Test-APK: `org.rekindle.phone.debug`) |
| Basis | KDE Connect Android 1.37.6 (`main` = unveränderter Stand von KDE) |
| Test-APK | jeder Push baut eine APK, siehe Actions › Artifacts |
| Hinweis | nicht zusammen mit KDE Connect auf einem Handy nutzen (beide brauchen Port 1716) |

Geplant: vereinfachte Einrichtung per QR-Code vom Mac, Entsperren des Macs (Fingerabdruck am Handy), App für die
Galaxy Watch (Wear OS), Veröffentlichung im Play Store.

Lizenz: GPL-2.0-only oder GPL-3.0-only wie KDE Connect, siehe `COPYING` und `LICENSES/`. Die ursprüngliche
Beschreibung von KDE Connect steht in [`README.kde.md`](README.kde.md).
