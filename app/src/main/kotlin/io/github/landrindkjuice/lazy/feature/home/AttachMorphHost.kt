package io.github.landrindkjuice.lazy.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens
import kotlin.math.roundToInt

/**
 * 输入框左 + 按钮与附件浮层卡的一体容器形变（照 `OverflowMorphHost` 的官方 SharedTransitionLayout +
 * sharedBounds 容器形变，不另造一套动效）：
 * - 闭合态 + 钮（40dp、圆角 12dp、ghost 透明底，与输入框里的原 + 钮同款）与展开态 Fluent Acrylic
 *   浮层卡共用同一 sharedBounds key 与 `morphBoundsSpring`，`+` 图标在打开时淡出；
 * - 卡片锚在 + 钮正上方 6dp：宽 188dp、两行菜单（文件夹 / 图片）、p-1=4dp、行高 32dp、行距 2dp、圆角 12→16dp；
 * - 关闭由透明点外关闭层负责，返回由首页 BackHandler 负责；不跑页面转场。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.AttachMorphHost(
    ui: HomeUiState,
    plusButtonBounds: Rect?,
    viewModel: HomeViewModel,
    hazeState: HazeState,
    onFolder: () -> Unit,
    onImage: () -> Unit,
) {
    val colors = LazyTokens.colors
    val density = LocalDensity.current
    val morphState = rememberSharedContentState(key = "attach-morph-surface")
    val isCard = ui.popup == HomePopup.ATTACH
    val b = plusButtonBounds

    val cornerRadius by animateDpAsState(
        targetValue = if (isCard) LazyDim.radiusLg else LazyDim.radiusMd,
        animationSpec = LazyMotion.shapeSpring,
        label = "attachMorphCornerRadius",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isCard) 0f else 1f,
        animationSpec = tween(90, easing = LazyMotion.easyEase),
        label = "attachIconAlpha",
    )
    val aInteraction = remember { MutableInteractionSource() }
    val aPressed by aInteraction.collectIsPressedAsState()
    val aScale by animateFloatAsState(
        targetValue = if (aPressed) 0.97f else 1f,
        animationSpec = LazyMotion.pillPressSpring,
        label = "attachBtnPressScale",
    )
    val aBg by animateColorAsState(
        targetValue = if (aPressed) colors.accent else Color.Transparent,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "attachBtnBg",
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
    // 卡片在 + 钮上方（side=top），对应 shadcn data-[side=top]:slide-in-from-bottom-2（+8dp→0），
    // 退出 120ms 走 curveAccelerateMid；pivot 对准 + 钮中心在卡片下边的投影（20/188 ≈ 0.106，y=1）。
    val contentPivot = TransformOrigin(
        pivotFractionX = (LazyDim.composerButton / 2f) / 188.dp,
        pivotFractionY = 1f,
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
            initialOffsetY = { enterOffsetPx },
        )
    val contentExit = fadeOut(tween(120, easing = LazyMotion.accelerateMid)) +
        scaleOut(
            animationSpec = tween(120, easing = LazyMotion.accelerateMid),
            targetScale = 0.96f,
            transformOrigin = contentPivot,
        ) +
        slideOutVertically(
            animationSpec = tween(120, easing = LazyMotion.accelerateMid),
            targetOffsetY = { exitOffsetPx },
        )

    Box(
        modifier = Modifier
            .fillMaxSize()
            // 打开态浮层（及其点外关闭层）压过另一浮层的闭合钮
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

        if (b != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 分支 A：闭合态 + 钮（与输入框内原 + 钮同款 40dp / 圆角 12dp / ghost 透明底）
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
                                .align(Alignment.TopStart)
                                .offset { IntOffset(b.left.roundToInt(), b.top.roundToInt()) }
                                .sharedBounds(
                                    sharedContentState = morphState,
                                    animatedVisibilityScope = avScope,
                                    enter = EnterTransition.None,
                                    exit = ExitTransition.None,
                                    boundsTransform = BoundsTransform { _, _ -> LazyMotion.morphBoundsSpring },
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                    zIndexInOverlay = 0f,
                                )
                                .size(LazyDim.composerButton)
                                .graphicsLayer { scaleX = aScale; scaleY = aScale }
                                .clip(btnShape)
                                .background(aBg)
                                .border(1.dp, Color.Transparent, btnShape)
                                .clickable(
                                    interactionSource = aInteraction,
                                    indication = null,
                                    onClick = { viewModel.openPopup(HomePopup.ATTACH) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            LazyIcon(
                                resId = R.drawable.ic_lz_plus,
                                size = LazyDim.topIcon,
                                tint = colors.textPrimary,
                                modifier = Modifier.graphicsLayer { alpha = iconAlpha },
                            )
                        }
                    }
                }

                // 分支 B：展开态 Fluent Acrylic 浮层卡（与 + 钮同一 sharedBounds key 形变衔接）
                AnimatedVisibility(
                    visible = isCard,
                    enter = EnterTransition.None,
                    exit = ExitTransition.None,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val avScope = this@AnimatedVisibility
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset {
                                    val gap = with(density) { 6.dp.toPx() }
                                    val cardHeight = with(density) { AttachCardHeight.toPx() }
                                    IntOffset(
                                        b.left.roundToInt(),
                                        (b.top - gap - cardHeight).roundToInt(),
                                    )
                                }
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
                            contentAlignment = Alignment.TopStart,
                        ) {
                            Box(
                                modifier = Modifier
                                    .animateEnterExit(
                                        enter = contentEnter,
                                        exit = contentExit,
                                    )
                                    .skipToLookaheadSize(),
                            ) {
                                AttachMenuContent(onFolder = onFolder, onImage = onImage)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 附件卡内容高度：两行 MenuRow（32dp）+ 行距 2dp + 外框 p-1（4dp×2）。 */
private val AttachCardHeight = 74.dp

@Composable
private fun AttachMenuContent(
    onFolder: () -> Unit,
    onImage: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.width(188.dp).padding(LazyDim.gap4),
        verticalArrangement = Arrangement.spacedBy(LazyDim.gap2),
    ) {
        MenuRow(
            iconRes = R.drawable.ic_lz_folder,
            label = "文件夹",
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onFolder()
            },
        )
        MenuRow(
            iconRes = R.drawable.ic_lz_image,
            label = "图片",
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onImage()
            },
        )
    }
}
