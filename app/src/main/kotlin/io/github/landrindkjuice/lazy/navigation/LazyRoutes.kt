package io.github.landrindkjuice.lazy.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 页面级路由（仅三个整页进入 `NavBackStack`）。
 * 底部弹层、对话框、抽屉不属于页面路由，由各 M3 官方组件原地自管可见性与关闭手势，
 * 保证开关弹层时底层页面场景不变、不触发页面转场动画。
 */
@Serializable
sealed interface LazyRoute : NavKey {
    @Serializable
    data object Chat : LazyRoute

    @Serializable
    data object Files : LazyRoute

    @Serializable
    data object Appearance : LazyRoute
}
