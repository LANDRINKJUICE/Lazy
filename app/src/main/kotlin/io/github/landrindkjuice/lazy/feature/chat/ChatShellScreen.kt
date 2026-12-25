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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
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
 * 会话首页：宏观布局完全由 M3 官方 Scaffold / TopAppBar / ModalBottomSheet / DropdownMenu /
 * ListItem / OutlinedTextField / Switch / InputChip / IconButton 搭配构成。
 * 组件内部的字阶、行距、图标间距由内建 M3 规范决定，不手写内部对齐 padding。
 */
@Composable
fun ChatShellScreen(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigate: (LazyRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()
    val inputFieldState = rememberTextFieldState()

    var sessionMenuOpen by remember { mutableStateOf(false) }
    var overflowOpen by remember { mutableStateOf(false) }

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

    Box(modifier = modifier.fillMaxSize().background(scheme.background)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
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
                                    )
                                } else {
                                    Modifier.background(scheme.background)
                                },
                            ),
                    )
                    TopAppBar(
                        title = {
                            Box {
                                Text(
                                    text = state.currentSession,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { sessionMenuOpen = true },
                                )
                                DropdownMenu(
                                    expanded = sessionMenuOpen,
                                    onDismissRequest = { sessionMenuOpen = false },
                                ) {
                                    state.sessions.forEach { title ->
                                        val active = title == state.currentSession
                                        val trail: (@Composable () -> Unit)? = if (active) {
                                            { Icon(painter = painterResource(R.drawable.ic_lz_check), contentDescription = null) }
                                        } else {
                                            null
                                        }
                                        DropdownMenuItem(
                                            text = { Text(title) },
                                            trailingIcon = trail,
                                            onClick = {
                                                onEvent(ShellEvent.SelectSession(title))
                                                sessionMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onOpenDrawer) {
                                Icon(painter = painterResource(R.drawable.ic_lz_menu), contentDescription = "会话菜单")
                            }
                        },
                        actions = {
                            Box {
                                IconButton(onClick = { overflowOpen = true }) {
                                    Icon(painter = painterResource(R.drawable.ic_lz_ellipsis_vertical), contentDescription = "扩展菜单")
                                }
                                DropdownMenu(
                                    expanded = overflowOpen,
                                    onDismissRequest = { overflowOpen = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("外观主题") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null) },
                                        onClick = { overflowOpen = false; onNavigate(LazyRoute.Appearance) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("双栏文件") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
                                        onClick = { overflowOpen = false; onNavigate(LazyRoute.Files) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("新会话") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_lz_plus), contentDescription = null) },
                                        onClick = { overflowOpen = false; onEvent(ShellEvent.NewSession) },
                                    )
                                }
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
                Surface(color = scheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.tightSpacing),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.tightSpacing),
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                            item {
                                OutlinedIconButton(onClick = { onNavigate(LazyRoute.Files) }) {
                                    Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = "双栏文件")
                                }
                            }
                            item {
                                OutlinedIconButton(onClick = { onNavigate(LazyRoute.Appearance) }) {
                                    Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = "外观主题")
                                }
                            }
                            item {
                                OutlinedIconButton(onClick = { onEvent(ShellEvent.AddAttachment("screenshot_sample.png")) }) {
                                    Icon(painterResource(R.drawable.ic_lz_image), contentDescription = "添加示例附件")
                                }
                            }
                            item {
                                OutlinedIconButton(onClick = { onEvent(ShellEvent.SetModelPanelOpen(!state.modelPanelOpen)) }) {
                                    Icon(painterResource(R.drawable.ic_lz_cpu), contentDescription = "模型与思考设置")
                                }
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

                        OutlinedTextField(
                            state = inputFieldState,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("发消息…") },
                            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 4),
                            textStyle = MaterialTheme.typography.bodyLarge,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
                        ) {
                            IconButton(onClick = { onEvent(ShellEvent.AddAttachment("screenshot_sample.png")) }) {
                                Icon(painterResource(R.drawable.ic_lz_plus), contentDescription = "添加附件")
                            }
                            IconButton(onClick = { onEvent(ShellEvent.SetModelPanelOpen(!state.modelPanelOpen)) }) {
                                Icon(painterResource(R.drawable.ic_lz_cpu), contentDescription = "模型面板")
                            }
                            Box(modifier = Modifier.weight(1f))
                            FilledIconButton(onClick = doSend) {
                                Icon(painterResource(R.drawable.ic_lz_arrow_up), contentDescription = "发送")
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
                            bottom = innerPadding.calculateBottomPadding() + LazyDim.blockSpacing,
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
                colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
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
                colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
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
