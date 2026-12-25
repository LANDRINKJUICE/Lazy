package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.ui.components.LazyDisclosure
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.components.LazyText
import io.github.landrindkjuice.lazy.ui.components.LazyTextRole
import io.github.landrindkjuice.lazy.ui.components.lazyBarBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyType
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

/**
 * 会话首页（干净极简未来风）：
 * - 悬浮顶栏：Haze 渐进模糊透出聊天滚动内容（可在外观页关/调强度）
 * - 用户消息用 shadcn `bubble` 结构（w-fit max-w-[80%] px-3 py-2 rounded-xl），AI 回复用 `ghost` 无框直排
 * - 工具/思考折叠行用上游 UnstyledDisclosure，标题即真实命令（等宽可选），详情默认折叠
 */
@Composable
fun ChatShellScreen(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val hazeState = rememberHazeState()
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

    Box(modifier = modifier.fillMaxSize().background(colors.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 中部区域：聊天内容铺底 + 悬浮玻璃顶栏覆盖
            Box(modifier = Modifier.weight(1f).fillMaxWidth().statusBarsPadding()) {
                if (state.currentEntries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().hazeSource(hazeState)) {
                        PetEmptyView(modifier = Modifier.padding(top = LazyDim.topBarHeight))
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                        contentPadding = PaddingValues(
                            top = LazyDim.topBarHeight + LazyDim.s2,
                            bottom = LazyDim.s4,
                            start = LazyDim.s4,
                            end = LazyDim.s4,
                        ),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.s4),
                    ) {
                        items(items = state.currentEntries, key = { it.id }) { entry ->
                            when (entry) {
                                is ChatEntry.UserBubble -> UserBubbleItem(entry)
                                is ChatEntry.AgentTurn -> AgentTurnItem(entry, state, appearance, onEvent)
                            }
                        }
                    }
                }

                val topBackdrop = if (appearance.progressiveBlurEnabled) {
                    Modifier.lazyBarBlur(
                        hazeState = hazeState,
                        enabled = true,
                        strength = appearance.blurStrength,
                        tintColor = colors.bg,
                        isTopBar = true,
                    )
                } else {
                    Modifier.background(colors.bg)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .height(LazyDim.topBarHeight)
                        .then(topBackdrop)
                        .padding(horizontal = LazyDim.s3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TopIconButton(iconRes = R.drawable.ic_lz_menu, desc = "会话菜单") {
                        onEvent(ShellEvent.ToggleDrawer)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.pill)
                            .clickable { onEvent(ShellEvent.ToggleSessionMenu) }
                            .padding(horizontal = LazyDim.s2, vertical = LazyDim.s1),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyText(
                            text = state.currentSession,
                            role = LazyTextRole.BASE,
                            medium = true,
                            maxLines = 1,
                            modifier = Modifier.widthIn(max = LazyDim.pageMaxWidth * 0.55f),
                        )
                        LazyIcon(
                            resId = R.drawable.ic_lz_chevron_down,
                            contentDescription = null,
                            size = LazyDim.iconSm,
                            tint = colors.textSecondary,
                            modifier = Modifier.padding(start = LazyDim.s1),
                        )
                    }
                    TopIconButton(iconRes = R.drawable.ic_lz_ellipsis_vertical, desc = "扩展菜单") {
                        onEvent(ShellEvent.ToggleOverflow)
                    }
                }
            }

            // 底部区域：模型面板（展开时）+ 纯图标快捷条 + 输入组
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = LazyDim.s3)
                    .padding(bottom = LazyDim.s3),
                verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
            ) {
                if (state.modelPanelOpen) {
                    ModelPanel(state = state, appearance = appearance, onEvent = onEvent)
                }
                QuickStrip(state = state, onEvent = onEvent)
                InputBar(
                    state = state,
                    monoCommands = appearance.monoCommands,
                    inputFieldState = inputFieldState,
                    onSend = doSend,
                    onEvent = onEvent,
                )
            }
        }

        // 同窗口浮层下拉（不用跨窗口 Popup，跟预测返回链路完全一致）
        if (state.sessionMenuOpen || state.overflowOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onEvent(ShellEvent.ClosePopups) },
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = LazyDim.topBarHeight, start = LazyDim.s4, end = LazyDim.s4)
                    .fillMaxWidth()
                    .clip(shapes.lg)
                    .background(colors.surface)
                    .border(LazyDim.hairline, colors.border, shapes.lg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { /* 拦截点击不关闭浮层 */ }
                    .padding(LazyDim.s2),
                verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
            ) {
                if (state.sessionMenuOpen) {
                    state.sessions.forEach { title ->
                        val active = title == state.currentSession
                        MenuItemRow(
                            text = title,
                            highlight = active,
                            trailingCheck = active,
                            onClick = { onEvent(ShellEvent.SelectSession(title)) },
                        )
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(LazyDim.hairline).background(colors.border).padding(LazyDim.s1))
                    MenuItemRow(iconRes = R.drawable.ic_lz_plus, text = "新会话") {
                        onEvent(ShellEvent.NewSession)
                    }
                } else {
                    MenuItemRow(iconRes = R.drawable.ic_lz_palette, text = "外观主题") {
                        onEvent(ShellEvent.OpenAppearance)
                    }
                    MenuItemRow(iconRes = R.drawable.ic_lz_folder, text = "双栏文件") {
                        onEvent(ShellEvent.OpenFiles)
                    }
                    MenuItemRow(iconRes = R.drawable.ic_lz_plus, text = "新会话") {
                        onEvent(ShellEvent.NewSession)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItemRow(
    text: String,
    iconRes: Int? = null,
    highlight: Boolean = false,
    trailingCheck: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LazyDim.rowH)
            .clip(shapes.md)
            .background(if (highlight) colors.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = LazyDim.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconRes != null) {
            LazyIcon(iconRes, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary)
            LazyText(text = text, role = LazyTextRole.SM, medium = highlight, modifier = Modifier.weight(1f).padding(start = LazyDim.s2))
        } else {
            LazyText(text = text, role = LazyTextRole.SM, medium = highlight, modifier = Modifier.weight(1f))
        }
        if (trailingCheck) {
            LazyIcon(R.drawable.ic_lz_check, contentDescription = null, size = LazyDim.iconSm, tint = colors.accent)
        }
    }
}

@Composable
private fun UserBubbleItem(entry: ChatEntry.UserBubble) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth * LazyDim.bubbleMaxFraction)
                .clip(shapes.xl)
                .background(colors.accent)
                .padding(horizontal = LazyDim.s3, vertical = LazyDim.s2),
        ) {
            LazyText(
                text = entry.text,
                role = LazyTextRole.SM,
                color = colors.onAccent,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun AgentTurnItem(
    entry: ChatEntry.AgentTurn,
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
    ) {
        if (entry.thinking.isNotEmpty()) {
            LazyDisclosure(
                expanded = entry.id in state.expandedThinking,
                onExpandedChange = { target -> onEvent(ShellEvent.SetThinkingExpanded(entry.id, target)) },
                header = { expanded ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(LazyDim.h8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyIcon(R.drawable.ic_lz_sparkles, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary)
                        LazyText(
                            text = "思考过程",
                            role = LazyTextRole.XS,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
                        )
                        LazyIcon(
                            resId = if (expanded) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right,
                            contentDescription = null,
                            size = LazyDim.iconSm,
                            tint = colors.textSecondary,
                        )
                    }
                },
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = LazyDim.s1)) {
                    Box(modifier = Modifier.size(width = LazyDim.borderStrong, height = LazyDim.s4).background(colors.border))
                    LazyText(
                        text = entry.thinking,
                        role = LazyTextRole.XS,
                        color = colors.textSecondary,
                        maxLines = Int.MAX_VALUE,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.padding(start = LazyDim.s3),
                    )
                }
            }
        }

        entry.tools.forEach { step ->
            LazyDisclosure(
                expanded = !step.running && step.id in state.expandedTools,
                onExpandedChange = { target -> if (!step.running) onEvent(ShellEvent.SetToolExpanded(step.id, target)) },
                header = { expanded ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LazyDim.rowH),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyIcon(
                            resId = if (step.running) R.drawable.ic_lz_terminal else R.drawable.ic_lz_check,
                            contentDescription = null,
                            size = LazyDim.iconSm,
                            tint = if (step.running) colors.accent else colors.textSecondary,
                        )
                        LazyText(
                            text = step.command,
                            role = LazyTextRole.SM,
                            mono = appearance.monoCommands,
                            modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
                        )
                        if (step.cost.isNotEmpty()) {
                            LazyText(
                                text = step.cost,
                                role = LazyTextRole.XS,
                                mono = true,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(start = LazyDim.s2),
                            )
                        }
                        if (!step.running) {
                            LazyIcon(
                                resId = if (expanded) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right,
                                contentDescription = null,
                                size = LazyDim.iconSm,
                                tint = colors.textSecondary,
                                modifier = Modifier.padding(start = LazyDim.s2),
                            )
                        }
                    }
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = LazyDim.s2)
                        .clip(shapes.md)
                        .background(colors.terminalBg)
                        .padding(horizontal = LazyDim.s3, vertical = LazyDim.s3),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                ) {
                    step.output.forEach { line ->
                        LazyText(
                            text = line,
                            role = LazyTextRole.XS,
                            mono = true,
                            color = colors.terminalText,
                            maxLines = Int.MAX_VALUE,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
        }

        if (entry.reply.isNotEmpty()) {
            LazyText(
                text = entry.reply,
                role = LazyTextRole.BASE,
                mono = appearance.monoBody,
                color = colors.text,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun QuickStrip(state: ShellUiState, onEvent: (ShellEvent) -> Unit) {
    val items = listOf(
        Triple(R.drawable.ic_lz_folder, "双栏文件", "files"),
        Triple(R.drawable.ic_lz_palette, "外观主题", "appearance"),
        Triple(R.drawable.ic_lz_image, "示例图片附件", "attach_image"),
        Triple(R.drawable.ic_lz_cpu, "模型面板", "model"),
        Triple(R.drawable.ic_lz_zap, "子代理协作", "agent"),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.s2)) {
        items(items = items, key = { it.first }) { item ->
            val (res, desc, action) = item
            QuickIconButton(iconRes = res, desc = desc, highlighted = action == "model" && state.modelPanelOpen) {
                when (action) {
                    "files" -> onEvent(ShellEvent.OpenFiles)
                    "appearance" -> onEvent(ShellEvent.OpenAppearance)
                    "attach_image" -> onEvent(ShellEvent.AddAttachment("screenshot_sample.png"))
                    "model" -> onEvent(ShellEvent.ToggleModelPanel)
                    "agent" -> {
                        onEvent(ShellEvent.ToggleSubAgent)
                        if (!state.modelPanelOpen) onEvent(ShellEvent.ToggleModelPanel)
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun QuickIconButton(iconRes: Int, desc: String, highlighted: Boolean = false, onClick: () -> Unit) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    Box(
        modifier = Modifier
            .size(LazyDim.h10)
            .clip(shapes.md)
            .background(if (highlighted) colors.accentSoft else colors.surface)
            .border(LazyDim.hairline, if (highlighted) colors.accent else colors.border, shapes.md)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(resId = iconRes, contentDescription = desc, size = LazyDim.iconMd, tint = if (highlighted) colors.accent else colors.text)
    }
}

@Composable
private fun InputBar(
    state: ShellUiState,
    monoCommands: Boolean,
    inputFieldState: androidx.compose.foundation.text.input.TextFieldState,
    onSend: () -> Unit,
    onEvent: (ShellEvent) -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val hasText = inputFieldState.text.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(colors.surface)
            .border(LazyDim.hairline, colors.border, shapes.lg),
    ) {
        if (state.attachments.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.padding(start = LazyDim.s3, end = LazyDim.s3, top = LazyDim.s2),
                horizontalArrangement = Arrangement.spacedBy(LazyDim.s2),
            ) {
                items(items = state.attachments, key = { it }) { name ->
                    Row(
                        modifier = Modifier
                            .height(LazyDim.h8)
                            .clip(shapes.md)
                            .background(colors.muted),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyIcon(R.drawable.ic_lz_file, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary, modifier = Modifier.padding(start = LazyDim.s2))
                        LazyText(
                            text = name,
                            role = LazyTextRole.XS,
                            mono = monoCommands,
                            modifier = Modifier.padding(start = LazyDim.s1),
                        )
                        Box(
                            modifier = Modifier
                                .size(LazyDim.h8)
                                .clickable { onEvent(ShellEvent.RemoveAttachment(name)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            LazyIcon(R.drawable.ic_lz_x, contentDescription = "移除附件", size = LazyDim.iconSm, tint = colors.textSecondary)
                        }
                    }
                }
            }
        }

        BasicTextField(
            state = inputFieldState,
            modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.s4, vertical = LazyDim.s3),
            textStyle = LazyType.base(colors.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            onKeyboardAction = KeyboardActionHandler { performDefaultAction -> onSend(); performDefaultAction() },
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 5),
            cursorBrush = SolidColor(colors.accent),
            decorator = TextFieldDecorator { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    if (inputFieldState.text.isEmpty()) {
                        LazyText(text = "发消息…", role = LazyTextRole.BASE, color = colors.textSecondary)
                    }
                    innerTextField()
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = LazyDim.s2, end = LazyDim.s3, bottom = LazyDim.s2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InputAddonButton(iconRes = R.drawable.ic_lz_plus, desc = "添加附件") {
                onEvent(ShellEvent.AddAttachment("screenshot_sample.png"))
            }
            Box(modifier = Modifier.size(LazyDim.s2))
            InputAddonButton(iconRes = R.drawable.ic_lz_cpu, desc = "模型与思考设置", highlighted = state.modelPanelOpen) {
                onEvent(ShellEvent.ToggleModelPanel)
            }
            Box(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(LazyDim.h8)
                    .clip(CircleShape)
                    .background(if (hasText) colors.accent else colors.muted)
                    .clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                LazyIcon(
                    R.drawable.ic_lz_arrow_up,
                    contentDescription = "发送",
                    size = LazyDim.iconSm,
                    tint = if (hasText) colors.onAccent else colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun InputAddonButton(iconRes: Int, desc: String, highlighted: Boolean = false, onClick: () -> Unit) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    Box(
        modifier = Modifier
            .size(LazyDim.h8)
            .clip(shapes.md)
            .background(if (highlighted) colors.accentSoft else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(iconRes, contentDescription = desc, size = LazyDim.iconMd, tint = if (highlighted) colors.accent else colors.textSecondary)
    }
}

@Composable
private fun TopIconButton(iconRes: Int, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(LazyDim.iconSlot)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(resId = iconRes, contentDescription = desc, size = LazyDim.iconMd)
    }
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ChatShellScreenPreview() {
    ChatShellScreen(state = ShellReducer.initialState(), appearance = AppearanceSpec(), onEvent = {})
}
