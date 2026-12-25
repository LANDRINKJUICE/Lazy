package io.github.landrindkjuice.lazy.feature.home
import dev.chrisbanes.haze.HazeState
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.animateColorAsState

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * 可横向滑动、可长按拖拽换位、顺序持久化的快捷胶囊栏。
 * 使用官方 LazyRow 管横滑手势，上游 Reorderable 管长按拖拽与让位动画，二者手势不冲突。
 */
@Composable
fun QuickActionsBar(
    ui: HomeUiState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.moveQuick(from.index, to.index)
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    LazyRow(
        state = lazyListState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
        horizontalArrangement = Arrangement.spacedBy(LazyDim.gap8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = ui.quickIds, key = { it }) { id ->
            ReorderableItem(reorderState, key = id) { isDragging ->
                val spec = QuickActionCatalog.byId(id) ?: return@ReorderableItem
                val active = spec.id == "voice" && ui.voiceListening
                val dragScale by animateFloatAsState(
                    targetValue = if (isDragging) 1.05f else 1f,
                    animationSpec = LazyMotion.snapSpring,
                    label = "quickDragScale",
                )
                QuickPill(
                    spec = spec,
                    active = active,
                    onClick = { viewModel.onQuickActionClick(id) },
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = dragScale
                            scaleY = dragScale
                        }
                        .shadow(
                            elevation = if (isDragging) 10.dp else 0.dp,
                            shape = RoundedCornerShape(LazyDim.radiusPill),
                            clip = false,
                        )
                        .longPressDraggableHandle(
                            onDragStarted = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun VoiceWaveBars() {
    val transition = rememberInfiniteTransition(label = "voiceWave")
    val a by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(460, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "waveA",
    )
    val b by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(560, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "waveB",
    )
    val c by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(390, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "waveC",
    )
    val factors = listOf(a, b, c, a * 0.8f + 0.2f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        factors.forEach { f ->
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height((6 + 10 * f).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(LazyTokens.colors.textSecondary),
            )
        }
    }
}

@Composable
fun ComposerBar(
    ui: HomeUiState,
    viewModel: HomeViewModel,
    onPlusBounds: (Rect) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val colors = LazyTokens.colors
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sendInteraction = remember { MutableInteractionSource() }
    val sendPressed by sendInteraction.collectIsPressedAsState()
    val sendScale by animateFloatAsState(
        targetValue = if (sendPressed) 0.93f else 1f,
        animationSpec = LazyMotion.pressSpring,
        label = "sendScale",
    )
    val inputShape = RoundedCornerShape(LazyDim.radiusLg)
    // 输入框本体直接挂 Haze 亚克力模糊玻璃（与管理卡同源的烟熏磨砂柔光配方），不再刷死色底
    val inputAcrylic = rememberAcrylicModifier(
        hazeState = hazeState,
        shape = inputShape,
        style = rememberFluentAcrylicStyle(
            containerColor = androidx.compose.ui.graphics.Color(0xFF1C1C21),
            luminosityOpacity = 0.15f,
            fallbackColor = androidx.compose.ui.graphics.Color(0xF21C1C21),
        ),
    )
    // shadcn InputGroup focus-visible 状态：BasicTextField interactionSource + collectIsFocusedAsState 精确追踪文本焦点
    val inputInteraction = remember { MutableInteractionSource() }
    val inputFocused by inputInteraction.collectIsFocusedAsState()
    val focusProgress by animateFloatAsState(
        targetValue = if (inputFocused) 1f else 0f,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "inputFocusProgress",
    )
    val inputBorder by animateColorAsState(
        targetValue = if (inputFocused) colors.ring else colors.borderStrong,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "inputBorderColor",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LazyDim.edge)
            .navigationBarsPadding()
            .padding(bottom = LazyDim.gap8),
    ) {
        QuickActionsBar(ui = ui, viewModel = viewModel)
        Spacer(modifier = Modifier.height(LazyDim.gap10))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 3dp 外扩聚焦光环画在框外不占布局偏移（放在 clip 之前不被裁切），输入框左缘与胶囊严格对齐 x=16dp
                .drawBehind {
                    val ringStroke = 3.dp.toPx()
                    drawRoundRect(
                        color = colors.ring.copy(alpha = 0.5f * focusProgress),
                        topLeft = Offset(-ringStroke, -ringStroke),
                        size = Size(size.width + ringStroke * 2, size.height + ringStroke * 2),
                        cornerRadius = CornerRadius((LazyDim.radiusLg + 3.dp).toPx()),
                        style = Stroke(width = ringStroke),
                    )
                }
                .height(LazyDim.inputHeight)
                .then(inputAcrylic)
                .border(1.dp, inputBorder, inputShape)
                .padding(LazyDim.gap8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LazyDim.gap10),
        ) {
            // 左格 + 钮：位置恒定，任何状态不换位
            SquareIconButton(
                onClick = { viewModel.openPopup(HomePopup.ATTACH) },
                size = LazyDim.composerButton,
                ghost = true,
                modifier = Modifier.onGloballyPositioned { coords ->
                    onPlusBounds(coords.boundsInRoot())
                },
            ) {
                LazyIcon(R.drawable.ic_lz_plus, size = LazyDim.topIcon, tint = colors.textPrimary)
            }

            // 中格：收音开启时前置小声波律动条，文字输入始终可用
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LazyDim.gap8),
            ) {
                if (ui.voiceListening) {
                    VoiceWaveBars()
                }
                BasicTextField(
                    value = ui.draft,
                    onValueChange = { viewModel.setDraft(it) },
                    interactionSource = inputInteraction,
                    modifier = Modifier.weight(1f),
                    textStyle = TextStyle(
                        color = colors.textPrimary,
                        fontSize = LazyDim.textBody,
                        fontFamily = FontFamily.Default,
                    ),
                    maxLines = 1,
                    cursorBrush = SolidColor(colors.primary),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (ui.draft.isEmpty()) {
                                BasicText(
                                    text = if (ui.voiceListening) "正在聆听…" else "发消息…",
                                    style = TextStyle(
                                        color = colors.textMuted,
                                        fontSize = LazyDim.textBody,
                                        fontFamily = FontFamily.Default,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                )
                            }
                            inner()
                        }
                    },
                )
            }

            // 右格主按钮：只由模型是否运行决定（运行中 ■ 停止模型，平时 ↑ 发送），与语音收音正交不互斥
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = sendScale
                        scaleY = sendScale
                    }
                    .size(LazyDim.composerButton)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .clickable(
                        interactionSource = sendInteraction,
                        indication = null,
                    ) {
                        haptic.performHapticFeedback(
                            if (ui.agentRunning) HapticFeedbackType.Reject else HapticFeedbackType.Confirm,
                        )
                        if (!ui.agentRunning) {
                            keyboardController?.hide()
                        }
                        viewModel.onPrimaryComposerAction()
                    },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = ui.agentRunning,
                    transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(90)) },
                    contentAlignment = Alignment.Center,
                    label = "sendStopCrossfade",
                ) { running ->
                    if (running) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(colors.onPrimary),
                        )
                    } else {
                        LazyIcon(
                            R.drawable.ic_lz_arrow_up,
                            size = LazyDim.sendIcon,
                            tint = colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}
