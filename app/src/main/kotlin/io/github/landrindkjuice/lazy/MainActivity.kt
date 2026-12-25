package io.github.landrindkjuice.lazy

import android.app.Activity
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceViewModel
import io.github.landrindkjuice.lazy.feature.chat.ChatShellScreen
import io.github.landrindkjuice.lazy.feature.chat.ChatShellViewModel
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.feature.drawer.ShellDrawerOverlay
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
import io.github.landrindkjuice.lazy.feature.appearance.AppearanceScreen
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.design.LazyTheme
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LazyShellApp()
        }
    }
}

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
    onAppearanceEvent: (io.github.landrindkjuice.lazy.core.model.AppearanceEvent) -> Unit,
) {
    val colors = LocalLazyColors.current

    // 同步系统状态栏/导航栏图标深浅色（纯视觉跟随主题）
    val view = LocalView.current
    LaunchedEffect(colors.isDark, view) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = !colors.isDark
            controller.isAppearanceLightNavigationBars = !colors.isDark
        }
    }

    // 页面级返回：预测性返回（AndroidX 官方 API）与普通返回互斥互补，且都无条件组合，只用 enabled 参数控制
    val pageBackEnabled = chatState.overlayCount == 0 &&
        chatState.route != LazyRoute.Chat
    val predictiveActive = pageBackEnabled &&
        appearanceSpec.isPredictiveBackEffective &&
        !appearanceSpec.reducedMotion

    var backProgress by remember { mutableFloatStateOf(0f) }
    var backDirection by remember { mutableFloatStateOf(1f) }

    PredictiveBackHandler(enabled = predictiveActive) { events ->
        try {
            backProgress = 0f
            events.collect { event ->
                backProgress = event.progress.coerceIn(0f, 1f)
                backDirection = if (event.swipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
            }
            backProgress = 0f
            onChatEvent(ShellEvent.Back)
        } catch (c: CancellationException) {
            backProgress = 0f
            throw c
        }
    }

    BackHandler(enabled = pageBackEnabled && !predictiveActive) {
        onChatEvent(ShellEvent.Back)
    }

    // 弹层/抽屉返回优先级最高（与页面 handler 启用条件互斥）
    BackHandler(enabled = chatState.overlayCount > 0) {
        onChatEvent(ShellEvent.Back)
    }

    val animatedBackProgress by animateFloatAsState(
        targetValue = backProgress,
        animationSpec = if (appearanceSpec.reducedMotion) snap() else tween(durationMillis = 160),
        label = "predictiveBackProgress",
    )

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f - 0.08f * animatedBackProgress
                    scaleX = s
                    scaleY = s
                    translationX = backDirection * size.width * 0.2f * animatedBackProgress
                    alpha = 1f - 0.12f * animatedBackProgress
                },
        ) {
            when (chatState.route) {
                LazyRoute.Chat -> ChatShellScreen(
                    state = chatState,
                    appearance = appearanceSpec,
                    onEvent = onChatEvent,
                )
                LazyRoute.Files -> DualFileScreen(
                    state = chatState,
                    appearance = appearanceSpec,
                    onEvent = onChatEvent,
                )
                LazyRoute.Appearance -> AppearanceScreen(
                    spec = appearanceSpec,
                    colorPickerOpen = chatState.colorPickerOpen,
                    onColorPickerOpenChange = { onChatEvent(ShellEvent.SetColorPickerOpen(it)) },
                    onAppearanceEvent = onAppearanceEvent,
                    onShellEvent = onChatEvent,
                )
            }
        }

        if (chatState.drawerOpen) {
            ShellDrawerOverlay(state = chatState, onEvent = onChatEvent)
        }
    }
}
