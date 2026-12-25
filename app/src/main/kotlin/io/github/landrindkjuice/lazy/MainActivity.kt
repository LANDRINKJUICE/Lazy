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
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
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
import io.github.landrindkjuice.lazy.ui.design.LazyTheme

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
 * Lazy 根壳（上游成熟导航引擎 + M3 原生弹层自管 + 玻璃材质保留）：
 * - **导航与侧滑返回**：使用上游 `miuix-nav` `NavDisplay`（KernelSU / Eta 同款引擎），过渡与跟手全部采用库内置
 *   `NavTransitions.MiuixDefault` 与 `entry(swipeDismiss = ...)`，零手写动画曲线与手势代码；
 *   子页开启横向跟手推出返回（`LeftToRight`），根页 `None`。
 * - **抽屉不跟侧滑返回抢手势**：抽屉固定 `gesturesEnabled = false` 不占左缘手势，点左上菜单打开；
 *   打开后由 M3 带 `drawerState` 的 `ModalDrawerSheet` 自管返回关闭、点遮罩关闭与点条目跳转关闭。
 * - **弹层不触发页面转场**：模型底部弹层用根层 M3 `ModalBottomSheet`（本地业务布尔驱动，独立窗口自管关闭手势），
 *   搜索/调色盘/附件来源用各组件内 M3 `AlertDialog` 本地自管；开关弹层绝不改动导航栈，底层页面原地不动。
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

    // miuix 内置可保存返回栈（T 显式指定为 LazyRoute 密封层级，保证序列化器覆盖全部三个子类型）
    val backStack = rememberNavBackStack<LazyRoute>(LazyRoute.Chat)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // 官方系统图片选择器：结果回来只追加附件数据，不动导航栈、不触发页面跳转
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            onChatEvent(ShellEvent.AddAttachment(queryImageDisplayName(context, uri)))
        }
    }

    val popBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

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
        gesturesEnabled = false,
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
                effects = NavDisplayEffects(cornerClipRadius = rememberNavSystemCornerRadius()),
            ) {
                entry<LazyRoute.Chat>(swipeDismiss = NavSwipeDirection.None) { _ ->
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
                entry<LazyRoute.Files>(swipeDismiss = NavSwipeDirection.LeftToRight) { _ ->
                    DualFileScreen(
                        state = chatState,
                        appearance = appearanceSpec,
                        onEvent = onChatEvent,
                        onBack = popBack,
                        onSendToChat = { goPage(LazyRoute.Chat) },
                    )
                }
                entry<LazyRoute.Appearance>(swipeDismiss = NavSwipeDirection.LeftToRight) { _ ->
                    AppearanceScreen(
                        spec = appearanceSpec,
                        onAppearanceEvent = onAppearanceEvent,
                        onBack = popBack,
                    )
                }
            }

            // 根层模型底部弹层：原地覆盖在当前页面之上，不切换导航栈，底层页面不动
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
