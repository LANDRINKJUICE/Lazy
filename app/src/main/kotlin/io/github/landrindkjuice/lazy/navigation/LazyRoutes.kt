package io.github.landrindkjuice.lazy.navigation

import androidx.navigation3.runtime.NavKey

/**
 * 集中式类型安全路由键（供 Google 官方 Navigation3 `NavDisplay` 使用）。
 */
sealed interface LazyRoute : NavKey {
    data object Chat : LazyRoute
    data object Files : LazyRoute
    data object Appearance : LazyRoute
}
