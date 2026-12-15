/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2026 Rekindle OS
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.kde.kdeconnect_tp.R

// Rekindle: feste Farben passend zu Rekindle OS statt der Material-You-Farben vom
// Hintergrundbild. Dieselben Werte stehen in res/values(-night)/colors.xml.
private val RekindleLight = lightColorScheme(
    primary = Color(0xFFEA580C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = Color(0xFF78716C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDECEA),
    onSecondaryContainer = Color(0xFF1C1917),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFFAF9F7),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFFAF9F7),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFEDECEA),
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFA8A29E),
    outlineVariant = Color(0xFFE7E5E4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF5F5F4),
    surfaceContainerHigh = Color(0xFFEFEDEB),
    surfaceContainerHighest = Color(0xFFE7E5E4),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    inverseSurface = Color(0xFF292524),
    inverseOnSurface = Color(0xFFF5F5F4),
    inversePrimary = Color(0xFFFDBA74),
)

private val RekindleDark = darkColorScheme(
    primary = Color(0xFFFB923C),
    onPrimary = Color(0xFF431407),
    primaryContainer = Color(0xFF9A3412),
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = Color(0xFFA8A29E),
    onSecondary = Color(0xFF1C1917),
    secondaryContainer = Color(0xFF292524),
    onSecondaryContainer = Color(0xFFF5F5F4),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0C0A09),
    onBackground = Color(0xFFF5F5F4),
    surface = Color(0xFF0C0A09),
    onSurface = Color(0xFFF5F5F4),
    surfaceVariant = Color(0xFF292524),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = Color(0xFF78716C),
    outlineVariant = Color(0xFF292524),
    surfaceContainerLowest = Color(0xFF0C0A09),
    surfaceContainerLow = Color(0xFF1C1917),
    surfaceContainer = Color(0xFF1C1917),
    surfaceContainerHigh = Color(0xFF292524),
    surfaceContainerHighest = Color(0xFF44403C),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    inverseSurface = Color(0xFFF5F5F4),
    inverseOnSurface = Color(0xFF1C1917),
    inversePrimary = Color(0xFFEA580C),
)
val RekindleFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun TextStyle.rk(weight: FontWeight? = null, tracking: Float? = null) = copy(
    fontFamily = RekindleFont,
    fontWeight = weight ?: fontWeight,
    letterSpacing = tracking?.sp ?: letterSpacing,
)

// Große, fette Titel wie in macOS; Fließtext in Inter.
private val RekindleTypography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.rk(FontWeight.Bold, -0.5f),
        displayMedium = t.displayMedium.rk(FontWeight.Bold, -0.5f),
        displaySmall = t.displaySmall.rk(FontWeight.Bold, -0.5f),
        headlineLarge = t.headlineLarge.rk(FontWeight.Bold, -0.5f),
        headlineMedium = t.headlineMedium.rk(FontWeight.Bold, -0.4f),
        headlineSmall = t.headlineSmall.rk(FontWeight.Bold, -0.3f),
        titleLarge = t.titleLarge.rk(FontWeight.Bold, -0.2f),
        titleMedium = t.titleMedium.rk(FontWeight.SemiBold, 0f),
        titleSmall = t.titleSmall.rk(FontWeight.SemiBold, 0f),
        bodyLarge = t.bodyLarge.rk(tracking = 0f),
        bodyMedium = t.bodyMedium.rk(tracking = 0f),
        bodySmall = t.bodySmall.rk(tracking = 0f),
        labelLarge = t.labelLarge.rk(FontWeight.SemiBold, 0f),
        labelMedium = t.labelMedium.rk(FontWeight.SemiBold, 0f),
        labelSmall = t.labelSmall.rk(FontWeight.SemiBold, 0f),
    )
}

// Rundere Ecken wie bei den Gruppen in den Rekindle-Systemeinstellungen.
private val RekindleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun KdeTheme(context : Context, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) RekindleDark else RekindleLight,
        typography = RekindleTypography,
        shapes = RekindleShapes,
        content = content,
    )
}
