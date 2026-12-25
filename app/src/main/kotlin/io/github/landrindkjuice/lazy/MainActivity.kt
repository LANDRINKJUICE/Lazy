@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import dev.chrisbanes.haze.rememberHazeState
import io.github.landrindkjuice.lazy.ui.components.lazyBarBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceViewModel
import io.github.landrindkjuice.lazy.feature.chat.ChatShellScreen
import io.github.landrindkjuice.lazy.feature.chat.ChatShellViewModel
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.feature.drawer.LazyDrawerContent
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceScreen
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.design.LazyTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LazyShellApp()
        }
    }
}

/**
 * Lazy 根壳：
 * - 页面导航 100% 交给 Google 官方 Navigation3 `NavDisplay` + `NavBackStack`（默认官方过渡与预测返回，无手写手势）
 * - 侧边抽屉 100% 交给 Material 3 `ModalNavigationDrawer`（侧滑开关、拖关、遮罩、预测返回由官方组件自管）
 */
@Composable
fun LazyShellApp(
    chatViewModel: ChatShellViewModel = viewModel(),
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appContext = context.applicationContext
    val appearanceFactory = remember(appContext) { AppearanceViewModel.factory(appContext) }
    val appearanceViewModel: AppearanceViewModel = viewModel(factory = appearanceFactory)

    val chatState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val appearanceSpec by appearanceViewModel.uiState.collectAsStateWithLifecycle()

    LazyTheme(spec = appearanceSpec) {
        LazyShellScaffold(
            chatState = chatState,
            appearanceSpec = appearanceSpec,
            onChatEvent = chatViewModel::onEvent,
            onAppearanceEvent = appearanceViewModel::onEvent,
        )
    }
}

@Composable
private fun LazyShellScaffold(
    chatState: ShellUiState,
    appearanceSpec: AppearanceSpec,
    onChatEvent: (ShellEvent) -> Unit,
    onAppearanceEvent: (io.github.landrindkjuice.lazy.core.model.AppearanceEvent) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    LaunchedEffect(scheme.background.value, view) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = scheme.background.red > 0.5f
            controller.isAppearanceLightNavigationBars = scheme.background.red > 0.5f
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val hazeState = rememberHazeState()
    val scope = rememberCoroutineScope()
    val backStack = remember { NavBackStack<NavKey>(LazyRoute.Chat) }

    val goTo: (LazyRoute) -> Unit = { route ->
        if (route == LazyRoute.Chat) {
            while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        } else if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
        scope.launch { drawerState.close() }
    }

    val predictiveEnabled = appearanceSpec.isPredictiveBackEffective && !appearanceSpec.reducedMotion

    val spatialSpec: FiniteAnimationSpec<IntOffset> = MaterialTheme.motionScheme.defaultSpatialSpec()
    val forwardTransition = if (appearanceSpec.reducedMotion) {
        ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None)
    } else {
        ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = spatialSpec, initialOffsetX = { it }),
            initialContentExit = ExitTransition.None,
        )
    }
    val unifiedPopTransition = if (appearanceSpec.reducedMotion) {
        ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None)
    } else {
        ContentTransform(
            targetContentEnter = EnterTransition.None,
            initialContentExit = slideOutHorizontally(animationSpec = spatialSpec, targetOffsetX = { it }),
        )
    }

    // 抽屉关闭态不拦截左边缘手势（留给系统全局返回）；打开后保留官方拖拽关闭/点遮罩/返回关闭手势
    val drawerGestures = drawerState.currentValue == DrawerValue.Open || drawerState.targetValue == DrawerValue.Open
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerGestures,
        scrimColor = scheme.scrim.copy(alpha = 0.32f),
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.Transparent) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .then(if (!appearanceSpec.progressiveBlurEnabled) Modifier.background(scheme.surfaceContainerLow) else Modifier)
                            .lazyBarBlur(
                                hazeState = hazeState,
                                enabled = appearanceSpec.progressiveBlurEnabled,
                                strength = appearanceSpec.blurStrength,
                                tintColor = scheme.surface,
                                isTopBar = true,
                                tintAlpha = LazyDim.drawerTintAlpha,
                                uniform = true,
                            ),
                    )
                    LazyDrawerContent(
                        state = chatState,
                        onEvent = onChatEvent,
                        onNavigate = goTo,
                        onOpenModelPanel = {
                            goTo(LazyRoute.Chat)
                            onChatEvent(ShellEvent.SetModelPanelOpen(true))
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = {
                if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
            },
            // 全场景（前进/点返回/侧滑返回）默认统一走同一组 M3 官方空间动效推入推出过渡；
            // 底层页不透明度保持 1 不叠半透明层，彻底消除深色下灰蒙版闪与两套返回不一致。
            transitionSpec = { forwardTransition },
            popTransitionSpec = { unifiedPopTransition },
            predictivePopTransitionSpec = if (predictiveEnabled) {
                defaultPredictivePopTransitionSpec<NavKey>()
            } else {
                { unifiedPopTransition }
            },
            entryProvider = entryProvider<NavKey> {
                entry<LazyRoute.Chat> {
                    ChatShellScreen(
                        state = chatState,
                        appearance = appearanceSpec,
                        onEvent = onChatEvent,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = goTo,
                        hazeState = hazeState,
                    )
                }
                entry<LazyRoute.Files> {
                    DualFileScreen(
                        state = chatState,
                        appearance = appearanceSpec,
                        onEvent = onChatEvent,
                        onBack = {
                            if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                        },
                        onSendToChat = { goTo(LazyRoute.Chat) },
                    )
                }
                entry<LazyRoute.Appearance> {
                    AppearanceScreen(
                        spec = appearanceSpec,
                        onAppearanceEvent = onAppearanceEvent,
                        onBack = {
                            if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                        },
                    )
                }
            },
        )
    }
}
