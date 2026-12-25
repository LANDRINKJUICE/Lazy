package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
 * 侧边抽屉宏观组装（全部 M3 官方容器与组件）：
 * 平滑矢量太极圆角品牌块 + Lazy 字标 → 带图标整齐快捷入口三行（文件/模型/外观）→
 * 分隔线与会话列表（官方选中胶囊，选中态与当前路由同步）→ 底部独立 Surface 操作栏（搜索对话 + 设置）。
 */
@Composable
fun LazyDrawerContent(
    state: ShellUiState,
    currentBaseRoute: LazyRoute,
    onEvent: (ShellEvent) -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth().fillMaxHeight()) {
        // 品牌区：白底圆角色块衬平滑矢量太极 + Lazy 字标
        ListItem(
            headlineContent = { Text("Lazy", style = MaterialTheme.typography.headlineSmall) },
            leadingContent = {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    modifier = Modifier.size(LazyDim.brandIconSize),
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.ic_lz_taiji),
                            contentDescription = "Lazy",
                            modifier = Modifier.size(LazyDim.brandIconSize),
                        )
                    }
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
        )

        // 快捷入口区：三行带图标的 M3 导航项，图标与文字起点严格对齐
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyDim.itemSpacing),
        ) {
            NavigationDrawerItem(
                label = { Text("文件") },
                selected = currentBaseRoute == LazyRoute.Files,
                onClick = { onNavigate(LazyRoute.Files) },
                icon = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
            )
            NavigationDrawerItem(
                label = { Text("模型") },
                selected = false,
                onClick = { onNavigate(LazyRoute.ModelSheet) },
                icon = { Icon(painterResource(R.drawable.ic_lz_cpu), contentDescription = null) },
            )
            NavigationDrawerItem(
                label = { Text("外观") },
                selected = currentBaseRoute == LazyRoute.Appearance,
                onClick = { onNavigate(LazyRoute.Appearance) },
                icon = { Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null) },
            )
        }

        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))
        HorizontalDivider(modifier = Modifier.padding(horizontal = LazyDim.screenPadding))
        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))

        // 中间会话列表
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = LazyDim.itemSpacing),
        ) {
            items(items = state.sessions, key = { it }) { title ->
                NavigationDrawerItem(
                    label = { Text(title) },
                    selected = currentBaseRoute == LazyRoute.Chat && title == state.currentSession,
                    onClick = {
                        onEvent(ShellEvent.SelectSession(title))
                        onNavigate(LazyRoute.Chat)
                    },
                )
            }
        }

        // 底部独立操作面板
        Surface(color = scheme.surfaceContainer) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
    }
}
