package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.components.LazyButton
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.components.LazyText
import io.github.landrindkjuice.lazy.ui.components.LazyTextRole
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

/**
 * Lazy 侧边抽屉（仅保留真实可到达的导航入口：新会话、会话列表、双栏文件、外观主题；零假占位）。
 */
@Composable
fun ShellDrawerOverlay(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val drawerW = minOf(maxWidth * 0.8f, LazyDim.drawerMaxWidth)
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(drawerW)
                    .fillMaxHeight()
                    .background(colors.surface)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Box(modifier = Modifier.padding(horizontal = LazyDim.s4).padding(top = LazyDim.s4)) {
                    LazyButton(
                        onClick = { onEvent(ShellEvent.NewSession) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LazyIcon(R.drawable.ic_lz_plus, contentDescription = null, size = LazyDim.iconSm, tint = colors.onAccent)
                        LazyText(text = "新会话", color = colors.onAccent, medium = true)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = LazyDim.s3)
                        .padding(top = LazyDim.s4),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                ) {
                    items(items = state.sessions, key = { it }) { title ->
                        val active = title == state.currentSession
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(LazyDim.rowH)
                                .clip(shapes.md)
                                .background(if (active) colors.accentSoft else Color.Transparent)
                                .clickable { onEvent(ShellEvent.SelectSession(title)) }
                                .padding(horizontal = LazyDim.s3),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LazyText(
                                text = title,
                                role = LazyTextRole.SM,
                                medium = active,
                                modifier = Modifier.weight(1f),
                            )
                            if (active) {
                                Box(modifier = Modifier.size(LazyDim.s1_5).clip(CircleShape).background(colors.accent))
                            }
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().height(LazyDim.hairline).background(colors.border))
                Column(modifier = Modifier.padding(vertical = LazyDim.s2, horizontal = LazyDim.s2)) {
                    DrawerNavItem(iconRes = R.drawable.ic_lz_folder, label = "双栏文件") {
                        onEvent(ShellEvent.OpenFiles)
                    }
                    DrawerNavItem(iconRes = R.drawable.ic_lz_palette, label = "外观主题") {
                        onEvent(ShellEvent.OpenAppearance)
                    }
                }
            }

            // 右侧半透明遮罩，点击关闭抽屉
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.scrim)
                    .clickable { onEvent(ShellEvent.ToggleDrawer) },
            )
        }
    }
}

@Composable
private fun DrawerNavItem(iconRes: Int, label: String, onClick: () -> Unit) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LazyDim.rowH)
            .clip(shapes.md)
            .clickable(onClick = onClick)
            .padding(horizontal = LazyDim.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LazyIcon(iconRes, contentDescription = null, size = LazyDim.iconMd, tint = colors.textSecondary)
        LazyText(text = label, role = LazyTextRole.SM, modifier = Modifier.padding(start = LazyDim.s3))
    }
}
