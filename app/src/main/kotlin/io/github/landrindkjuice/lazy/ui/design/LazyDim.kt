package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 物理像素整数网格 token。
 *
 * 目标手机 override density = 476（2.975 px/dp）时，常规 2dp=5.95px、12sp=35.7px 落在分数像素上，
 * 会导致像素描边和 12px 点阵字发虚。因此 token 按目标物理像素定义，换算后精确落整数像素。
 */
fun dpFromPx(px: Int, densityPxPerDp: Float): Dp = (px.toFloat() / densityPxPerDp).dp

fun spFromPx(px: Int, densityPxPerDp: Float, fontScale: Float = 1f): TextUnit =
    (px.toFloat() / (densityPxPerDp * fontScale)).sp

object LazyDim {
    @Composable
    fun px(value: Int): Dp = dpFromPx(value, LocalDensity.current.density)

    val border: Dp @Composable get() = px(6)      // 视觉约 2.02dp，物理 6px
    val shadow: Dp @Composable get() = px(12)     // 视觉约 4.03dp，物理 12px
    val s1: Dp @Composable get() = px(12)         // 视觉约 4dp
    val s2: Dp @Composable get() = px(24)         // 视觉约 8dp
    val s3: Dp @Composable get() = px(36)         // 视觉约 12dp
    val s4: Dp @Composable get() = px(48)         // 视觉约 16dp
    val s6: Dp @Composable get() = px(72)         // 视觉约 24dp

    val h24: Dp @Composable get() = px(72)
    val h32: Dp @Composable get() = px(96)
    val h36: Dp @Composable get() = px(108)
    val h40: Dp @Composable get() = px(120)
    val h48: Dp @Composable get() = px(144)       // 48dp 触控热区
    val h56: Dp @Composable get() = px(168)       // 56dp 双行文件行

    val iconSm: Dp @Composable get() = px(48)     // 16dp 视觉（24 网格 × 2）
    val iconLg: Dp @Composable get() = px(72)     // 24dp 视觉（24 网格 × 3）

    val fontBody: TextUnit @Composable get() = spFromPx(36, LocalDensity.current.density, LocalDensity.current.fontScale.coerceAtLeast(0.01f))
    val lineBody: TextUnit @Composable get() = spFromPx(54, LocalDensity.current.density, LocalDensity.current.fontScale.coerceAtLeast(0.01f))
    val fontTitle: TextUnit @Composable get() = spFromPx(72, LocalDensity.current.density, LocalDensity.current.fontScale.coerceAtLeast(0.01f))
    val lineTitle: TextUnit @Composable get() = spFromPx(96, LocalDensity.current.density, LocalDensity.current.fontScale.coerceAtLeast(0.01f))
}
