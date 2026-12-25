package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.design.LazyDim

/**
 * 侧边抽屉宏观组装（M3 官方组件）：
 * 太极 + Lazy 品牌行 → 快捷入口（文件/模型/外观）→ 中间会话列表 → 底部「搜索对话」+ 设置齿轮。
 * 搜索与模型弹层均通过统一路由回调进入返回栈，不在本地维护弹窗 Boolean。
 */
@Composable
fun LazyDrawerContent(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth().fillMaxHeight()) {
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

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyDim.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
        ) {
            item {
                AssistChip(
                    onClick = { onNavigate(LazyRoute.Files) },
                    label = { Text("文件") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
                )
            }
            item {
                AssistChip(
                    onClick = { onNavigate(LazyRoute.ModelSheet) },
                    label = { Text("模型") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_lz_cpu), contentDescription = null) },
                )
            }
            item {
                AssistChip(
                    onClick = { onNavigate(LazyRoute.Appearance) },
                    label = { Text("外观") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null) },
                )
            }
        }

        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = LazyDim.itemSpacing),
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

        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { onNavigate(LazyRoute.SearchDialog) },
                modifier = Modifier.weight(1f),
            ) {
                Icon(painterResource(R.drawable.ic_lz_search), contentDescription = null)
                Spacer(modifier = Modifier.size(LazyDim.itemSpacing))
                Text("搜索对话")
            }
            IconButton(onClick = { onNavigate(LazyRoute.Appearance) }) {
                Icon(painterResource(R.drawable.ic_lz_settings), contentDescription = "设置")
            }
        }
    }
}
