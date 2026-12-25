package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.design.LazyDim

/**
 * 抽屉宏观组装（全部用 M3 官方组件，不手写内部间距）：
 * 顶部「太极图标 + Lazy」品牌行 → 设置快捷入口排（文件/模型/外观）→ 中间会话列表 →
 * 底部「搜索对话」按钮 + 设置图标。毛玻璃模糊背景由外层容器提供。
 */
@Composable
fun LazyDrawerContent(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    onOpenModelPanel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    var searchOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // 1. 品牌区（太极图 + Lazy）
        ListItem(
            headlineContent = { Text("Lazy", style = MaterialTheme.typography.titleLarge) },
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "Lazy",
                    tint = scheme.onSurface,
                    modifier = Modifier.size(LazyDim.brandIconSize),
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
        )

        // 2. 品牌下方的快捷入口（文件就叫「文件」）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyDim.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
        ) {
            OutlinedButton(
                onClick = { onNavigate(LazyRoute.Files) },
                modifier = Modifier.weight(1f),
            ) {
                Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null)
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("文件")
            }
            OutlinedButton(
                onClick = onOpenModelPanel,
                modifier = Modifier.weight(1f),
            ) {
                Icon(painterResource(R.drawable.ic_lz_cpu), contentDescription = null)
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("模型")
            }
            OutlinedButton(
                onClick = { onNavigate(LazyRoute.Appearance) },
                modifier = Modifier.weight(1f),
            ) {
                Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null)
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("外观")
            }
        }

        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))

        // 3. 中间会话列表
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            items(items = state.sessions, key = { it }) { title ->
                NavigationDrawerItem(
                    label = { Text(title) },
                    selected = title == state.currentSession,
                    onClick = {
                        onEvent(ShellEvent.SelectSession(title))
                        onNavigate(LazyRoute.Chat)
                    },
                )
            }
        }

        // 4. 底部：搜索对话按钮 + 设置图标
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { searchOpen = true },
                modifier = Modifier.weight(1f),
            ) {
                Icon(painterResource(R.drawable.ic_lz_search), contentDescription = null)
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("搜索对话")
            }
            IconButton(onClick = { onNavigate(LazyRoute.Appearance) }) {
                Icon(painterResource(R.drawable.ic_lz_settings), contentDescription = "设置")
            }
        }
    }

    if (searchOpen) {
        val searchState = rememberTextFieldState()
        val query = searchState.text.toString().trim()
        val matched = if (query.isEmpty()) {
            state.sessions
        } else {
            state.sessions.filter { it.contains(query, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { searchOpen = false },
            title = { Text("搜索对话") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    OutlinedTextField(
                        state = searchState,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("会话标题") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    LazyColumn(modifier = Modifier.fillMaxWidth().height(LazyDim.modelListMaxHeight)) {
                        items(items = matched, key = { it }) { title ->
                            ListItem(
                                headlineContent = { Text(title) },
                                modifier = Modifier.clickable {
                                    onEvent(ShellEvent.SelectSession(title))
                                    searchOpen = false
                                    onNavigate(LazyRoute.Chat)
                                },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { searchOpen = false }) {
                    Text("关闭")
                }
            },
        )
    }
}
