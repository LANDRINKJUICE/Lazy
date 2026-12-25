package io.github.landrindkjuice.lazy.navigation

/**
 * 壳子阶段集中路由定义（类型化、单文件管理）。
 */
sealed interface LazyRoute {
    data object Chat : LazyRoute
    data object Files : LazyRoute
}
