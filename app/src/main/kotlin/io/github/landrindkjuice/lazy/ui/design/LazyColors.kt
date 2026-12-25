package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Lazy 唯一配色规范：基于 Material 3 官方 ColorScheme 角色配对，只定制 token 色值。
 * 色板所有背景/容器/描边/文字严格采用纯中性灰阶（R=G=B，无蓝紫偏色），`surfaceTint` 置透明去色偏；
 * 强调色默认由中性黑白主色承担（浅色墨黑、深色银白），用户点彩色色卡时才切换为对应单色。
 */
private val NeutralInk = Color(0xFF171717)
private val PureWhite = Color(0xFFFFFFFF)

fun lazyLightColorScheme(accent: Color, onAccent: Color, neutral: Boolean): ColorScheme = lightColorScheme(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = if (neutral) Color(0xFFEFEFEF) else accent.copy(alpha = 0.14f),
    onPrimaryContainer = NeutralInk,
    secondary = Color(0xFF3B3B3B),
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFEDEDED),
    onSecondaryContainer = NeutralInk,
    tertiary = Color(0xFF3B3B3B),
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = NeutralInk,
    surface = PureWhite,
    onSurface = NeutralInk,
    surfaceVariant = Color(0xFFF3F3F3),
    onSurfaceVariant = Color(0xFF5C5C5C),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = Color(0xFFEFEFEF),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    outline = Color(0xFFB8B8B8),
    outlineVariant = Color(0xFFE5E5E5),
    scrim = Color(0xFF000000),
)

fun lazyDarkColorScheme(accent: Color, onAccent: Color, pureBlack: Boolean): ColorScheme {
    val neutralSoft = accent.copy(alpha = 0.14f)
    return darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = neutralSoft,
        onPrimaryContainer = Color(0xFFF5F5F5),
        secondary = Color(0xFFD0D0D0),
        onSecondary = Color(0xFF121212),
        secondaryContainer = Color(0xFF262626),
        onSecondaryContainer = Color(0xFFF5F5F5),
        tertiary = Color(0xFFD0D0D0),
        onTertiary = Color(0xFF121212),
        background = if (pureBlack) Color(0xFF000000) else Color(0xFF0D0D0D),
        onBackground = Color(0xFFF5F5F5),
        surface = if (pureBlack) Color(0xFF000000) else Color(0xFF0D0D0D),
        onSurface = Color(0xFFF5F5F5),
        surfaceVariant = Color(0xFF1F1F1F),
        onSurfaceVariant = Color(0xFFB0B0B0),
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = if (pureBlack) Color(0xFF000000) else Color(0xFF121212),
        surfaceContainer = if (pureBlack) Color(0xFF000000) else Color(0xFF181818),
        surfaceContainerHigh = if (pureBlack) Color(0xFF000000) else Color(0xFF222222),
        surfaceContainerHighest = if (pureBlack) Color(0xFF000000) else Color(0xFF2C2C2C),
        outline = Color(0xFF525252),
        outlineVariant = Color(0xFF2A2A2A),
        scrim = Color(0xFF000000),
    )
}
