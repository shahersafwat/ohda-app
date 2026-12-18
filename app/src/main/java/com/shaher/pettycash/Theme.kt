package com.shaher.pettycash

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

data class Extra(
    val bg: Color,
    val card: Color,
    val cardSoft: Color,
    val text: Color,
    val textMuted: Color,
    val line: Color,
    val green: Color,
    val greenSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val red: Color,
    val redSoft: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val primary: Color,
    val onPrimary: Color,
    val accentSoft: Color,
    val track: Color,
    val chipBg: Color
)

private val lightExtra = Extra(
    bg = Color(0xFFFAF5EC),
    card = Color(0xFFFFFFFF),
    cardSoft = Color(0xFFF5EEE1),
    text = Color(0xFF2A211A),
    textMuted = Color(0xFF7C6B5A),
    line = Color(0xFFE9DDCB),
    green = Color(0xFF9A6B12),
    greenSoft = Color(0xFFFBEFD6),
    amber = Color(0xFF9A6B12),
    amberSoft = Color(0xFFFBEFD6),
    red = Color(0xFFB84A32),
    redSoft = Color(0xFFFBEAE4),
    headerStart = Color(0xFF3B2C1D),
    headerEnd = Color(0xFF241A12),
    primary = Color(0xFFE0A93F),
    onPrimary = Color(0xFF241A0E),
    accentSoft = Color(0xFFFBF0DC),
    track = Color(0xFFEDE2D0),
    chipBg = Color(0xFFFFFFFF)
)

private val darkExtra = Extra(
    bg = Color(0xFF17120F),
    card = Color(0xFF231B16),
    cardSoft = Color(0xFF1D1713),
    text = Color(0xFFF7F0E5),
    textMuted = Color(0xFFA99B8C),
    line = Color(0xFF3A2E24),
    green = Color(0xFFE9B24C),
    greenSoft = Color(0xFF33261A),
    amber = Color(0xFFE9B24C),
    amberSoft = Color(0xFF33261A),
    red = Color(0xFFE0654F),
    redSoft = Color(0xFF33201C),
    headerStart = Color(0xFF1E1712),
    headerEnd = Color(0xFF17120F),
    primary = Color(0xFFE9B24C),
    onPrimary = Color(0xFF1A1206),
    accentSoft = Color(0xFF2C2218),
    track = Color(0xFF33291F),
    chipBg = Color(0xFF231B16)
)

val LocalExtra = staticCompositionLocalOf { lightExtra }

val LocalLang = staticCompositionLocalOf { Lang.AR }

private data class AccentColors(val primary: Color, val onPrimary: Color, val soft: Color)

private fun accentColors(a: Accent, dark: Boolean): AccentColors = when (a) {
    Accent.GOLD -> if (dark) AccentColors(Color(0xFFE9B24C), Color(0xFF1A1206), Color(0xFF33261A))
    else AccentColors(Color(0xFFE0A93F), Color(0xFF241A0E), Color(0xFFFBF0DC))
    Accent.GREEN -> if (dark) AccentColors(Color(0xFF3EDC8B), Color(0xFF04140C), Color(0xFF11301F))
    else AccentColors(Color(0xFF17A46B), Color(0xFFFFFFFF), Color(0xFFE4F6EC))
    Accent.BLUE -> if (dark) AccentColors(Color(0xFF6FB2FF), Color(0xFF06131F), Color(0xFF132638))
    else AccentColors(Color(0xFF2C6FD1), Color(0xFFFFFFFF), Color(0xFFE7EFFB))
    Accent.PURPLE -> if (dark) AccentColors(Color(0xFFC09BFF), Color(0xFF120A1F), Color(0xFF241A38))
    else AccentColors(Color(0xFF7A4FD1), Color(0xFFFFFFFF), Color(0xFFEFE9FB))
    Accent.TEAL -> if (dark) AccentColors(Color(0xFF4FD8CC), Color(0xFF04140F), Color(0xFF123029))
    else AccentColors(Color(0xFF0E8C82), Color(0xFFFFFFFF), Color(0xFFE4F4F2))
}

val LocalReducedMotion = staticCompositionLocalOf { false }

val Tabular = TextStyle(fontFeatureSettings = "tnum")

@Composable
fun PettyCashTheme(
    dark: Boolean = false,
    accent: Accent = Accent.GOLD,
    content: @Composable () -> Unit
) {
    val base = if (dark) darkExtra else lightExtra
    val ac = accentColors(accent, dark)
    val extra = base.copy(
        primary = ac.primary,
        onPrimary = ac.onPrimary,
        green = ac.primary,
        greenSoft = ac.soft,
        accentSoft = ac.soft
    )
    val scheme = if (dark) {
        darkColorScheme(
            primary = extra.primary, onPrimary = extra.onPrimary,
            background = extra.bg, onBackground = extra.text,
            surface = extra.card, onSurface = extra.text,
            surfaceVariant = extra.cardSoft, onSurfaceVariant = extra.textMuted,
            outline = extra.line, error = extra.red
        )
    } else {
        lightColorScheme(
            primary = extra.primary, onPrimary = extra.onPrimary,
            background = extra.bg, onBackground = extra.text,
            surface = extra.card, onSurface = extra.text,
            surfaceVariant = extra.cardSoft, onSurfaceVariant = extra.textMuted,
            outline = extra.line, error = extra.red
        )
    }
    CompositionLocalProvider(LocalExtra provides extra) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}
