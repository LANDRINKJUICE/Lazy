package io.github.landrindkjuice.lazy.feature.chat

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 壳子 ViewModel：只持有 StateFlow 并把事件转发给纯函数 [ShellReducer]。
 */
class ChatShellViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ShellReducer.initialState())
    val uiState: StateFlow<ShellUiState> = _uiState.asStateFlow()

    fun onEvent(event: ShellEvent) {
        _uiState.update { current -> ShellReducer.reduce(current, event) }
    }
}
