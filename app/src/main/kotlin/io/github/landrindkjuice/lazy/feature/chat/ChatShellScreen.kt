@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import io.github.landrindkjuice.lazy.ui.components.lazyBarBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMonoFontFamily

/**
 * 会话首页宏观组装（全 M3 官方组件）：
 * - 顶栏 CenterAlignedTopAppBar：左菜单图标 / 中间当前模型选择按钮（点开统一模型底部弹层）/ 右侧新会话图标
 * - 中间聊天流（ListItem 折叠工具与思考、M3 官方行距）
 * - 底部一张 OutlinedCard 收进：带名字的快捷 AssistChip 行 → 附件 InputChip → 无边框输入框 → 底排（左 + 右发送）
 * - 模型设置统一走 M3 ModalBottomSheet（下滑/遮罩/返回关闭官方自管）
 */
@Composable
fun ChatShellScreen(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
) {
    val scheme = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val inputFieldState = rememberTextFieldState()

    LaunchedEffect(state.currentEntries.size, state.currentSession) {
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

    Scaffold(
        modifier = modifier.fillMaxSize().background(scheme.background),
        topBar = {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (appearance.progressiveBlurEnabled) {
                                Modifier.lazyBarBlur(
                                    hazeState = hazeState,
                                    enabled = true,
                                    strength = appearance.blurStrength,
                                    tintColor = scheme.background,
                                    isTopBar = true,
                                    tintAlpha = 0.96f,
                                )
                            } else {
                                Modifier.background(scheme.background)
                            },
                        ),
                )
                CenterAlignedTopAppBar(
                    title = {
                        TextButton(onClick = { onEvent(ShellEvent.SetModelPanelOpen(true)) }) {
                            Text(
                                text = state.currentModelName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                            Icon(painterResource(R.drawable.ic_lz_chevron_down), contentDescription = null)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(painterResource(R.drawable.ic_lz_menu), contentDescription = "会话菜单")
                        }
                    },
                    actions = {
                        IconButton(onClick = { onEvent(ShellEvent.NewSession) }) {
                            Icon(painterResource(R.drawable.ic_lz_plus), contentDescription = "新会话")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.itemSpacing),
            ) {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LazyDim.itemSpacing),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
                    ) {
                        // 输入卡片顶部：带名字的快捷功能入口（不再裸图标猜含义）
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                            item {
                                AssistChip(
                                    onClick = { onNavigate(LazyRoute.Files) },
                                    label = { Text("文件") },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
                                )
                            }
                            item {
                                AssistChip(
                                    onClick = { onEvent(ShellEvent.AddAttachment("screenshot_sample.png")) },
                                    label = { Text("图片") },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_lz_image), contentDescription = null) },
                                )
                            }
                            item {
                                AssistChip(
                                    onClick = { onEvent(ShellEvent.SetModelPanelOpen(true)) },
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

                        if (state.attachments.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                                items(items = state.attachments, key = { it }) { name ->
                                    InputChip(
                                        selected = false,
                                        onClick = { onEvent(ShellEvent.RemoveAttachment(name)) },
                                        label = { Text(name, fontFamily = LazyMonoFontFamily) },
                                        trailingIcon = {
                                            Icon(painterResource(R.drawable.ic_lz_x), contentDescription = "移除附件")
                                        },
                                    )
                                }
                            }
                        }

                        // 无边框内嵌输入框（外卡统一提供边框与圆角，避免框中框）
                        BasicTextField(
                            state = inputFieldState,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.itemSpacing),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 5),
                            cursorBrush = SolidColor(scheme.primary),
                            decorator = TextFieldDecorator { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (inputFieldState.text.isEmpty()) {
                                        Text(
                                            text = "发消息…",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )

                        // 底排工具收进卡片内：左加号、右发送，中间留白不堆按钮
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { onEvent(ShellEvent.AddAttachment("screenshot_sample.png")) }) {
                                Icon(painterResource(R.drawable.ic_lz_plus), contentDescription = "添加附件")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            FilledIconButton(onClick = doSend) {
                                Icon(painterResource(R.drawable.ic_lz_arrow_up), contentDescription = "发送")
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.currentEntries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().hazeSource(hazeState)) {
                    PetEmptyView(modifier = Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding()))
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding() + LazyDim.itemSpacing,
                        bottom = innerPadding.calculateBottomPadding() + LazyDim.itemSpacing,
                        start = LazyDim.screenPadding,
                        end = LazyDim.screenPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.blockSpacing),
                ) {
                    items(items = state.currentEntries, key = { it.id }) { entry ->
                        when (entry) {
                            is ChatEntry.UserBubble -> UserBubbleItem(entry)
                            is ChatEntry.AgentTurn -> AgentTurnItem(entry, state, appearance, onEvent)
                        }
                    }
                }
            }
        }

        if (state.modelPanelOpen) {
            ModalBottomSheet(
                onDismissRequest = { onEvent(ShellEvent.SetModelPanelOpen(false)) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = scheme.surfaceContainerLow,
            ) {
                ModelSheetContent(state = state, appearance = appearance, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun UserBubbleItem(entry: ChatEntry.UserBubble) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = maxWidth * LazyDim.bubbleMaxFraction),
            shape = MaterialTheme.shapes.large,
            color = scheme.primary,
            contentColor = scheme.onPrimary,
        ) {
            Text(
                text = entry.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.tightSpacing),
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
    val scheme = MaterialTheme.colorScheme
    val mono: FontFamily? = if (appearance.monoCommands) LazyMonoFontFamily else null

    Column(verticalArrangement = Arrangement.spacedBy(LazyDim.tightSpacing)) {
        if (entry.thinking.isNotEmpty()) {
            val open = entry.id in state.expandedThinking
            ListItem(
                headlineContent = { Text("思考过程", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) },
                leadingContent = { Icon(painterResource(R.drawable.ic_lz_sparkles), contentDescription = null) },
                trailingContent = {
                    Icon(
                        painterResource(if (open) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right),
                        contentDescription = null,
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                modifier = Modifier.clickable { onEvent(ShellEvent.SetThinkingExpanded(entry.id, !open)) },
            )
            if (open) {
                Surface(shape = MaterialTheme.shapes.medium, color = scheme.surfaceContainerLow) {
                    Text(
                        text = entry.thinking,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(LazyDim.screenPadding),
                    )
                }
            }
        }

        entry.tools.forEach { step ->
            val open = !step.running && step.id in state.expandedTools
            ListItem(
                headlineContent = {
                    Text(
                        text = step.command,
                        fontFamily = mono,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingContent = {
                    Icon(
                        painterResource(if (step.running) R.drawable.ic_lz_terminal else R.drawable.ic_lz_check),
                        contentDescription = null,
                    )
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                        if (step.cost.isNotEmpty()) {
                            Text(step.cost, fontFamily = LazyMonoFontFamily, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                        }
                        if (!step.running) {
                            Icon(painterResource(if (open) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right), contentDescription = null)
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                modifier = Modifier.clickable(enabled = !step.running) {
                    onEvent(ShellEvent.SetToolExpanded(step.id, !open))
                },
            )
            if (open) {
                Surface(shape = MaterialTheme.shapes.medium, color = scheme.surfaceContainerHigh) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(LazyDim.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
                    ) {
                        step.output.forEach { line ->
                            Text(
                                text = line,
                                fontFamily = LazyMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        if (entry.reply.isNotEmpty()) {
            Text(
                text = entry.reply,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = if (appearance.monoBody) LazyMonoFontFamily else FontFamily.Default,
                color = scheme.onSurface,
            )
        }
    }
}
