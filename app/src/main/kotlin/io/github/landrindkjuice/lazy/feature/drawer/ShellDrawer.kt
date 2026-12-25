package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.design.LazyDim

/**
 * 抽屉内容（放在 M3 `ModalNavigationDrawer` 的 `ModalDrawerSheet` 中）：
 * 抽屉侧滑开关/拖关/遮罩/预测返回关闭手势全部由 M3 `ModalNavigationDrawer` 自管。
 */
@Composable
fun LazyDrawerContent(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().fillMaxHeight()) {
        Spacer(modifier = Modifier.height(LazyDim.blockSpacing))

        Button(
            onClick = {
                onEvent(ShellEvent.NewSession)
                onNavigate(LazyRoute.Chat)
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.screenPadding),
        ) {
            Icon(painterResource(R.drawable.ic_lz_plus), contentDescription = null)
            Text("新会话")
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(top = LazyDim.itemSpacing),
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

        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(LazyDim.itemSpacing))

        NavigationDrawerItem(
            label = { Text("双栏文件") },
            selected = false,
            onClick = { onNavigate(LazyRoute.Files) },
            icon = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
        )
        NavigationDrawerItem(
            label = { Text("外观主题") },
            selected = false,
            onClick = { onNavigate(LazyRoute.Appearance) },
            icon = { Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null) },
        )
    }
}
