package io.github.landrindkjuice.lazy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.landrindkjuice.lazy.feature.chat.ChatShellScreen
import io.github.landrindkjuice.lazy.feature.chat.ChatShellViewModel
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.drawer.ShellDrawerOverlay
import io.github.landrindkjuice.lazy.feature.files.DualFileScreen
import io.github.landrindkjuice.lazy.navigation.LazyRoute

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
fun LazyShellApp(viewModel: ChatShellViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.overlayCount > 0 || state.route != LazyRoute.Chat) {
        viewModel.onEvent(ShellEvent.Back)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.route) {
            LazyRoute.Chat -> ChatShellScreen(state = state, onEvent = viewModel::onEvent)
            LazyRoute.Files -> DualFileScreen(state = state, onEvent = viewModel::onEvent)
        }
        if (state.drawerOpen) {
            ShellDrawerOverlay(state = state, onEvent = viewModel::onEvent)
        }
    }
}
