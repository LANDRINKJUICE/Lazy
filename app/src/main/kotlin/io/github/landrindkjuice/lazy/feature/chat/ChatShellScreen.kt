package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.ui.components.PixelIcon
import io.github.landrindkjuice.lazy.ui.components.PixelText
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyType
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox

/**
 * 会话首页 UI 壳子（本地假数据、真实流式布局形态，不接网络/Linux）。
 */
@Composable
fun ChatShellScreen(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val inputFieldState = rememberTextFieldState()

    LaunchedEffect(state.currentEntries.size, state.currentSession, state.route) {
        if (state.currentEntries.isNotEmpty()) {
            listState.scrollToItem(state.currentEntries.size - 1)
        }
    }

    val doSend: () -> Unit = {
        val text = inputFieldState.text.toString()
        if (text.trim().isNotEmpty()) {
            onEvent(ShellEvent.SendMessage(text))
            inputFieldState.clearText()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LazyColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // 1. 顶栏：左抽屉方钮 + 中间会话选择器条 + 右扩展方钮
        TopBar(state = state, onEvent = onEvent)

        // 2. 聊天流 / 空态宠物
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (state.currentEntries.isEmpty()) {
                PetEmptyView()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = LazyDim.s4),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.s3),
                ) {
                    items(items = state.currentEntries, key = { it.id }) { entry ->
                        when (entry) {
                            is ChatEntry.UserBubble -> UserBubbleItem(entry)
                            is ChatEntry.AgentTurn -> AgentTurnItem(entry, state, onEvent)
                        }
                    }
                }
            }
        }

        // 3. 底部：模型面板（展开时）+ 横滑纯图标快捷栏 + 输入框
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = LazyDim.s4, vertical = LazyDim.s2),
            verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
        ) {
            if (state.modelPanelOpen) {
                ModelPanel(state = state, onEvent = onEvent)
            }
            QuickStrip(state = state, onEvent = onEvent)
            InputBar(
                state = state,
                inputFieldState = inputFieldState,
                onSend = doSend,
                onEvent = onEvent,
            )
        }
    }
}

