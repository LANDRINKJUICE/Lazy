package io.github.landrindkjuice.lazy.feature.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.components.PixelIcon
import io.github.landrindkjuice.lazy.ui.components.PixelText
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox

/**
 * 侧边抽屉（左侧会话列表 + 新会话 + 底部功能入口）。
 * 参考: neobrutalism-components `sheet.tsx` side="left"（2px 右边框、纯背景面板）与 Shadcn Sidebar 菜单项。
 */
@Composable
fun ShellDrawerOverlay(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val drawerW = minOf(maxWidth * 0.8f, LazyDim.px(840))
        Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(drawerW)
                .fillMaxHeight()
                .background(LazyColors.Surface)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = LazyDim.s2),
        ) {
            // 新会话主按钮（纯图标+短词，无解释）
            Row(
                modifier = Modifier
                    .padding(horizontal = LazyDim.s4)
                    .fillMaxWidth()
                    .height(LazyDim.h40)
                    .pixelBox(background = LazyColors.Main, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
                    .clickable { onEvent(ShellEvent.NewSession) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(LazyDim.h32), contentAlignment = Alignment.Center) {
                    PixelIcon(R.drawable.ic_px_plus, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                }
                PixelText(text = "新会话", modifier = Modifier.padding(start = LazyDim.s2))
            }

            Box(modifier = Modifier.height(LazyDim.s3))

            // 会话标题纯文字列表（无图标、无摘要）
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = state.sessions, key = { it }) { title ->
                    val active = title == state.currentSession
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LazyDim.h40)
                            .background(if (active) LazyColors.Main else LazyColors.Surface)
                            .clickable { onEvent(ShellEvent.SelectSession(title)) }
                            .padding(horizontal = LazyDim.s4),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PixelText(text = title, maxLines = 1)
                    }
                }
            }

            PixelRule()
            Column(modifier = Modifier.padding(vertical = LazyDim.s2)) {
                DrawerEntry(iconRes = R.drawable.ic_px_folder, label = "双栏文件") {
                    onEvent(ShellEvent.OpenFiles)
                }
                DrawerEntry(iconRes = R.drawable.ic_px_terminal, label = "终端") {
                    onEvent(ShellEvent.ToggleDrawer)
                }
                DrawerEntry(iconRes = R.drawable.ic_px_settings_2, label = "设置") {
                    onEvent(ShellEvent.ToggleDrawer)
                }
            }
        }
        // 右半部墨黑半透明遮罩：点击关闭抽屉（不发明拖拽手势）
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(LazyColors.Scrim)
                .clickable { onEvent(ShellEvent.ToggleDrawer) },
        )
      }
    }
}

@Composable
private fun DrawerEntry(iconRes: Int, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LazyDim.h40)
            .clickable(onClick = onClick)
            .padding(horizontal = LazyDim.s4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelIcon(iconRes, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
        PixelText(text = label, modifier = Modifier.padding(start = LazyDim.s2))
    }
}

@Composable
private fun PixelRule() {
    Box(modifier = Modifier.fillMaxWidth().height(LazyDim.border).background(LazyColors.Ink))
}
