package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 纯中性色板：shadcn theme-neutral（chroma = 0）与画布定稿色值一致，无蓝紫偏色。
 */
data class LazyColors(
    val bg: Color,
    val surface: Color,
    val bubbleUser: Color,
    val elevated: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textFaint: Color,
    val primary: Color,
    val onPrimary: Color,
    val scrim: Color,
    val glassFill: Color,
    val switchOffTrack: Color,
    val dragSurface: Color,
    val accent: Color,
    val ring: Color,
)

val DarkLazyColors = LazyColors(
    bg = Color(0xFF0A0A0A),
    surface = Color(0xFF171717),
    bubbleUser = Color(0xFF19191A),
    elevated = Color(0xF2222225),
    border = Color(0x16FFFFFF),
    borderStrong = Color(0x22FFFFFF),
    textPrimary = Color(0xFFF4F4F5),
    textSecondary = Color(0xFFD4D4D4),
    textMuted = Color(0xFF8E8E8E),
    textFaint = Color(0xFF595959),
    primary = Color(0xFFF5F5F5),
    onPrimary = Color(0xFF171717),
    scrim = Color(0x73000000),
    glassFill = Color(0x0AFFFFFF),
    switchOffTrack = Color(0xFF3A3A3C),
    dragSurface = Color(0xFF2B2B2E),
    // shadcn dark neutral --accent: 0 0% 14.9% 与 --ring: 0 0% 83.1%（chroma=0 纯中性）
    accent = Color(0xFF262626),
    ring = Color(0xFFD4D4D4),
)

/**
 * 尺寸与字阶刻度：Tailwind 4dp 网格 + 已定稿首页规格。
 */
object LazyDim {
    val edge = 16.dp
    val gap2 = 2.dp
    val gap4 = 4.dp
    val gap6 = 6.dp
    val gap8 = 8.dp
    val gap10 = 10.dp
    val gap12 = 12.dp
    val gap16 = 16.dp
    val gap20 = 20.dp
    val gap24 = 24.dp
    val gap28 = 28.dp
    val gap32 = 32.dp

    val topButton = 44.dp
    val topIcon = 20.dp
    val composerButton = 40.dp
    val inputHeight = 56.dp
    val sendIcon = 20.dp
    val bubbleRadius = 16.dp

    val pillHeight = 32.dp
    val pillIcon = 14.dp
    val pillHPad = 12.dp

    val radiusSm = 8.dp
    val radiusMd = 12.dp
    val radiusLg = 16.dp
    val radiusSheet = 20.dp
    val radiusPill = 999.dp

    // shadcn globals.css 精确圆角公式（--radius = 10dp）：sm=6 / md=8 / lg=10 / xl=14
    val shadcnRadiusSm = 6.dp
    val shadcnRadiusMd = 8.dp
    val shadcnRadiusLg = 10.dp
    val shadcnRadiusXl = 14.dp
    // DropdownMenuItem：py-1.5(6*2) + text-sm 行高 20 = 32dp
    val shadcnMenuItemHeight = 32.dp

    val textTitle = 16.sp
    val textSection = 14.sp
    val textBody = 15.sp
    val textLabel = 13.sp
    val textPill = 12.sp
    val textMono = 13.sp
    val textCost = 12.sp

    val menuCardWidth = 216.dp
    val customCardWidth = 327.dp
    val menuRowHeight = 38.dp
    val switchTrackWidth = 34.dp
    val switchTrackHeight = 20.dp
    val switchThumbOuter = 20.dp
    val switchThumbInner = 14.dp
}

/**
 * 动效曲线与物理弹簧：Fluent curves.ts 官方曲线 + Compose 官方 spring（带速度继承）。
 */
object LazyMotion {
    // Fluent curveDecelerateMax
    val decelerateMax = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1f)
    // Fluent curveAccelerateMid（curves.ts:5），供折叠/浮层收起使用
    val accelerateMid = CubicBezierEasing(1f, 0f, 1f, 1f)
    // Fluent curveEasyEase
    val easyEase = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
    // Tailwind --default-transition-timing-function（theme.css:493）
    val tailwindEase = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    // tw-animate-css --tw-ease 默认 ease 值（cubic-bezier(0.25, 0.1, 0.25, 1)）
    val twAnimateEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    val pressSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.68f,
        stiffness = 680f,
        visibilityThreshold = 0.001f,
    )

    val pillPressSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.75f,
        stiffness = 620f,
        visibilityThreshold = 0.001f,
    )

    val snapSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.88f,
        stiffness = 460f,
        visibilityThreshold = 0.001f,
    )

    val thumbSpring: SpringSpec<Dp> = spring(
        dampingRatio = 0.78f,
        stiffness = 540f,
        visibilityThreshold = 0.25.dp,
    )

    val shapeSpring: SpringSpec<Dp> = spring(
        dampingRatio = 1f,
        stiffness = 400f,
        visibilityThreshold = 0.2.dp,
    )

    val sheetSlideIn: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.86f,
        stiffness = 380f,
        visibilityThreshold = IntOffset(0, 1),
    )

    val sheetSlideOut: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.92f,
        stiffness = 520f,
        visibilityThreshold = IntOffset(0, 1),
    )

    val sizeMorphSpring: SpringSpec<IntSize> = spring(
        dampingRatio = 1f,
        stiffness = 400f,
        visibilityThreshold = IntSize(1, 1),
    )

    // 官方 SharedTransitionDefaults 默认 fade（fadeIn/fadeOut 默认 spring(StiffnessMediumLow)，无回弹）
    val fadeSpring: SpringSpec<Float> = spring(
        dampingRatio = 1f,
        stiffness = 400f,
        visibilityThreshold = 0.001f,
    )
}

private val LocalLazyColors = staticCompositionLocalOf { DarkLazyColors }

@Composable
fun LazyTheme(
    colors: LazyColors = DarkLazyColors,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLazyColors provides colors) {
        content()
    }
}

object LazyTokens {
    val colors: LazyColors
        @Composable
        get() = LocalLazyColors.current
}
