package io.github.landrindkjuice.lazy.navigation

import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavKey

/**
 * 页面级路由（仅三个整页进入导航栈，数据对象自带稳定值型 `toString` 标识）。
 * 弹层/对话框/抽屉不进页面导航栈，由各 M3 原生组件原地自管。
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
