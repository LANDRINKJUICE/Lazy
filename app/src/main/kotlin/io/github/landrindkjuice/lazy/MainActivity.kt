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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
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
import io.github.landrindkjuice.lazy.feature.drawer.LazyDrawerContent
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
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
 * 分层交互契约（清晰互不跨层触发）：
 * - **页面导航层**（Navigation3 `NavDisplay` + `rememberNavBackStack`）：只管理 `Chat`、`Files`、`Appearance` 三个整页。
 *   页面过渡统一为有限时长横向推入推出（普通返回与预测返回同一工厂），只有进出页面才动 `backStack`。
 * - **弹窗/弹层浮层**（M3 原生组件原地自管）：模型底部弹层挂在根层 `ModalBottomSheet`（由 `modelPanelOpen` 布尔驱动），
 *   搜索/附件来源/调色盘由各组件内部本地 `AlertDialog` 驱动。所有弹层在自己的窗口内处理返回/手势/点外关闭，
 *   **绝不修改 `backStack`，因此开关弹层时底层页面原地不动、零转场、零跨层干扰**。
 * - **侧边抽屉**（M3 `ModalNavigationDrawer`）：固定默认手势参数（不动态切换），使用带 `drawerState` 的 `ModalDrawerSheet`
 *   由官方接管抽屉的返回与预测返回。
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

    // 官方系统图片选择器：结果回来只追加附件数据，不修改导航栈、不触发页面跳转
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            onChatEvent(ShellEvent.AddAttachment(queryImageDisplayName(context, uri)))
        }
    }

    val popBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    // 只处理三个整页的路由跳转；所有切换一次性同步修改列表
    val goPage: (LazyRoute) -> Unit = { route ->
        scope.launch { drawerState.close() }
        if (route == LazyRoute.Chat) {
            if (backStack.size > 1) backStack.removeAll { it != LazyRoute.Chat }
        } else if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                drawerContainerColor = scheme.surfaceContainerLow,
            ) {
                LazyDrawerContent(
                    state = chatState,
                    currentBaseRoute = backStack.lastOrNull() as? LazyRoute ?: LazyRoute.Chat,
                    onEvent = onChatEvent,
                    onNavigate = goPage,
                    onOpenModelPanel = {
                        onChatEvent(ShellEvent.SetModelPanelOpen(true))
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.fillMaxSize(),
                onBack = popBack,
                transitionSpec = { LazyTransitions.forward(appearanceSpec.reducedMotion) },
                popTransitionSpec = { LazyTransitions.pop(appearanceSpec.reducedMotion) },
                predictivePopTransitionSpec = { LazyTransitions.pop(appearanceSpec.reducedMotion) },
                entryProvider = entryProvider<NavKey> {
                    entry<LazyRoute.Chat> {
                        ChatShellScreen(
                            state = chatState,
                            appearance = appearanceSpec,
                            onEvent = onChatEvent,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onNavigate = goPage,
                            onPickImage = {
                                pickImageLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                        )
                    }
                    entry<LazyRoute.Files> {
                        DualFileScreen(
                            state = chatState,
                            appearance = appearanceSpec,
                            onEvent = onChatEvent,
                            onBack = popBack,
                            onSendToChat = { goPage(LazyRoute.Chat) },
                        )
                    }
                    entry<LazyRoute.Appearance> {
                        AppearanceScreen(
                            spec = appearanceSpec,
                            onAppearanceEvent = onAppearanceEvent,
                            onBack = popBack,
                        )
                    }
                },
            )

            // 根层模型底部弹层：原地覆盖在任何当前页面之上，不切换 backStack，底层页面不动
            if (chatState.modelPanelOpen) {
                ModalBottomSheet(
                    onDismissRequest = { onChatEvent(ShellEvent.SetModelPanelOpen(false)) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = scheme.surfaceContainerLow,
                ) {
                    ModelSheetContent(
                        state = chatState,
                        onEvent = onChatEvent,
                    )
                }
            }
        }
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
