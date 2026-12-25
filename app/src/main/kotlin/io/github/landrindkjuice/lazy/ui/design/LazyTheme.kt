package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ThemeMode

/**
 * 圆角 token 组 —— 严格按 shadcn `globals.css` 公式从基准 radius 派生：
 * --radius-sm = radius * 0.6；--radius-md = radius * 0.8；--radius-lg = radius；--radius-xl = radius * 1.4。
 */
@Immutable
class LazyShapes(baseRadius: Dp) {
    val base: Dp = baseRadius
    val sm: Shape = RoundedCornerShape(baseRadius * 0.6f)
    val md: Shape = RoundedCornerShape(baseRadius * 0.8f)
    val lg: Shape = RoundedCornerShape(baseRadius)
    val xl: Shape = RoundedCornerShape(baseRadius * 1.4f)
    val pill: Shape = CircleShape
}

val LocalLazyShapes = staticCompositionLocalOf { LazyShapes(12.dp) }

fun resolveDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> systemDark
}

/**
 * Lazy 全局主题入口：统一从 AppearanceSpec 计算色板、形状与界面缩放。
 */
@Composable
fun LazyTheme(
    spec: AppearanceSpec,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dark = resolveDarkTheme(spec.themeMode, systemDark)
    val accent = Color(spec.accentArgb)
    val palette = if (dark) darkPalette(accent, spec.pureBlack) else lightPalette(accent)
    val shapes = remember(spec.cornerRadius) { LazyShapes(spec.cornerRadius.dp) }

    // 读 LocalDensity 放在组合顶层；界面缩放只缩放 density，保持字重与缩放比例协调
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, spec.uiScale) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density * spec.uiScale,
            fontScale = baseDensity.fontScale,
        )
    }

    CompositionLocalProvider(
        LocalLazyColors provides palette,
        LocalLazyShapes provides shapes,
        LocalDensity provides scaledDensity,
        content = content,
    )
}
