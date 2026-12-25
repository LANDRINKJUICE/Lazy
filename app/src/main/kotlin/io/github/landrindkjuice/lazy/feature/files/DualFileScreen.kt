@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy.feature.files

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.FileItem
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellReducer
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMonoFontFamily

/**
 * MT 三段式双栏宏观布局（共享路径顶栏 + 左右双栏列表 + 底部 5 等分操作栏），
 * 组件与内部排版全部用 M3 官方 TopAppBar / ListItem / VerticalDivider / IconButton 规范。
 */
@Composable
fun DualFileScreen(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    onBack: () -> Unit,
    onSendToChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.currentPath,
                        fontFamily = if (appearance.monoCommands) LazyMonoFontFamily else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_lz_arrow_left), contentDescription = "返回会话")
                    }
                },
            )
        },
        bottomBar = {
            Surface {
                Row(modifier = Modifier.fillMaxWidth().height(LazyDim.bottomBarHeight)) {
                    BottomAction(modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack) {
                            Icon(painterResource(R.drawable.ic_lz_chevron_left), contentDescription = "返回")
                        }
                    }
                    BottomAction(modifier = Modifier.weight(1f)) {
                        IconButton(onClick = {
                            onEvent(ShellEvent.FocusPane(if (state.focusSide == ShellUiState.SIDE_LEFT) ShellUiState.SIDE_RIGHT else ShellUiState.SIDE_LEFT))
                        }) {
                            Icon(painterResource(R.drawable.ic_lz_chevron_right), contentDescription = "切换焦点栏")
                        }
                    }
                    BottomAction(modifier = Modifier.weight(1f)) {
                        IconButton(onClick = {
                            if (state.selectedFileKeys.isEmpty()) {
                                val first = (if (state.focusSide == ShellUiState.SIDE_LEFT) state.leftFiles else state.rightFiles).firstOrNull { !it.isUp }
                                if (first != null) onEvent(ShellEvent.ToggleFile(ShellReducer.fileKey(state.focusSide, first.name)))
                            }
                        }) {
                            Icon(painterResource(R.drawable.ic_lz_check), contentDescription = "快速选择")
                        }
                    }
                    BottomAction(modifier = Modifier.weight(1f)) {
                        IconButton(onClick = { onEvent(ShellEvent.CopySelectedToOtherSide) }) {
                            Icon(painterResource(R.drawable.ic_lz_arrow_right_left), contentDescription = "跨栏复制")
                        }
                    }
                    BottomAction(modifier = Modifier.weight(1f)) {
                        FilledIconButton(onClick = {
                            if (state.selectedFileKeys.isNotEmpty()) {
                                onEvent(ShellEvent.SendSelectedFilesToChat)
                                onSendToChat()
                            }
                        }) {
                            Icon(painterResource(R.drawable.ic_lz_arrow_up), contentDescription = "发给模型")
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            FilePane(
                side = ShellUiState.SIDE_LEFT,
                files = state.leftFiles,
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            VerticalDivider()
            FilePane(
                side = ShellUiState.SIDE_RIGHT,
                files = state.rightFiles,
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun BottomAction(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun FilePane(
    side: String,
    files: List<FileItem>,
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    LazyColumn(modifier = modifier) {
        items(items = files, key = { it.name }) { item ->
            val key = ShellReducer.fileKey(side, item.name)
            val selected = key in state.selectedFileKeys
            ListItem(
                headlineContent = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = if (item.subInfo.isNotEmpty()) {
                    { Text(item.subInfo, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                } else {
                    null
                },
                leadingContent = {
                    Icon(
                        painter = painterResource(if (item.isFolder) R.drawable.ic_lz_folder else R.drawable.ic_lz_file),
                        contentDescription = null,
                    )
                },
                colors = ListItemDefaults.colors(containerColor = if (selected) scheme.secondaryContainer else Color.Transparent, contentColor = scheme.onSurface),
                modifier = Modifier.clickable {
                    onEvent(ShellEvent.FocusPane(side))
                    if (!item.isUp) onEvent(ShellEvent.ToggleFile(key))
                },
            )
        }
    }
}
