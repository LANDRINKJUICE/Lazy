@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FiniteAnimationSpec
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceScreen
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceViewModel
import io.github.landrindkjuice.lazy.feature.chat.ChatShellScreen
import io.github.landrindkjuice.lazy.feature.chat.ChatShellViewModel
import io.github.landrindkjuice.lazy.feature.chat.ModelSheetContent
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.feature.dialogs.AttachmentSourceContent
import io.github.landrindkjuice.lazy.feature.dialogs.PaletteDialogContent
import io.github.landrindkjuice.lazy.feature.dialogs.SearchDialogContent
import io.github.landrindkjuice.lazy.feature.drawer.LazyDrawerContent
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
import io.github.landrindkjuice.lazy.navigation.LazyBottomSheetSceneStrategy
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.navigation.LazyTransitions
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
 * Lazy 根壳（单一返回栈 + 全局统一横向过渡 + 官方预测返回统一接管）：
 * - 页面、底部弹层、对话框全部进同一个 `rememberNavBackStack`，关闭统一走 `popBack`（`backStack.removeLastOrNull()`）。
 * - 前进/返回/预测返回过渡统一调 `LazyTransitions` 同一组工厂（每次新建实例，无卡片缩放、无淡入淡出混用）；
 *   系统侧滑预测返回与按钮返回走同一横向轨迹，由 Navigation3 与系统返回机制全局统一接管。
 * - 弹层（模型面板、搜索、调色盘、附件来源）一律走 `goRoute` 入栈，代码中零独立弹窗 Boolean。
 * - 抽屉固定官方默认手势 + 带 `drawerState` 的 `ModalDrawerSheet`（M3 原生返回与预测返回关抽屉）。
 */
@Composable
fun LazyShellApp(
    chatViewModel: ChatShellViewModel = viewModel(),
) {
    val context = LocalContext.current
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
    val context = LocalContext.current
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

    // 官方系统图片选择器（Activity Result API，无需相册权限）
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val name = queryImageDisplayName(context, uri)
            onChatEvent(ShellEvent.AddAttachment(name))
            if (backStack.size > 1) backStack.removeAll { it != LazyRoute.Chat }
        }
    }

    val popBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    val overlayRoutes = remember {
        listOf<LazyRoute>(LazyRoute.ModelSheet, LazyRoute.SearchDialog, LazyRoute.PaletteDialog, LazyRoute.AttachmentDialog)
    }

    // 所有跳转的唯一入口（同步块内对 backStack 的多次修改由 Compose Snapshot 在同一帧合并提交为一次状态切换）
    val goRoute: (LazyRoute) -> Unit = { route ->
        scope.launch { drawerState.close() }
        when (route) {
            LazyRoute.Chat -> {
                if (backStack.size > 1) backStack.removeAll { it != LazyRoute.Chat }
            }
            in overlayRoutes -> {
                if (backStack.lastOrNull() != route) {
                    if (backStack.lastOrNull() in overlayRoutes) backStack.removeLastOrNull()
                    backStack.add(route)
                }
            }
            else -> {
                if (backStack.lastOrNull() != route) {
                    while (backStack.isNotEmpty() && backStack.last() in overlayRoutes) {
                        backStack.removeLastOrNull()
                    }
                    if (backStack.lastOrNull() != route) backStack.add(route)
                }
            }
        }
    }

    val currentBaseRoute = backStack.filterIsInstance<LazyRoute>().lastOrNull { it !in overlayRoutes } ?: LazyRoute.Chat
    val spatialSpec: FiniteAnimationSpec<IntOffset> = MaterialTheme.motionScheme.defaultSpatialSpec()
    val reducedMotion = appearanceSpec.reducedMotion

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
                    currentBaseRoute = currentBaseRoute,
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
            transitionSpec = { LazyTransitions.forward(spatialSpec, reducedMotion) },
            popTransitionSpec = { LazyTransitions.pop(spatialSpec, reducedMotion) },
            predictivePopTransitionSpec = { LazyTransitions.pop(spatialSpec, reducedMotion) },
            entryProvider = androidx.navigation3.runtime.entryProvider<NavKey> {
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
                entry<LazyRoute.AttachmentDialog>(
                    metadata = DialogSceneStrategy.dialog(),
                ) {
                    AttachmentSourceContent(
                        onPickFolder = { goRoute(LazyRoute.Files) },
                        onPickImage = {
                            popBack()
                            pickImageLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    )
                }
            },
        )
    }
}

/** 读取用户选中图片的真实文件名；读取失败记录警告并回退可见标识，不静默失败。 */
private fun queryImageDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        } ?: fallbackAttachmentLabel(uri)
    } catch (e: Exception) {
        Log.w("LazyAttachment", "读取选中图片文件名失败 uri=$uri，使用回退名称", e)
        fallbackAttachmentLabel(uri)
    }
}

private fun fallbackAttachmentLabel(uri: Uri): String =
    "图片_" + (uri.lastPathSegment?.takeLast(6) ?: "附件")
