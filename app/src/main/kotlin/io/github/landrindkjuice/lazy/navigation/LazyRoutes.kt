package io.github.landrindkjuice.lazy.navigation

/**
 * Lazy 壳子集中路由（类型化、单文件定义）。
 */
sealed interface LazyRoute {
    data object Chat : LazyRoute
    data object Files : LazyRoute
    data object Appearance : LazyRoute
}
