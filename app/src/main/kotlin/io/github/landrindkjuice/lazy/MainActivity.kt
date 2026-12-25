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
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceScreen
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceViewModel
import io.github.landrindkjuice.lazy.feature.chat.ChatShellScreen
import io.github.landrindkjuice.lazy.feature.chat.ChatShellViewModel
import io.github.landrindkjuice.lazy.feature.chat.ModelSheetContent
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.feature.dialogs.PaletteDialogContent
import io.github.landrindkjuice.lazy.feature.dialogs.SearchDialogContent
import io.github.landrindkjuice.lazy.feature.drawer.LazyDrawerContent
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
import io.github.landrindkjuice.lazy.navigation.LazyBottomSheetSceneStrategy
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
 * Lazy 根壳（交互统一：照 Google 官方 nav3-recipes 范式）：
 * - 唯一返回栈 `rememberNavBackStack` 同时承载页面、模型底部弹层（BottomSheet 场景）与对话框（Dialog 场景）。
 * - 所有关闭路径（侧滑返回、返回键、点遮罩、下滑关闭、内容按钮关闭）全部汇聚到同一个 `onBack`（`backStack.removeLastOrNull()`）。
 * - 过渡与预测返回 100% 用 `NavDisplay` 官方默认配对（不自定义曲线/进度交接），「减少动态」开启时三处统一瞬时切换。
 * - 抽屉用 M3 `ModalNavigationDrawer` 固定默认手势 + 带 `drawerState` 的 `ModalDrawerSheet`（官方 `DrawerPredictiveBackHandler` 自管返回关抽屉）。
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
    onAppearanceEvent: (AppearanceEvent) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    LaunchedEffect(scheme.background.red > 0.5f, view) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = scheme.background.red > 0.5f
            controller.isAppearanceLightNavigationBars = scheme.background.red > 0.5f
        }
    }

    val backStack = rememberNavBackStack(LazyRoute.Chat)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val popBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    // 所有页面/弹层跳转的唯一入口：关闭抽屉并原子更新同一个 backStack
    val goRoute: (LazyRoute) -> Unit = { route ->
        scope.launch { drawerState.close() }
        if (route == LazyRoute.Chat) {
            if (backStack.size > 1) backStack.removeAll { it != LazyRoute.Chat }
        } else if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    val sheetStrategy = remember { LazyBottomSheetSceneStrategy<NavKey>() }
    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                drawerContainerColor = scheme.surfaceContainerLow,
            ) {
                LazyDrawerContent(
                    state = chatState,
                    onEvent = onChatEvent,
                    onNavigate = goRoute,
                    modifier = Modifier.weight(1f),
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = popBack,
            sceneStrategies = listOf(sheetStrategy, dialogStrategy),
            transitionSpec = if (appearanceSpec.reducedMotion) {
                { ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None) }
            } else {
                defaultTransitionSpec<NavKey>()
            },
            popTransitionSpec = if (appearanceSpec.reducedMotion) {
                { ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None) }
            } else {
                defaultPopTransitionSpec<NavKey>()
            },
            predictivePopTransitionSpec = if (appearanceSpec.reducedMotion) {
                { ContentTransform(targetContentEnter = EnterTransition.None, initialContentExit = ExitTransition.None) }
            } else {
                defaultPredictivePopTransitionSpec<NavKey>()
            },
            entryProvider = entryProvider<NavKey> {
                entry<LazyRoute.Chat> {
                    ChatShellScreen(
                        state = chatState,
                        appearance = appearanceSpec,
                        onEvent = onChatEvent,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = goRoute,
                    )
                }
                entry<LazyRoute.Files> {
                    DualFileScreen(
                        state = chatState,
                        appearance = appearanceSpec,
                        onEvent = onChatEvent,
                        onBack = popBack,
                        onSendToChat = { goRoute(LazyRoute.Chat) },
                    )
                }
                entry<LazyRoute.Appearance> {
                    AppearanceScreen(
                        spec = appearanceSpec,
                        onAppearanceEvent = onAppearanceEvent,
                        onBack = popBack,
                        onOpenPaletteDialog = { goRoute(LazyRoute.PaletteDialog) },
                    )
                }
                entry<LazyRoute.ModelSheet>(
                    metadata = LazyBottomSheetSceneStrategy.bottomSheet(),
                ) {
                    ModelSheetContent(
                        state = chatState,
                        onEvent = onChatEvent,
                    )
                }
                entry<LazyRoute.SearchDialog>(
                    metadata = DialogSceneStrategy.dialog(),
                ) {
                    SearchDialogContent(
                        state = chatState,
                        onSelectSession = { title ->
                            onChatEvent(ShellEvent.SelectSession(title))
                            goRoute(LazyRoute.Chat)
                        },
                        onClose = popBack,
                    )
                }
                entry<LazyRoute.PaletteDialog>(
                    metadata = DialogSceneStrategy.dialog(),
                ) {
                    PaletteDialogContent(
                        spec = appearanceSpec,
                        onAppearanceEvent = onAppearanceEvent,
                        onClose = popBack,
                    )
                }
            },
        )
    }
}
