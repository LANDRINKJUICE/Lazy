package io.github.landrindkjuice.lazy.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens
import kotlin.math.roundToInt
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * ⋮ 按钮与浮层卡的一体容器形变（官方 SharedTransitionLayout + sharedBounds 容器形变）：
 * - 闭合钮与左顶栏方钮同款微玻璃、展开卡用 Fluent Acrylic，两者共用同一 sharedBounds key 与弹簧并由 zIndexInOverlay 让展开卡盖在闭合钮之上；
 * - 容器 enter/exit 保持 None（背景层 alpha 恒为 1），三点图标在打开时淡出（只作用于内部 graphicsLayer alpha，不改容器背景 alpha）；菜单切管理卡在同一张卡内原地 AnimatedContent 平滑切换；
 * - 使用默认 renderInOverlayDuringTransition（Overlay 形变置顶、形变结束回原树），RemeasureToBounds 让背景与边框尺寸精确跟随每帧 bounds。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.OverflowMorphHost(
    ui: HomeUiState,
    buttonBounds: Rect?,
    viewModel: HomeViewModel,
    hazeState: HazeState,
) {
    val colors = LazyTokens.colors
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val morphState = rememberSharedContentState(key = "overflow-morph-surface")
    val btnTopDp = with(density) { (buttonBounds?.top ?: 0f).toDp() }
    // 卡片顶边贴按钮下方 5dp（画布 #menuCard top 90px = 按钮底 85px + 5px；shadcn DropdownMenu sideOffset=4 同量级）
    val menuTopDp = with(density) { (buttonBounds?.bottom ?: 0f).toDp() } + 5.dp
    val isCard = ui.popup == HomePopup.OVERFLOW_MENU || ui.popup == HomePopup.CUSTOM_QA

    // 用户拍板：菜单卡 12dp、管理卡 16dp；闭合钮同为 12dp（旧实现把菜单卡也做成 16dp，与文档矛盾）
    val cornerRadius by animateDpAsState(
        targetValue = if (ui.popup == HomePopup.CUSTOM_QA) LazyDim.radiusLg else LazyDim.radiusMd,
        animationSpec = LazyMotion.shapeSpring,
        label = "morphCornerRadius",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isCard) 0f else 1f,
        animationSpec = tween(90, easing = LazyMotion.easyEase),
        label = "overflowIconAlpha",
    )
    val aInteraction = remember { MutableInteractionSource() }
    val aPressed by aInteraction.collectIsPressedAsState()
    val aScale by animateFloatAsState(
        targetValue = if (aPressed) 0.97f else 1f,
        animationSpec = LazyMotion.pillPressSpring,
        label = "overflowBtnPressScale",
    )
    val aBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (aPressed) colors.accent else colors.glassFill,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "overflowBtnBg",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val btnShape = RoundedCornerShape(LazyDim.radiusMd)
    val acrylicStyle = rememberFluentAcrylicStyle(
        containerColor = Color(0xFF17171B),
        luminosityOpacity = 0.2f,
        fallbackColor = Color(0xF017171B),
    )
    val cardGlass = rememberAcrylicModifier(hazeState = hazeState, shape = shape, style = acrylicStyle)
    val rimBrush = glassHighlightBrush()
    // 内容层进出场（容器 sharedBounds 保持 enter/exit=None 让玻璃 alpha 恒 1，内容用 animateEnterExit 单独 fade/scale/slide）：
    // shadcn DropdownMenuContent fade-in-0 + zoom-in-95 + slide-in-from-top-2（-8dp），Fluent 曲线/时长；
    // 退出 120ms（比进入快）走 curveAccelerateMid；pivot 对准 ⋮ 按钮中心在卡片顶边的投影（216→0.898、327→0.933）。
    val cardWidth = if (ui.popup == HomePopup.CUSTOM_QA) LazyDim.customCardWidth else LazyDim.menuCardWidth
    val contentPivot = TransformOrigin(
        pivotFractionX = 1f - (LazyDim.topButton / 2f) / cardWidth,
        pivotFractionY = 0f,
    )
    val enterOffsetPx = with(density) { 8.dp.toPx() }.roundToInt()
    val exitOffsetPx = with(density) { 6.dp.toPx() }.roundToInt()
    val contentEnter = fadeIn(tween(200, easing = LazyMotion.decelerateMax)) +
        scaleIn(
            animationSpec = tween(200, easing = LazyMotion.decelerateMax),
            initialScale = 0.95f,
            transformOrigin = contentPivot,
        ) +
        slideInVertically(
            animationSpec = tween(200, easing = LazyMotion.decelerateMax),
            initialOffsetY = { -enterOffsetPx },
        )
    val contentExit = fadeOut(tween(120, easing = LazyMotion.accelerateMid)) +
        scaleOut(
            animationSpec = tween(120, easing = LazyMotion.accelerateMid),
            targetScale = 0.96f,
            transformOrigin = contentPivot,
        ) +
        slideOutVertically(
            animationSpec = tween(120, easing = LazyMotion.accelerateMid),
            targetOffsetY = { -exitOffsetPx },
        )

    Box(
        modifier = Modifier
            .fillMaxSize()
            // 打开态浮层（及其点外关闭层）压过另一浮层的闭合钮，避免附件卡打开时还能点 ⋮ 绕过关闭
            .zIndex(if (isCard) 10f else 0f),
    ) {
        // 透明点外关闭层：不压暗底层聊天；收回弹簧播放期间也保留防穿透
        if (isCard || isTransitionActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closePopups() },
                    ),
            )
        }

        val b = buttonBounds

        Box(modifier = Modifier.fillMaxSize()) {
            // 分支 A：闭合态 ⋮ 方钮，与左侧顶栏按钮完全同款尺寸/圆角/底色/边框/按压反馈
            if (b != null) {
                AnimatedVisibility(
                    visible = !isCard,
                    enter = EnterTransition.None,
                    exit = ExitTransition.None,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val avScope = this@AnimatedVisibility
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = btnTopDp, end = LazyDim.edge)
                                .sharedBounds(
                                    sharedContentState = morphState,
                                    animatedVisibilityScope = avScope,
                                    enter = EnterTransition.None,
                                    exit = ExitTransition.None,
                                    boundsTransform = BoundsTransform { _, _ -> LazyMotion.morphBoundsSpring },
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                    zIndexInOverlay = 0f,
                                )
                                .size(LazyDim.topButton)
                                .graphicsLayer { scaleX = aScale; scaleY = aScale }
                                .clip(btnShape)
                                .background(aBg)
                                .border(1.dp, colors.border, btnShape)
                                .clickable(
                                    interactionSource = aInteraction,
                                    indication = null,
                                    onClick = { viewModel.openPopup(HomePopup.OVERFLOW_MENU) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            LazyIcon(
                                resId = R.drawable.ic_lz_ellipsis_vertical,
                                size = LazyDim.topIcon,
                                tint = colors.textPrimary,
                                modifier = Modifier.graphicsLayer { alpha = iconAlpha },
                            )
                        }
                    }
                }
            }

            // 分支 B：展开态 Fluent Acrylic 浮层卡共享容器（与闭合钮同一 sharedBounds key 形变衔接，卡内原地 AnimatedContent 平滑切换）
            AnimatedVisibility(
                visible = isCard,
                enter = EnterTransition.None,
                exit = ExitTransition.None,
                modifier = Modifier.fillMaxSize(),
            ) {
                val avScope = this@AnimatedVisibility
                Box(modifier = Modifier.fillMaxSize()) {
                    if (b != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = menuTopDp, end = LazyDim.edge)
                                .sharedBounds(
                                    sharedContentState = morphState,
                                    animatedVisibilityScope = avScope,
                                    enter = EnterTransition.None,
                                    exit = ExitTransition.None,
                                    boundsTransform = BoundsTransform { _, _ -> LazyMotion.morphBoundsSpring },
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                    zIndexInOverlay = 1f,
                                )
                                .then(cardGlass)
                                .border(1.dp, rimBrush, shape)
                                // 消费卡片内部空白点击，防止穿透下层关闭层
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                ),
                            contentAlignment = Alignment.TopEnd,
                        ) {
                            // 内容层用 animateEnterExit 单独进出场（fade/scale/slide），玻璃容器本身 alpha 恒 1；
                            // skipToLookaheadSize 让文字按最终尺寸排版，形变中不被压缩重排。
                            Box(
                                modifier = Modifier
                                    .animateEnterExit(
                                        enter = contentEnter,
                                        exit = contentExit,
                                    )
                                    .skipToLookaheadSize(),
                                contentAlignment = Alignment.TopEnd,
                            ) {
                                // 同一张展开卡内原地平滑切换菜单/管理卡：不关闭重开，宽高用官方 SizeTransform 弹簧过渡
                                AnimatedContent(
                                    targetState = ui.popup == HomePopup.CUSTOM_QA,
                                    transitionSpec = {
                                        (fadeIn(tween(150, easing = LazyMotion.twAnimateEase)) togetherWith fadeOut(tween(110, easing = LazyMotion.twAnimateEase))) using
                                            SizeTransform(clip = true, sizeAnimationSpec = { _, _ -> LazyMotion.sizeMorphSpring })
                                    },
                                    contentAlignment = Alignment.TopEnd,
                                    label = "overflowInPlaceSwitch",
                                ) { isCustom ->
                                    if (isCustom) {
                                        CustomQuickBarContent(ui = ui, viewModel = viewModel)
                                    } else {
                                        OverflowMenuContent(
                                            onNewSession = {
                                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                                viewModel.closePopups()
                                                viewModel.emitToast("新会话将在会话列表接入后开放")
                                            },
                                            onCustomQuickBar = {
                                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                                viewModel.openCustomQuickBar()
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverflowMenuContent(
    onNewSession: () -> Unit,
    onCustomQuickBar: () -> Unit,
) {
    Column(
        modifier = Modifier.width(LazyDim.menuCardWidth).padding(LazyDim.gap4),
        verticalArrangement = Arrangement.spacedBy(LazyDim.gap2),
    ) {
        MenuRow(
            iconRes = R.drawable.ic_lz_plus,
            label = "新会话",
            onClick = onNewSession,
        )
        MenuRow(
            iconRes = R.drawable.ic_lz_sliders_horizontal,
            label = "自定义快捷栏",
            onClick = onCustomQuickBar,
            trailing = {
                LazyIcon(
                    resId = R.drawable.ic_lz_chevron_right,
                    size = 13.dp,
                    tint = LazyTokens.colors.textFaint,
                )
            },
        )
    }
}

@Composable
private fun CustomQuickBarContent(
    ui: HomeUiState,
    viewModel: HomeViewModel,
) {
    val colors = LazyTokens.colors
    val haptic = LocalHapticFeedback.current
    val gridState = rememberLazyGridState()
    val reorderGridState = rememberReorderableLazyGridState(gridState) { from, to ->
        viewModel.moveQuick(from.index, to.index)
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    Column(
        modifier = Modifier.width(LazyDim.customCardWidth).padding(horizontal = LazyDim.gap12, vertical = LazyDim.gap12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "自定义快捷栏",
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = LazyDim.textSection,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(LazyDim.radiusPill))
                    .background(colors.primary)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        viewModel.closePopups()
                    }
                    .padding(horizontal = LazyDim.gap12),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = "完成",
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = LazyDim.textPill,
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
            }
        }

        Spacer(modifier = Modifier.height(LazyDim.gap10))
        BasicText(
            text = "已添加",
            style = TextStyle(
                color = colors.textMuted,
                fontSize = LazyDim.textPill,
                fontFamily = FontFamily.Default,
            ),
        )
        Spacer(modifier = Modifier.height(LazyDim.gap8))

        // 4 列网格：同构胶囊排布整齐，长按拖拽换位由上游 Reorderable Grid 提供与官方 animateItem 让位动画
        val addedRows = ((ui.quickIds.size + 3) / 4).coerceIn(1, 3)
        val gridHeight = (addedRows * 32 + (addedRows - 1) * 6).dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            state = gridState,
            modifier = Modifier.fillMaxWidth().height(gridHeight),
            horizontalArrangement = Arrangement.spacedBy(LazyDim.gap6),
            verticalArrangement = Arrangement.spacedBy(LazyDim.gap6),
            contentPadding = PaddingValues(0.dp),
        ) {
            items(items = ui.quickIds, key = { it }) { qid ->
                ReorderableItem(reorderGridState, key = qid) { isDragging ->
                    val spec = QuickActionCatalog.byId(qid) ?: return@ReorderableItem
                    QuickPill(
                        spec = spec,
                        active = false,
                        onClick = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val s = if (isDragging) 1.05f else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                            ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(LazyDim.gap10))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.border))
        Spacer(modifier = Modifier.height(LazyDim.gap10))

        BasicText(
            text = "可添加",
            style = TextStyle(
                color = colors.textMuted,
                fontSize = LazyDim.textPill,
                fontFamily = FontFamily.Default,
            ),
        )
        Spacer(modifier = Modifier.height(LazyDim.gap6))

        Column(verticalArrangement = Arrangement.spacedBy(LazyDim.gap2)) {
            QuickActionCatalog.all.forEach { item ->
                val added = item.id in ui.quickIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(LazyDim.shadcnRadiusSm))
                        .padding(horizontal = LazyDim.gap8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LazyDim.gap10),
                ) {
                    LazyIcon(item.iconRes, size = 16.dp, tint = colors.textSecondary)
                    BasicText(
                        text = item.label,
                        style = TextStyle(
                            color = colors.textPrimary,
                            fontSize = LazyDim.textSection,
                            fontFamily = FontFamily.Default,
                        ),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    // 纯几何加减符号（矢量圆钮中心严格对齐，不用字符 +- 避免光学偏移）
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (added) colors.dragSurface else colors.glassFill)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                viewModel.toggleQuick(item.id)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (added) {
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(2.dp)
                                    .background(colors.textPrimary),
                            )
                        } else {
                            LazyIcon(R.drawable.ic_lz_plus, size = 14.dp, tint = colors.textPrimary)
                        }
                    }
                }
            }
        }
    }
}
