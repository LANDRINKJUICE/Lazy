package io.github.landrindkjuice.lazy.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.unit.IntOffset

/**
 * 统一横向推入推出过渡工厂：
 * - 动画曲线直接使用 M3 官方 `MotionScheme.defaultSpatialSpec()`（空间动效规范，不自写曲线/毫秒数）。
 * - 每次调用都**新建** `ContentTransform` 实例（官方 `defaultTransitionSpec` 写法），绝不缓存复用同一实例。
 * - 不使用 `fade`（无淡入淡出）、不使用 `scale`（无卡片缩小）；
 * - 前进时新目标页 `targetContentZIndex = 1f` 盖在旧页上方滑入；返回时目标底页 `targetContentZIndex = -1f` 在下方、当前旧页向右滑出露出底页。
 */
object LazyTransitions {

    fun forward(spec: FiniteAnimationSpec<IntOffset>, reducedMotion: Boolean): ContentTransform {
        if (reducedMotion) return instant()
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = spec, initialOffsetX = { it }),
            initialContentExit = slideOutHorizontally(animationSpec = spec, targetOffsetX = { -it / 3 }),
            targetContentZIndex = 1f,
        )
    }

    /** 普通返回与预测返回手势共用同一个工厂函数与参数，保证任何触发方式视觉完全一致。 */
    fun pop(spec: FiniteAnimationSpec<IntOffset>, reducedMotion: Boolean): ContentTransform {
        if (reducedMotion) return instant()
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = spec, initialOffsetX = { -it / 3 }),
            initialContentExit = slideOutHorizontally(animationSpec = spec, targetOffsetX = { it }),
            targetContentZIndex = -1f,
        )
    }

    private fun instant(): ContentTransform =
        ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None)
}
