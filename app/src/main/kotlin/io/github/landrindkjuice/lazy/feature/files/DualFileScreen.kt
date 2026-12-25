package io.github.landrindkjuice.lazy.feature.files

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.FileItem
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellReducer
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.components.PixelIcon
import io.github.landrindkjuice.lazy.ui.components.PixelText
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox

/**
 * MT 管理器三段式双栏布局（假文件数据壳子）。
 * 结构参考用户 MT2 实机截图：顶部单条共享路径栏 + 直接列文件的双栏 + 底部 5 等分图标栏。
 */
@Composable
fun DualFileScreen(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LazyColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.px(192))
                .padding(horizontal = LazyDim.s4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(LazyDim.h40).clickable { onEvent(ShellEvent.Back) },
                contentAlignment = Alignment.Center,
            ) {
                PixelIcon(R.drawable.ic_px_arrow_left, contentDescription = "返回会话", modifier = Modifier.size(LazyDim.iconLg))
            }
            PixelText(
                text = state.currentPath,
                modifier = Modifier.weight(1f).padding(horizontal = LazyDim.s2),
                maxLines = 1,
                title = true,
            )
            Box(
                modifier = Modifier.size(LazyDim.h40),
                contentAlignment = Alignment.Center,
            ) {
                PixelIcon(R.drawable.ic_px_more_vertical, contentDescription = "更多", modifier = Modifier.size(LazyDim.iconLg))
            }
        }
        PixelRuleH()

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            FilePane(
                side = ShellUiState.SIDE_LEFT,
                files = state.leftFiles,
                selectedKeys = state.selectedFileKeys,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(LazyDim.border)
                    .background(LazyColors.Ink),
            )
            FilePane(
                side = ShellUiState.SIDE_RIGHT,
                files = state.rightFiles,
                selectedKeys = state.selectedFileKeys,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
        }

        PixelRuleH()
        Row(modifier = Modifier.fillMaxWidth().height(LazyDim.h56)) {
            BottomCell(
                iconRes = R.drawable.ic_px_chevron_left,
                desc = "返回",
                modifier = Modifier.weight(1f),
            ) { onEvent(ShellEvent.Back) }
            BottomCell(
                iconRes = R.drawable.ic_px_chevron_right,
                desc = "切换焦点栏",
                modifier = Modifier.weight(1f),
            ) {
                onEvent(
                    ShellEvent.FocusPane(
                        if (state.focusSide == ShellUiState.SIDE_LEFT) ShellUiState.SIDE_RIGHT else ShellUiState.SIDE_LEFT,
                    ),
                )
            }
            BottomCell(
                iconRes = R.drawable.ic_px_plus,
                desc = "快速选择",
                modifier = Modifier.weight(1f),
            ) {
                if (state.selectedFileKeys.isEmpty()) {
                    val first = (if (state.focusSide == ShellUiState.SIDE_LEFT) state.leftFiles else state.rightFiles)
                        .firstOrNull { !it.isUp }
                    if (first != null) onEvent(ShellEvent.ToggleFile(ShellReducer.fileKey(state.focusSide, first.name)))
                }
            }
            BottomCell(
                iconRes = R.drawable.ic_px_repeat,
                desc = "复制选中文件到对面栏",
                modifier = Modifier.weight(1f),
            ) { onEvent(ShellEvent.CopySelectedToOtherSide) }
            BottomCell(
                iconRes = R.drawable.ic_px_arrow_up,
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
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlight) LazyColors.Main else LazyColors.Surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(iconRes, contentDescription = desc, modifier = Modifier.size(LazyDim.iconLg))
    }
}

@Composable
private fun FilePane(
    side: String,
    files: List<FileItem>,
    selectedKeys: Set<String>,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxHeight()) {
        items(items = files, key = { it.name }) { item ->
            val key = ShellReducer.fileKey(side, item.name)
            val selected = key in selectedKeys
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LazyDim.h56)
                    .background(if (selected) LazyColors.Main else LazyColors.Bg)
                    .clickable {
                        onEvent(ShellEvent.FocusPane(side))
                        if (!item.isUp) onEvent(ShellEvent.ToggleFile(key))
                    }
                    .padding(horizontal = LazyDim.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(LazyDim.h40)
                        .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border),
                    contentAlignment = Alignment.Center,
                ) {
                    PixelIcon(
                        resId = if (item.isFolder) R.drawable.ic_px_folder else R.drawable.ic_px_file,
                        contentDescription = null,
                        modifier = Modifier.size(LazyDim.iconLg),
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = LazyDim.s2),
                ) {
                    PixelText(
                        text = item.name,
                        maxLines = 1,
                    )
                    if (item.subInfo.isNotEmpty()) {
                        PixelText(
                            text = item.subInfo,
                            muted = !selected,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelRuleH() {
    Box(modifier = Modifier.fillMaxWidth().height(LazyDim.border).background(LazyColors.Ink))
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun DualFileScreenPreview() {
    DualFileScreen(state = ShellReducer.initialState(), onEvent = {})
}
