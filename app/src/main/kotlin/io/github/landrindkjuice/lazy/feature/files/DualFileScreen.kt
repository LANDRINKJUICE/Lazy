package io.github.landrindkjuice.lazy.feature.files

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.FileItem
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellReducer
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.components.LazyText
import io.github.landrindkjuice.lazy.ui.components.LazyTextRole
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors

/**
 * MT 管理器三段式双栏布局（结构保留：顶部单条共享路径栏 + 直接列文件的双栏 + 底部 5 等分图标栏）。
 * 视觉皮肤统一使用 Lazy 极简未来 token 与 Lucide 细线图标。
 */
@Composable
fun DualFileScreen(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.topBarHeight)
                .padding(horizontal = LazyDim.s3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopSmallButton(iconRes = R.drawable.ic_lz_arrow_left, desc = "返回会话") {
                onEvent(ShellEvent.Back)
            }
            LazyText(
                text = state.currentPath,
                role = LazyTextRole.SM,
                mono = appearance.monoCommands,
                medium = true,
                modifier = Modifier.weight(1f).padding(horizontal = LazyDim.s2),
            )
            // 对称占位，保持路径文字居中节奏
            Box(modifier = Modifier.size(LazyDim.iconSlot))
        }
        HairLine()

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            FilePane(
                side = ShellUiState.SIDE_LEFT,
                files = state.leftFiles,
                selectedKeys = state.selectedFileKeys,
                mono = appearance.monoCommands,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
            Box(modifier = Modifier.fillMaxHeight().width(LazyDim.hairline).background(colors.border))
            FilePane(
                side = ShellUiState.SIDE_RIGHT,
                files = state.rightFiles,
                selectedKeys = state.selectedFileKeys,
                mono = appearance.monoCommands,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
        }

        HairLine()
        Row(modifier = Modifier.fillMaxWidth().height(LazyDim.rowH).background(colors.surface)) {
            BottomCell(iconRes = R.drawable.ic_lz_chevron_left, desc = "返回", modifier = Modifier.weight(1f)) {
                onEvent(ShellEvent.Back)
            }
            BottomCell(iconRes = R.drawable.ic_lz_chevron_right, desc = "切换焦点栏", modifier = Modifier.weight(1f)) {
                onEvent(ShellEvent.FocusPane(if (state.focusSide == ShellUiState.SIDE_LEFT) ShellUiState.SIDE_RIGHT else ShellUiState.SIDE_LEFT))
            }
            BottomCell(iconRes = R.drawable.ic_lz_check, desc = "快速选择", modifier = Modifier.weight(1f)) {
                if (state.selectedFileKeys.isEmpty()) {
                    val first = (if (state.focusSide == ShellUiState.SIDE_LEFT) state.leftFiles else state.rightFiles)
                        .firstOrNull { !it.isUp }
                    if (first != null) onEvent(ShellEvent.ToggleFile(ShellReducer.fileKey(state.focusSide, first.name)))
                }
            }
            BottomCell(iconRes = R.drawable.ic_lz_arrow_right_left, desc = "复制到对面栏", modifier = Modifier.weight(1f)) {
                onEvent(ShellEvent.CopySelectedToOtherSide)
            }
            BottomCell(
                iconRes = R.drawable.ic_lz_arrow_up,
                desc = "发给模型",
                modifier = Modifier.weight(1f),
                highlight = true,
            ) { onEvent(ShellEvent.SendSelectedFilesToChat) }
        }
    }
}

@Composable
private fun RowScope.BottomCell(
    iconRes: Int,
    desc: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = LocalLazyColors.current
    Box(
        modifier = modifier.fillMaxHeight().clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (highlight) {
            Box(
                modifier = Modifier
                    .size(LazyDim.h9)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                LazyIcon(iconRes, contentDescription = desc, size = LazyDim.iconMd, tint = colors.onAccent)
            }
        } else {
            LazyIcon(iconRes, contentDescription = desc, size = LazyDim.iconMd)
        }
    }
}

@Composable
private fun FilePane(
    side: String,
    files: List<FileItem>,
    selectedKeys: Set<String>,
    mono: Boolean,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current
    LazyColumn(modifier = modifier.fillMaxHeight()) {
        items(items = files, key = { it.name }) { item ->
            val key = ShellReducer.fileKey(side, item.name)
            val selected = key in selectedKeys
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LazyDim.fileRowH)
                    .background(if (selected) colors.accentSoft else Color.Transparent)
                    .clickable {
                        onEvent(ShellEvent.FocusPane(side))
                        if (!item.isUp) onEvent(ShellEvent.ToggleFile(key))
                    }
                    .padding(horizontal = LazyDim.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyIcon(
                    resId = if (item.isFolder) R.drawable.ic_lz_folder else R.drawable.ic_lz_file,
                    contentDescription = null,
                    size = LazyDim.iconMd,
                    tint = if (selected) colors.accent else colors.textSecondary,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = LazyDim.s2),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                ) {
                    LazyText(text = item.name, role = LazyTextRole.SM, mono = mono, maxLines = 1)
                    if (item.subInfo.isNotEmpty()) {
                        LazyText(text = item.subInfo, role = LazyTextRole.XS, mono = mono, color = colors.textSecondary, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopSmallButton(iconRes: Int, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(LazyDim.iconSlot).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(iconRes, contentDescription = desc, size = LazyDim.iconMd)
    }
}

@Composable
private fun HairLine() {
    Box(modifier = Modifier.fillMaxWidth().height(LazyDim.hairline).background(LocalLazyColors.current.border))
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun DualFileScreenPreview() {
    DualFileScreen(state = ShellReducer.initialState(), appearance = AppearanceSpec(), onEvent = {})
}
