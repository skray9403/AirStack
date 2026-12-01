package com.airstack.aqi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.ThemeMode

@Immutable
data class AirTokens(
    val canvas: Color,
    val sheet: Color,
    val widgetSurface: Color,
    val obsidianSurface: Color,
    val tileSurface: Color,
    val tileActive: Color,
    val primaryInk: Color,
    val secondaryInk: Color,
    val mutedInk: Color,
    val accentBlue: Color,
    val accentBlueInk: Color,
    val coral: Color,
    val coralBg: Color,
    val amber: Color,
    val amberBg: Color,
    val mint: Color,
    val mintBg: Color,
    val purple: Color,
    val purpleBg: Color
)

private val PixelDarkTokens = AirTokens(
    canvas = Color(0xFF111214),
    sheet = Color(0xFF17181B),
    widgetSurface = Color(0xFF1E2024),
    obsidianSurface = Color(0xFF0D0E10),
    tileSurface = Color(0xFF2A2C31),
    tileActive = Color(0xFF3D4047),
    primaryInk = Color(0xFFECEEF2),
    secondaryInk = Color(0xFF9AA0A6),
    mutedInk = Color(0xFF767C84),
    accentBlue = Color(0xFFA8C7FA),
    accentBlueInk = Color(0xFF062E6F),
    coral = Color(0xFFF28B82),
    coralBg = Color(0x29F28B82),
    amber = Color(0xFFFDD663),
    amberBg = Color(0x29FDD663),
    mint = Color(0xFF81C995),
    mintBg = Color(0x2981C995),
    purple = Color(0xFFD7AEFB),
    purpleBg = Color(0x29D7AEFB)
)

private val AmoledTokens = PixelDarkTokens.copy(
    canvas = Color(0xFF000000),
    sheet = Color(0xFF08090A),
    widgetSurface = Color(0xFF111214),
    obsidianSurface = Color(0xFF050506),
    tileSurface = Color(0xFF1B1D20),
    tileActive = Color(0xFF2C2F36)
)

private val PixelLightTokens = AirTokens(
    canvas = Color(0xFFE9EEF6),
    sheet = Color(0xFFF8FAFD),
    widgetSurface = Color(0xFFFFFFFF),
    obsidianSurface = Color(0xFFFFFFFF),
    tileSurface = Color(0xFFEDF2FA),
    tileActive = Color(0xFFD3E3FD),
    primaryInk = Color(0xFF1F1F1F),
    secondaryInk = Color(0xFF5F6368),
    mutedInk = Color(0xFF747775),
    accentBlue = Color(0xFF0B57D0),
    accentBlueInk = Color(0xFFFFFFFF),
    coral = Color(0xFFB3261E),
    coralBg = Color(0x1FB3261E),
    amber = Color(0xFF9A6700),
    amberBg = Color(0x249A6700),
    mint = Color(0xFF137333),
    mintBg = Color(0x1F137333),
    purple = Color(0xFF7627BB),
    purpleBg = Color(0x1F7627BB)
)

val LocalAirTokens = staticCompositionLocalOf { PixelDarkTokens }

data class SeverityStyle(val label: String, val fg: Color, val bg: Color)

fun severityFor(metric: MetricFocus, value: Double?, tokens: AirTokens): SeverityStyle {
    if (value == null) return SeverityStyle("N/A", tokens.secondaryInk, tokens.tileSurface)
    return when (metric) {
        MetricFocus.PM1 -> when {
            value > 100 -> SeverityStyle("Severe Ultrafine", tokens.purple, tokens.purpleBg)
            value > 60 -> SeverityStyle("Very High", tokens.coral, tokens.coralBg)
            value > 30 -> SeverityStyle("Elevated", tokens.amber, tokens.amberBg)
            else -> SeverityStyle("Low", tokens.mint, tokens.mintBg)
        }
        MetricFocus.PM10 -> when {
            value > 250 -> SeverityStyle("Severe", tokens.coral, tokens.coralBg)
            value > 150 -> SeverityStyle("Very Unhealthy", tokens.coral, tokens.coralBg)
            value > 100 -> SeverityStyle("Unhealthy", tokens.amber, tokens.amberBg)
            else -> SeverityStyle("Moderate", tokens.mint, tokens.mintBg)
        }
        MetricFocus.PM25 -> when {
            value > 250 -> SeverityStyle("Hazardous", tokens.purple, tokens.purpleBg)
            value > 150 -> SeverityStyle("Very Unhealthy", tokens.coral, tokens.coralBg)
            value > 55 -> SeverityStyle("Unhealthy", tokens.amber, tokens.amberBg)
            else -> SeverityStyle("Moderate", tokens.mint, tokens.mintBg)
        }
    }
}

@Composable
fun AirStackTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val tokens = when (themeMode) {
        ThemeMode.PIXEL_DARK -> PixelDarkTokens
        ThemeMode.PIXEL_LIGHT -> PixelLightTokens
        ThemeMode.AMOLED -> AmoledTokens
    }

    val colorScheme = if (themeMode == ThemeMode.PIXEL_LIGHT) {
        lightColorScheme(
            primary = tokens.accentBlue,
            onPrimary = tokens.accentBlueInk,
            background = tokens.canvas,
            surface = tokens.widgetSurface,
            onSurface = tokens.primaryInk,
            onSurfaceVariant = tokens.secondaryInk
        )
    } else {
        darkColorScheme(
            primary = tokens.accentBlue,
            onPrimary = tokens.accentBlueInk,
            background = tokens.canvas,
            surface = tokens.widgetSurface,
            onSurface = tokens.primaryInk,
            onSurfaceVariant = tokens.secondaryInk
        )
    }

    CompositionLocalProvider(LocalAirTokens provides tokens) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
