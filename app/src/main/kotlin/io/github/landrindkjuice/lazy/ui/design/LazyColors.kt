package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import io.github.landrindkjuice.lazy.core.model.contrastForegroundArgb

/**
 * Lazy 极简未来色板 token（唯一色源，light/dark 成对角色，参考 shadcn `globals.css` 角色配对纪律）。
 * 任何组件禁止裸写 Color(0x…)，一律从 LocalLazyColors 读取角色。
 */
@Immutable
data class LazyPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val muted: Color,
    val switchTrackOff: Color,
    val accentSoft: Color,
    val text: Color,
    val textSecondary: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val terminalBg: Color,
    val terminalText: Color,
    val scrim: Color,
    val danger: Color,
)

private val InkOnAccent = Color(0xFF0F172A)
private val WhiteOnAccent = Color(0xFFFFFFFF)
private val TerminalBgBase = Color(0xFF0A101D)
private val TerminalTextBase = Color(0xFFDCE7F7)

fun lightPalette(accent: Color): LazyPalette {
    val onAccent = if (contrastOnAccentIsDark(accent)) InkOnAccent else WhiteOnAccent
    return LazyPalette(
        isDark = false,
        bg = Color(0xFFF5F7FB),
        surface = Color(0xFFFFFFFF),
        surfaceRaised = Color(0xFFFFFFFF),
        muted = Color(0xFFEEF2F7),
        switchTrackOff = Color(0xFFD7E0EC),
        accentSoft = accent.copy(alpha = 0.11f),
        text = Color(0xFF0F172A),
        textSecondary = Color(0xFF5B6B82),
        border = Color(0xFFE2E8F0),
        accent = accent,
        onAccent = onAccent,
        terminalBg = TerminalBgBase,
        terminalText = TerminalTextBase,
        scrim = Color(0x400B1220),
        danger = Color(0xFFDC2626),
    )
}

fun darkPalette(accent: Color, pureBlack: Boolean): LazyPalette {
    val onAccent = if (contrastOnAccentIsDark(accent)) InkOnAccent else WhiteOnAccent
    return LazyPalette(
        isDark = true,
        bg = if (pureBlack) Color(0xFF000000) else Color(0xFF090D16),
        surface = Color(0xFF101624),
        surfaceRaised = Color(0xFF141C2C),
        muted = Color(0xFF172032),
        switchTrackOff = Color(0xFF27334A),
        accentSoft = accent.copy(alpha = 0.18f),
        text = Color(0xFFF1F5F9),
        textSecondary = Color(0xFF94A3B8),
        border = Color(0x16FFFFFF),
        accent = accent,
        onAccent = onAccent,
        terminalBg = Color(0xFF060A12),
        terminalText = TerminalTextBase,
        scrim = Color(0x99000000),
        danger = Color(0xFFF87171),
    )
}

private fun contrastOnAccentIsDark(accent: Color): Boolean {
    val argb = android.graphics.Color.argb(
        255,
        (accent.red * 255).toInt().coerceIn(0, 255),
        (accent.green * 255).toInt().coerceIn(0, 255),
        (accent.blue * 255).toInt().coerceIn(0, 255),
    ).toLong() and 0xFFFFFFFFL
    return contrastForegroundArgb(argb) != 0xFFFFFFFFL
}

val LocalLazyColors = staticCompositionLocalOf<LazyPalette> {
    lightPalette(Color(0xFF2563EB))
}