@Composable
private fun TopBar(state: ShellUiState, onEvent: (ShellEvent) -> Unit) {
    val barPlusGap = LazyDim.h40 + LazyDim.s1
    val offsetPx = with(LocalDensity.current) { barPlusGap.roundToPx() }
    val screenWidthDpValue = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    val maxPopupDp = androidx.compose.ui.unit.Dp(screenWidthDpValue * 0.8f)
    val menuWidth = minOf(maxPopupDp, LazyDim.px(680))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = LazyDim.s4, end = LazyDim.s4, top = LazyDim.s4, bottom = LazyDim.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LazyDim.s3),
    ) {
        PixelSquareButton(
            iconRes = R.drawable.ic_px_menu,
            contentDescription = "会话菜单",
            onClick = { onEvent(ShellEvent.ToggleDrawer) },
        )

        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LazyDim.h40)
                    .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
                    .clickable { onEvent(ShellEvent.ToggleSessionMenu) }
                    .padding(horizontal = LazyDim.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelText(
                    text = state.currentSession,
                    title = true,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                PixelIcon(
                    R.drawable.ic_px_chevron_down,
                    contentDescription = null,
                    modifier = Modifier.size(LazyDim.iconSm),
                )
            }

            if (state.sessionMenuOpen) {
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, offsetPx),
                    onDismissRequest = { onEvent(ShellEvent.ClosePopups) },
                ) {
                    Column(
                        modifier = Modifier
                            .width(menuWidth)
                            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
                            .padding(LazyDim.s1),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                    ) {
                        state.sessions.forEach { title ->
                            val active = title == state.currentSession
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(LazyDim.h36)
                                    .background(if (active) LazyColors.Main else LazyColors.Surface)
                                    .clickable { onEvent(ShellEvent.SelectSession(title)) }
                                    .padding(horizontal = LazyDim.s2),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PixelText(text = title, maxLines = 1, modifier = Modifier.weight(1f))
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(LazyDim.border).background(LazyColors.Ink))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(LazyDim.h36)
                                .clickable { onEvent(ShellEvent.NewSession) }
                                .padding(horizontal = LazyDim.s2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelIcon(R.drawable.ic_px_plus, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                            PixelText(text = "新会话", modifier = Modifier.padding(start = LazyDim.s2), maxLines = 1)
                        }
                    }
                }
            }
        }

        Box {
            PixelSquareButton(
                iconRes = R.drawable.ic_px_more_vertical,
                contentDescription = "扩展菜单",
                onClick = { onEvent(ShellEvent.ToggleOverflow) },
            )
            if (state.overflowOpen) {
                Popup(
                    alignment = Alignment.TopEnd,
                    offset = IntOffset(0, offsetPx),
                    onDismissRequest = { onEvent(ShellEvent.ClosePopups) },
                ) {
                    Column(
                        modifier = Modifier
                            .width(menuWidth)
                            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
                            .padding(LazyDim.s1),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(LazyDim.h36)
                                .clickable { onEvent(ShellEvent.NewSession) }
                                .padding(horizontal = LazyDim.s2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelIcon(R.drawable.ic_px_plus, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                            PixelText(text = "新会话", modifier = Modifier.padding(start = LazyDim.s2), maxLines = 1)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(LazyDim.h36)
                                .clickable { onEvent(ShellEvent.OpenFiles) }
                                .padding(horizontal = LazyDim.s2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelIcon(R.drawable.ic_px_folder, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                            PixelText(text = "双栏文件", modifier = Modifier.padding(start = LazyDim.s2), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBubbleItem(entry: ChatEntry.UserBubble) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            modifier = Modifier
                .widthIn(max = LazyDim.px(640))
                .pixelBox(background = LazyColors.Blue, borderWidth = LazyDim.border)
                .padding(horizontal = LazyDim.s3, vertical = LazyDim.s2),
        ) {
            PixelText(
                text = entry.text,
                color = LazyColors.OnBlue,
                maxLines = 12,
                modifier = Modifier.widthIn(max = LazyDim.px(560)),
            )
        }
    }
}

@Composable
private fun AgentTurnItem(
    entry: ChatEntry.AgentTurn,
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(LazyDim.h40)
                .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border),
            contentAlignment = Alignment.Center,
        ) {
            PixelIcon(R.drawable.ic_px_robot, contentDescription = null, modifier = Modifier.size(LazyDim.iconLg))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = LazyDim.s3),
            verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
        ) {
            if (entry.thinking.isNotEmpty()) {
                val thinkOpen = entry.id in state.expandedThinking
                Row(
                    modifier = Modifier
                        .height(LazyDim.h24)
                        .clickable { onEvent(ShellEvent.ToggleThinking(entry.id)) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PixelIcon(R.drawable.ic_px_sparkles, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm), tint = LazyColors.Muted)
                    PixelText(
                        text = "思考过程",
                        muted = true,
                        fill = false,
                        modifier = Modifier.padding(start = LazyDim.s2),
                    )
                    PixelIcon(
                        resId = if (thinkOpen) R.drawable.ic_px_chevron_down else R.drawable.ic_px_chevron_right,
                        contentDescription = null,
                        modifier = Modifier.size(LazyDim.iconSm),
                        tint = LazyColors.Muted,
                    )
                }
                if (thinkOpen) {
                    PixelText(text = entry.thinking, muted = true, maxLines = 12)
                }
            }

            entry.tools.forEach { step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LazyDim.h32)
                            .clickable(enabled = !step.running) { onEvent(ShellEvent.ToggleTool(step.id)) }
                            .padding(horizontal = LazyDim.s2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (step.running) {
                            Box(modifier = Modifier.size(LazyDim.s2).background(LazyColors.Green))
                        } else {
                            PixelIcon(R.drawable.ic_px_check, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                        }
                        PixelText(
                            text = step.command,
                            modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
                            maxLines = 1,
                        )
                        if (step.cost.isNotEmpty()) {
                            PixelText(text = step.cost, muted = true, maxLines = 1, fill = false)
                        }
                        if (!step.running) {
                            val open = step.id in state.expandedTools
                            PixelIcon(
                                resId = if (open) R.drawable.ic_px_chevron_down else R.drawable.ic_px_chevron_right,
                                contentDescription = null,
                                modifier = Modifier.size(LazyDim.iconSm),
                                tint = LazyColors.Muted,
                            )
                        }
                    }
                    if (!step.running && step.id in state.expandedTools) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LazyColors.Ink)
                                .padding(horizontal = LazyDim.s3, vertical = LazyDim.s2),
                            verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                        ) {
                            step.output.forEach { line ->
                                PixelText(text = line, color = LazyColors.Bg, maxLines = 4)
                            }
                        }
                    }
                }
            }

            if (entry.reply.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .pixelBox(background = LazyColors.SurfaceAlt, borderWidth = LazyDim.border)
                        .padding(horizontal = LazyDim.s3, vertical = LazyDim.s2),
                ) {
                    PixelText(text = entry.reply, maxLines = 20)
                }
            }
        }
    }
}

