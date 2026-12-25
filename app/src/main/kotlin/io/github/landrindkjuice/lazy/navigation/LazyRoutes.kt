package io.github.landrindkjuice.lazy.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 唯一导航与弹层路由（全部进入同一个 `NavBackStack`）：
 * - 页面：Chat / Files / Appearance（普通 SinglePane 场景）
 * - 底部弹层：ModelSheet（BottomSheet 场景，OverlayScene）
 * - 对话框：SearchDialog / PaletteDialog（DialogScene 场景）
 *
 * 页面、底部弹层、对话框的返回、点外关闭、滑动手势关闭全部汇到同一个返回栈与同一个 `onBack`。
 */
@Serializable
sealed interface LazyRoute : NavKey {
    @Serializable
    data object Chat : LazyRoute

    @Serializable
    data object Files : LazyRoute

    @Serializable
    data object Appearance : LazyRoute

    @Serializable
    data object ModelSheet : LazyRoute

    @Serializable
    data object SearchDialog : LazyRoute

    @Serializable
    data object PaletteDialog : LazyRoute

    @Serializable
    data object AttachmentDialog : LazyRoute
}
