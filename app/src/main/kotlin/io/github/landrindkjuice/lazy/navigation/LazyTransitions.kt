package io.github.landrindkjuice.lazy.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset

/**
 * 页面级统一横向推入推出工厂（仅作用于 Navigation3 三个整页之间的切换）：
 * - 使用有限固定时长 `tween` + Compose 官方标准缓动 `FastOutSlowInEasing`：
 *   Navigation3 预测返回用 `seekTo(progress)` 驱动进度，固定时长才能精确 1:1 跟手映射，
 *   避免 spring 无固定总时长造成的跟手滞后、拖尾与回弹。
 * - 每次调用新建 `ContentTransform` 实例（不复用缓存实例），不使用 fade 或 scale。
 */
object LazyTransitions {

    fun forward(reducedMotion: Boolean): ContentTransform {
        if (reducedMotion) return instant()
        val anim = tween<IntOffset>(durationMillis = DURATION_MS, easing = FastOutSlowInEasing)
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = anim, initialOffsetX = { it }),
            initialContentExit = slideOutHorizontally(animationSpec = anim, targetOffsetX = { -it / 3 }),
            targetContentZIndex = 1f,
        )
    }

    /** 普通返回与预测返回共用同一个工厂与参数，任何触发方式动作一致。 */
    fun pop(reducedMotion: Boolean): ContentTransform {
        if (reducedMotion) return instant()
        val anim = tween<IntOffset>(durationMillis = DURATION_MS, easing = FastOutSlowInEasing)
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = anim, initialOffsetX = { -it / 3 }),
            initialContentExit = slideOutHorizontally(animationSpec = anim, targetOffsetX = { it }),
            targetContentZIndex = -1f,
        )
    }

    private fun instant(): ContentTransform =
        ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None)

    private const val DURATION_MS = 280
}
