package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
 * 侧边抽屉宏观组装（M3 官方组件自管弹窗）：
 * 搜索对话框由本地 `AlertDialog` 原地自管（独立窗口处理返回/点外关闭，不进页面导航栈、不触发页面转场）；
 * 「模型」入口回调由外层打开根层模型底部弹层。
 */
@Composable
fun LazyDrawerContent(
    state: ShellUiState,
    currentBaseRoute: LazyRoute,
    onEvent: (ShellEvent) -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    onOpenModelPanel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    var searchOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth().fillMaxHeight()) {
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
                onClick = onOpenModelPanel,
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
                        onClick = { searchOpen = true },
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

    if (searchOpen) {
        val searchState = rememberTextFieldState()
        val query = searchState.text.toString().trim()
        val matched = if (query.isEmpty()) state.sessions else state.sessions.filter { it.contains(query, ignoreCase = true) }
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
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = LazyDim.modelListMaxHeight)) {
                        items(items = matched, key = { it }) { title ->
                            ListItem(
                                headlineContent = { Text(title) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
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
                TextButton(onClick = { searchOpen = false }) { Text("关闭") }
            },
        )
    }
}
