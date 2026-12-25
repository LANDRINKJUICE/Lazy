package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.NEUTRAL_ACCENT
import io.github.landrindkjuice.lazy.core.model.ThemeMode
import io.github.landrindkjuice.lazy.core.model.contrastForegroundArgb
import io.github.landrindkjuice.lazy.core.model.resolveAccentArgb

/**
 * Lazy 唯一主题规范入口：直接套用 Material 3 官方 Typography / Shapes / ColorScheme 结构规范。
 * - Typography 直接使用 M3 官方默认字阶（字号/行高/字重完全由 M3 规范决定，不自定义字阶数字）
 * - Shapes 由用户圆角滑块单一基准派生
 * - ColorScheme 由 [lazyLightColorScheme] / [lazyDarkColorScheme] 提供纯中性黑白色板
 */
fun resolveDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> systemDark
}

@Composable
fun LazyTheme(
    spec: AppearanceSpec,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dark = resolveDarkTheme(spec.themeMode, systemDark)
    val accentArgb = resolveAccentArgb(spec, dark)
    val accent = androidx.compose.ui.graphics.Color(accentArgb)
    val onAccent = androidx.compose.ui.graphics.Color(contrastForegroundArgb(accentArgb))

    val isNeutral = spec.accentArgb == NEUTRAL_ACCENT && !spec.monetEnabled
    val colorScheme = remember(spec, dark) {
        if (dark) lazyDarkColorScheme(accent, onAccent, spec.pureBlack) else lazyLightColorScheme(accent, onAccent, isNeutral)
    }

    val shapes = remember(spec.cornerRadius) {
        val r = spec.cornerRadius.dp
        Shapes(
            extraSmall = RoundedCornerShape(r * 0.5f),
            small = RoundedCornerShape(r * 0.75f),
            medium = RoundedCornerShape(r),
            large = RoundedCornerShape(r * 1.25f),
            extraLarge = RoundedCornerShape(r * 1.5f),
        )
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, spec.uiScale) {
        Density(density = baseDensity.density * spec.uiScale, fontScale = baseDensity.fontScale)
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            shapes = shapes,
            content = content,
        )
    }
}
