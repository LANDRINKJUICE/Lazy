package io.github.landrindkjuice.lazy.feature.home
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.HazeInput
import androidx.compose.runtime.mutableIntStateOf

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens

/**
 * 第一阶段唯一整页：会话首页（单 Activity 单首页，无多页路由、无第三方导航栈）。
 * 所有浮层（⋮ 一体形变卡、附件浮层卡、底部模型弹层）都在本地自管，不触发底层页面转场。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SessionHomeScreen(
    viewModel: HomeViewModel = viewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = LazyTokens.colors
    val hazeState = remember { HazeState() }

    var overflowButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var plusButtonBounds by remember { mutableStateOf<Rect?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.emitToast("已选择 1 张图片")
        }
    }
    // 文件夹走系统目录选择器（ACTION_OPEN_DOCUMENT_TREE），图片走系统照片选择器（PickVisualMedia）
    val pickFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            viewModel.emitToast("已选择文件夹")
        }
    }

    // 官方 BackHandler：浮层打开时只关浮层；其次收音开着时只关收音；再才轮到系统退出首页。
    BackHandler(enabled = ui.popup != HomePopup.NONE) {
        viewModel.closePopups()
    }
    BackHandler(enabled = ui.popup == HomePopup.NONE && ui.voiceListening) {
        viewModel.stopVoiceKeepDraft()
    }

    LaunchedEffect(ui.toastTick) {
        if (ui.toastTick > 0L && ui.toastText.isNotBlank()) {
            android.widget.Toast.makeText(context, ui.toastText, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val density = LocalDensity.current
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarContentHeightPx by remember { mutableIntStateOf(0) }
    val topBarGlassStyle = rememberTopBarGlassStyle()

    SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg),
        ) {
            // 照 Haze 官方 docs/recipes.md「Scaffold chrome」与 Jetchat：全屏滚动列表打 hazeSource，
            // 顶栏玻璃悬浮叠在列表上方、输入框本体挂亚克力模糊玻璃；列表用垂直 contentPadding（顶部让开顶栏高、底部让开输入区高）实现静止可达、滚动时中间文字穿过玻璃下方模糊。
            ChatStream(
                messages = ui.messages,
                userScrollEnabled = ui.popup == HomePopup.NONE,
                expandedThinking = ui.expandedThinking,
                expandedTools = ui.expandedTools,
                viewModel = viewModel,
                contentPadding = PaddingValues(
                    start = LazyDim.edge,
                    end = LazyDim.edge,
                    top = with(density) { topBarHeightPx.toDp() } + LazyDim.gap8,
                    bottom = with(density) { bottomBarContentHeightPx.toDp() } +
                        with(density) { WindowInsets.ime.getBottom(density).toDp() } + LazyDim.gap12,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
            )

            // 顶栏：悬浮 Haze 玻璃栏（透明容器 + Jetchat 式竖向渐隐模糊，无分割线），聊天文字可从顶栏玻璃后滚过模糊
            TopBarSection(
                onLeftClick = { viewModel.emitToast("侧边会话抽屉后续接入") },
                onButtonBounds = { r -> overflowButtonBounds = r },
                hazeState = hazeState,
                hazeStyle = topBarGlassStyle,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onGloballyPositioned { coords -> topBarHeightPx = coords.size.height },
            )

            // 底部输入区：imePadding 统一放外层一次随键盘抬升，保持干净通透（模糊直接做在输入框本体上，不垫大底栏托盘）
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                ComposerBar(
                    ui = ui,
                    viewModel = viewModel,
                    onPlusBounds = { r -> plusButtonBounds = r },
                    hazeState = hazeState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords -> bottomBarContentHeightPx = coords.size.height },
                )
            }

            // + 一体容器形变附件浮层卡（与 ⋮ 同一套 SharedTransitionLayout + sharedBounds 形变，非全屏）
            AttachMorphHost(
                ui = ui,
                plusButtonBounds = plusButtonBounds,
                viewModel = viewModel,
                hazeState = hazeState,
                onFolder = {
                    viewModel.closePopups()
                    pickFolderLauncher.launch(null)
                },
                onImage = {
                    viewModel.closePopups()
                    pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )

            // ⋮ 一体容器形变浮层卡（官方 SharedTransitionLayout + spring）
            OverflowMorphHost(
                ui = ui,
                buttonBounds = overflowButtonBounds,
                viewModel = viewModel,
                hazeState = hazeState,
            )

            // 底部非全屏模型玻璃弹层（采样源是 LazyColumn，不含白色发送圆钮，开关后无白光圈）
            ModelSheetLayer(
                ui = ui,
                viewModel = viewModel,
                hazeState = hazeState,
                modifier = Modifier.fillMaxSize().zIndex(20f),
            )
        }
    }
}

@Composable
private fun TopBarSection(
    onLeftClick: () -> Unit,
    onButtonBounds: (Rect) -> Unit,
    hazeState: HazeState,
    hazeStyle: HazeBlurStyle,
    modifier: Modifier = Modifier,
) {
    val colors = LazyTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = hazeStyle,
                performanceMode = HazePerformanceMode.Quality,
            )
    ) {
        Row(
            // statusBarsPadding 放在内容 Row 上而不是 Haze 节点链上：Haze 节点覆盖状态栏 + 62dp 全高，
            // 滚动时内容从状态栏下方也被模糊（Jetchat 顶栏模糊覆盖状态栏；Haze 节点在 padding 外才吃满全高）。
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(62.dp)
                .padding(horizontal = LazyDim.edge)
                .align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SquareIconButton(onClick = onLeftClick, size = LazyDim.topButton) {
                LazyIcon(R.drawable.ic_lz_panel_left, size = LazyDim.topIcon, tint = colors.textPrimary)
            }
            Spacer(modifier = Modifier.width(LazyDim.gap12))
            BasicText(
                text = "清理重复截图",
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = LazyDim.textTitle,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(LazyDim.gap12))
            // 右侧为 ⋮ 一体形变按钮保留精确 44x44 占位槽并上报其屏幕坐标
            Box(
                modifier = Modifier
                    .size(LazyDim.topButton)
                    .onGloballyPositioned { coords ->
                        onButtonBounds(coords.boundsInRoot())
                    },
            )
        }
    }
}

@Composable
private fun ChatStream(
    messages: List<ChatEntry>,
    userScrollEnabled: Boolean,
    expandedThinking: Set<Long>,
    expandedTools: Set<Long>,
    viewModel: HomeViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    // reverseLayout 最新沉底（Jetchat 惯例）；全屏 hazeSource 配合垂直 contentPadding 让静止可达、滚动时中间文字穿过玻璃栏下方模糊。
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 0)
    val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    LaunchedEffect(imeOpen, messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }
    LazyColumn(
        state = listState,
        reverseLayout = true,
        userScrollEnabled = userScrollEnabled,
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(LazyDim.gap4),
    ) {
        items(items = messages.asReversed(), key = { it.id }) { entry ->
            when (entry) {
                is ChatEntry.UserBubble -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(LazyDim.bubbleRadius))
                                    .background(LazyTokens.colors.bubbleUser)
                                    .border(1.dp, LazyTokens.colors.border, RoundedCornerShape(LazyDim.bubbleRadius))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                BasicText(
                                    text = entry.text,
                                    style = TextStyle(
                                        color = LazyTokens.colors.textPrimary,
                                        fontSize = LazyDim.textBody,
                                        fontFamily = FontFamily.Default,
                                    ),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(LazyDim.gap20))
                    }
                }
                is ChatEntry.AgentTurn -> {
                    AgentTurnView(
                        entry = entry,
                        thinkingExpanded = entry.id in expandedThinking,
                        expandedTools = expandedTools,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun AgentTurnView(
    entry: ChatEntry.AgentTurn,
    thinkingExpanded: Boolean,
    expandedTools: Set<Long>,
    viewModel: HomeViewModel,
) {
    val colors = LazyTokens.colors
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = LazyDim.gap24)) {
        if (entry.thinking.isNotBlank()) {
            CollapsibleLine(
                iconRes = R.drawable.ic_lz_lightbulb,
                label = "思考过程",
                labelMono = false,
                expanded = thinkingExpanded,
                onClick = { viewModel.toggleThinking(entry.id) },
            )
            AnimatedVisibility(
                visible = thinkingExpanded,
                enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) +
                    fadeIn(tween(150, easing = LazyMotion.decelerateMax)),
                exit = shrinkVertically(tween(150, easing = LazyMotion.accelerateMid)) +
                    fadeOut(tween(100, easing = LazyMotion.accelerateMid)),
            ) {
                BasicText(
                    text = entry.thinking,
                    style = TextStyle(
                        color = colors.textMuted,
                        fontSize = LazyDim.textLabel,
                        fontFamily = FontFamily.Default,
                    ),
                    modifier = Modifier.padding(start = 24.dp, top = LazyDim.gap6, bottom = LazyDim.gap8),
                )
            }
        }

        // UI架构 §3.2：工具轨迹组与思考行间隔 6dp（画布 .tools margin-top: 6px）
        if (entry.thinking.isNotBlank()) {
            Spacer(modifier = Modifier.height(LazyDim.gap6))
        }
        Column(verticalArrangement = Arrangement.spacedBy(LazyDim.gap4)) {
            entry.tools.forEach { tool ->
                val expanded = tool.id in expandedTools
                val source = remember { MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val focused by source.collectIsFocusedAsState()
                val bg by animateColorAsState(
                    targetValue = if (pressed) colors.accent else Color.Transparent,
                    animationSpec = tween(150, easing = LazyMotion.tailwindEase),
                    label = "toolRowBg",
                )
                val focusAlpha by animateFloatAsState(
                    targetValue = if (focused) 1f else 0f,
                    animationSpec = tween(150, easing = LazyMotion.tailwindEase),
                    label = "toolRowFocusAlpha",
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            // 3dp 外扩聚焦环画在 clip 之前不被裁切，照 ComposerBar.kt 输入框聚焦环写法
                            .drawBehind {
                                val ringStroke = 3.dp.toPx()
                                drawRoundRect(
                                    color = colors.ring.copy(alpha = 0.5f * focusAlpha),
                                    topLeft = Offset(-ringStroke, -ringStroke),
                                    size = Size(size.width + ringStroke * 2, size.height + ringStroke * 2),
                                    cornerRadius = CornerRadius((LazyDim.radiusSm + 3.dp).toPx()),
                                    style = Stroke(width = ringStroke),
                                )
                            }
                            .clip(RoundedCornerShape(LazyDim.radiusSm))
                            .background(bg)
                            .clickable(
                                interactionSource = source,
                                indication = null,
                                role = Role.Button,
                                onClick = { viewModel.toggleTool(tool.id) },
                            )
                            .semantics {
                                if (expanded) {
                                    collapse {
                                        viewModel.toggleTool(tool.id)
                                        true
                                    }
                                } else {
                                    expand {
                                        viewModel.toggleTool(tool.id)
                                        true
                                    }
                                }
                                stateDescription = if (expanded) "已展开" else "已收起"
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                            LazyIcon(R.drawable.ic_lz_check, size = 15.dp, tint = colors.textMuted)
                        }
                        Spacer(modifier = Modifier.width(LazyDim.gap8))
                        BasicText(
                            text = tool.command,
                            style = TextStyle(
                                color = colors.textSecondary,
                                fontSize = LazyDim.textMono,
                                fontFamily = FontFamily.Monospace,
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        BasicText(
                            text = tool.cost,
                            style = TextStyle(
                                color = colors.textMuted,
                                fontSize = LazyDim.textCost,
                                fontFamily = FontFamily.Monospace,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                        Spacer(modifier = Modifier.width(LazyDim.gap10))
                        val chevronRot by animateFloatAsState(
                            targetValue = if (expanded) 90f else 0f,
                            animationSpec = tween(200, easing = LazyMotion.tailwindEase),
                            label = "toolChevronRot",
                        )
                        LazyIcon(
                            resId = R.drawable.ic_lz_chevron_right,
                            size = 16.dp,
                            tint = colors.textFaint,
                            modifier = Modifier.graphicsLayer { rotationZ = chevronRot },
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) +
                            fadeIn(tween(150, easing = LazyMotion.decelerateMax)),
                        exit = shrinkVertically(tween(150, easing = LazyMotion.accelerateMid)) +
                            fadeOut(tween(100, easing = LazyMotion.accelerateMid)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, top = LazyDim.gap4, bottom = LazyDim.gap6)
                                .clip(RoundedCornerShape(LazyDim.radiusSm))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(LazyDim.radiusSm))
                                .padding(LazyDim.gap10),
                            verticalArrangement = Arrangement.spacedBy(LazyDim.gap4),
                        ) {
                            tool.output.forEach { line ->
                                BasicText(
                                    text = line,
                                    style = TextStyle(
                                        color = colors.textSecondary,
                                        fontSize = LazyDim.textLabel,
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (entry.reply.isNotBlank()) {
            BasicText(
                text = entry.reply,
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = LazyDim.textBody,
                    fontFamily = FontFamily.Default,
                ),
                modifier = Modifier.padding(top = LazyDim.gap12),
            )
        }
    }
}

@Composable
private fun CollapsibleLine(
    iconRes: Int,
    label: String,
    labelMono: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val colors = LazyTokens.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) colors.accent else Color.Transparent,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "collapseRowBg",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "collapseRowFocusAlpha",
    )
    val chevronRot by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(200, easing = LazyMotion.tailwindEase),
        label = "collapseChevron",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            // 3dp 外扩聚焦环画在 clip 之前不被裁切，照 ComposerBar.kt 输入框聚焦环写法
            .drawBehind {
                val ringStroke = 3.dp.toPx()
                drawRoundRect(
                    color = colors.ring.copy(alpha = 0.5f * focusAlpha),
                    topLeft = Offset(-ringStroke, -ringStroke),
                    size = Size(size.width + ringStroke * 2, size.height + ringStroke * 2),
                    cornerRadius = CornerRadius((LazyDim.radiusSm + 3.dp).toPx()),
                    style = Stroke(width = ringStroke),
                )
            }
            .clip(RoundedCornerShape(LazyDim.radiusSm))
            .background(bg)
            .clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (expanded) {
                    collapse {
                        onClick()
                        true
                    }
                } else {
                    expand {
                        onClick()
                        true
                    }
                }
                stateDescription = if (expanded) "已展开" else "已收起"
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
            LazyIcon(iconRes, size = 15.dp, tint = colors.textMuted)
        }
        Spacer(modifier = Modifier.width(LazyDim.gap8))
        BasicText(
            text = label,
            style = TextStyle(
                color = colors.textMuted,
                fontSize = LazyDim.textLabel,
                fontFamily = if (labelMono) FontFamily.Monospace else FontFamily.Default,
            ),
        )
        Spacer(modifier = Modifier.weight(1f))
        LazyIcon(
            resId = R.drawable.ic_lz_chevron_right,
            size = 16.dp,
            tint = colors.textFaint,
            modifier = Modifier.graphicsLayer { rotationZ = chevronRot },
        )
    }
}