@Composable
private fun QuickStrip(state: ShellUiState, onEvent: (ShellEvent) -> Unit) {
    val items = listOf(
        Triple(R.drawable.ic_px_folder, "工作区", "files"),
        Triple(R.drawable.ic_px_terminal, "终端", "noop"),
        Triple(R.drawable.ic_px_images, "图片附件", "attach_image"),
        Triple(R.drawable.ic_px_zap, "技能", "noop"),
        Triple(R.drawable.ic_px_clock, "任务", "noop"),
        Triple(R.drawable.ic_px_sliders, "工具", "noop"),
        Triple(R.drawable.ic_px_folder_plus, "新建附件", "attach_note"),
        Triple(R.drawable.ic_px_files, "文件", "files"),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.s2)) {
        items(items = items, key = { it.first }) { item ->
            val (res, desc, action) = item
            Box(
                modifier = Modifier
                    .size(LazyDim.h40)
                    .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border)
                    .clickable {
                        when (action) {
                            "files" -> onEvent(ShellEvent.OpenFiles)
                            "attach_image" -> onEvent(ShellEvent.AddAttachment("screenshot_sample.png"))
                            "attach_note" -> onEvent(ShellEvent.AddAttachment("notes.md"))
                            else -> onEvent(ShellEvent.ClosePopups)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                PixelIcon(res, contentDescription = desc, modifier = Modifier.size(LazyDim.iconLg))
            }
        }
    }
}

@Composable
private fun InputBar(
    state: ShellUiState,
    inputFieldState: androidx.compose.foundation.text.input.TextFieldState,
    onSend: () -> Unit,
    onEvent: (ShellEvent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border),
    ) {
        if (state.attachments.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.padding(start = LazyDim.s3, end = LazyDim.s3, top = LazyDim.s3),
                horizontalArrangement = Arrangement.spacedBy(LazyDim.s2),
            ) {
                items(items = state.attachments, key = { it }) { name ->
                    Row(
                        modifier = Modifier
                            .height(LazyDim.h32)
                            .pixelBox(background = LazyColors.SurfaceAlt, borderWidth = LazyDim.border)
                            .padding(horizontal = LazyDim.s2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PixelIcon(R.drawable.ic_px_file, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                        PixelText(text = name, maxLines = 1, fill = false, modifier = Modifier.padding(start = LazyDim.s1))
                        Box(
                            modifier = Modifier
                                .size(LazyDim.h24)
                                .clickable { onEvent(ShellEvent.RemoveAttachment(name)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            PixelIcon(R.drawable.ic_px_close, contentDescription = "移除附件", modifier = Modifier.size(LazyDim.iconSm))
                        }
                    }
                }
            }
        }

        // 输入框（Foundation BasicTextField state 重载）
        BasicTextField(
            state = inputFieldState,
            modifier = Modifier.fillMaxWidth().padding(LazyDim.s3),
            textStyle = LazyType.body(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            onKeyboardAction = KeyboardActionHandler { performDefaultAction -> onSend(); performDefaultAction() },
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 4),
            cursorBrush = SolidColor(LazyColors.Ink),
            decorator = TextFieldDecorator { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    if (inputFieldState.text.isEmpty()) {
                        PixelText(text = "发消息…", muted = true, fill = false)
                    }
                    innerTextField()
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = LazyDim.s3, end = LazyDim.s3, bottom = LazyDim.s3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallBarButton(iconRes = R.drawable.ic_px_plus, desc = "添加附件") {
                onEvent(ShellEvent.AddAttachment("screenshot_sample.png"))
            }
            Box(modifier = Modifier.size(LazyDim.s2))
            SmallBarButton(
                iconRes = R.drawable.ic_px_cpu,
                desc = "模型与思考设置",
                highlighted = state.modelPanelOpen,
            ) {
                onEvent(ShellEvent.ToggleModelPanel)
            }
            Box(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(LazyDim.h32)
                    .pixelBox(background = LazyColors.Main, borderWidth = LazyDim.border)
                    .clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                PixelIcon(R.drawable.ic_px_arrow_up, contentDescription = "发送", modifier = Modifier.size(LazyDim.iconSm))
            }
        }
    }
}

@Composable
private fun SmallBarButton(
    iconRes: Int,
    desc: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(LazyDim.h32)
            .pixelBox(background = if (highlighted) LazyColors.Main else LazyColors.Surface, borderWidth = LazyDim.border)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(iconRes, contentDescription = desc, modifier = Modifier.size(LazyDim.iconSm))
    }
}

@Composable
private fun PixelSquareButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(LazyDim.h40)
            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(iconRes, contentDescription = contentDescription, modifier = Modifier.size(LazyDim.iconLg))
    }
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ChatShellScreenPreview() {
    ChatShellScreen(state = ShellReducer.initialState(), onEvent = {})
}
