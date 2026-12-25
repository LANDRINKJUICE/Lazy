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
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import kotlin.math.roundToInt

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
    val topBarGlassStyle = rememberFluentAcrylicStyle(
        containerColor = androidx.compose.ui.graphics.Color(0xFF1C1C21),
        luminosityOpacity = 0.15f,
        fallbackColor = androidx.compose.ui.graphics.Color(0xF21C1C21),
    )
    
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

            // 顶栏：悬浮 Haze 玻璃栏（无实色 background），聊天文字可从顶栏玻璃后滚过模糊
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

            // 附件 + 浮层卡（非全屏、自管）
            AttachPopupLayer(
                visible = ui.popup == HomePopup.ATTACH,
                anchorBounds = plusButtonBounds,
                onClose = { viewModel.closePopups() },
                onFolder = {
                    viewModel.closePopups()
                    viewModel.emitToast("双栏文件页将在后续接入")
                },
                onImage = {
                    viewModel.closePopups()
                    pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxSize().zIndex(10f),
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = hazeStyle,
                performanceMode = HazePerformanceMode.Quality,
            )
            .statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = LazyDim.edge),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.CenterStart),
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
        // 羽化细分割线
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.border),
        )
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
                enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(150, easing = LazyMotion.decelerateMax)) + fadeOut(tween(110)),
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

        Column(verticalArrangement = Arrangement.spacedBy(LazyDim.gap2)) {
            entry.tools.forEach { tool ->
                val expanded = tool.id in expandedTools
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .clip(RoundedCornerShape(LazyDim.radiusSm))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { viewModel.toggleTool(tool.id) },
                            ),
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
                        val chevronRot by androidx.compose.animation.core.animateFloatAsState(
                            targetValue = if (expanded) 90f else 0f,
                            animationSpec = LazyMotion.snapSpring,
                            label = "toolChevronRot",
                        )
                        LazyIcon(
                            resId = R.drawable.ic_lz_chevron_right,
                            size = 13.dp,
                            tint = colors.textFaint,
                            modifier = Modifier.graphicsLayer { rotationZ = chevronRot },
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) + fadeIn(tween(160)),
                        exit = shrinkVertically(tween(150, easing = LazyMotion.decelerateMax)) + fadeOut(tween(110)),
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
    val chevronRot by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = LazyMotion.snapSpring,
        label = "collapseChevron",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(LazyDim.radiusSm))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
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
            size = 14.dp,
            tint = colors.textFaint,
            modifier = Modifier.graphicsLayer { rotationZ = chevronRot },
        )
    }
}

/**
 * 输入框左 + 附件浮层卡：用官方 scaleIn/fadeIn/slideInVertically 以按钮左下角为原点顺滑弹出，非全屏。
 */
@Composable
private fun AttachPopupLayer(
    visible: Boolean,
    anchorBounds: Rect?,
    onClose: () -> Unit,
    onFolder: () -> Unit,
    onImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val colors = LazyTokens.colors
    val cardWidth = 188.dp
    val cardHeight = 94.dp

    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = visible,
            enter = EnterTransition.None,
            exit = ExitTransition.None,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = androidx.compose.animation.scaleIn(
                initialScale = 0.95f,
                animationSpec = tween(180, easing = LazyMotion.decelerateMax),
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.1f, 1f),
            ) + fadeIn(tween(150)) + androidx.compose.animation.slideInVertically(
                initialOffsetY = { 12 },
                animationSpec = tween(180, easing = LazyMotion.decelerateMax),
            ),
            exit = androidx.compose.animation.scaleOut(
                targetScale = 0.96f,
                animationSpec = tween(110),
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.1f, 1f),
            ) + fadeOut(tween(100)),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (anchorBounds != null) {
                Box(
                    modifier = Modifier
                        .offset {
                            val left = anchorBounds.left
                            val top = anchorBounds.top - with(density) { 6.dp.toPx() } - with(density) { cardHeight.toPx() }
                            IntOffset(left.roundToInt(), top.roundToInt())
                        }
                        .width(cardWidth)
                        .height(cardHeight)
                        .clip(RoundedCornerShape(LazyDim.radiusMd))
                        .background(colors.surface)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(LazyDim.radiusMd))
                        // 消费卡片内部点击防止穿透到底层全屏关闭层
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .padding(LazyDim.gap4),
                    contentAlignment = Alignment.TopStart,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(LazyDim.gap2)) {
                        MenuRow(iconRes = R.drawable.ic_lz_folder, label = "文件夹", onClick = onFolder)
                        MenuRow(iconRes = R.drawable.ic_lz_image, label = "图片", onClick = onImage)
                    }
                }
            }
        }
    }
}
