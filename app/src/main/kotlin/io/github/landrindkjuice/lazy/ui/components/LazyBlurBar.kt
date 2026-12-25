package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim

/**
 * 基于 Haze 2.2 官方 API 的渐进模糊 Modifier 封装（仅调用公开稳定接口）。
 * - `HazeInput.Sources(hazeState)` 消费位于其后方的 `hazeSource` 源内容
 * - `HazeProgressive.verticalGradient(startIntensity, endIntensity)` 实现「越靠边缘模糊越强、向内渐隐」
 * - 使用 `remember` 保持 `HazeBlurStyle` 实例稳定（上游 KDoc 要求按引用复用）
 */
@Composable
fun Modifier.lazyBarBlur(
    hazeState: HazeState,
    enabled: Boolean,
    strength: Float,
    tintColor: Color,
    isTopBar: Boolean = true,
): Modifier {
    val safeStrength = strength.coerceIn(0f, 1f)
    val radius = LazyDim.blurMaxRadius * safeStrength
    val startI = if (isTopBar) 1f else 0f
    val endI = if (isTopBar) 0f else 1f

    val style = remember(radius, tintColor, startI, endI) {
        HazeBlurStyle {
            blurRadius(radius)
            backgroundColor(tintColor.copy(alpha = 0.78f))
            progressive(
                HazeProgressive.verticalGradient(
                    startIntensity = startI,
                    endIntensity = endI,
                ),
            )
        }
    }

    return if (enabled) {
        this.hazeBlur(input = HazeInput.Sources(hazeState), style = style)
    } else {
        this
    }
}
