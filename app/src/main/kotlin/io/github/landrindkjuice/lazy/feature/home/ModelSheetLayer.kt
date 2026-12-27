package io.github.landrindkjuice.lazy.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composeunstyled.UnstyledSlider
import dev.chrisbanes.haze.HazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens
import kotlin.math.roundToInt

/**
 * 非全屏底部亚克力玻璃模型弹层（与「模型」胶囊对应）：
 * 结构保持模型列表组 + 思考强度组 + 子代理开关行；滑入滑出走官方 spring 物理弹簧，底层聊天不跑转场。
 */
@Composable
fun ModelSheetLayer(
    ui: HomeUiState,
    viewModel: HomeViewModel,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val colors = LazyTokens.colors
    val haptic = LocalHapticFeedback.current
    val open = ui.popup == HomePopup.MODEL_SHEET
    val sheetShape = RoundedCornerShape(topStart = LazyDim.radiusSheet, topEnd = LazyDim.radiusSheet)
    val acrylicStyle = rememberFluentAcrylicStyle(
        containerColor = Color(0xFF1E1E23),
        luminosityOpacity = 0.2f,
        fallbackColor = Color(0xF01E1E23),
    )
    val acrylic = rememberAcrylicModifier(hazeState = hazeState, shape = sheetShape, style = acrylicStyle)
    val rimBrush = glassHighlightBrush()

    Box(modifier = modifier.fillMaxSize()) {
        // Smoke 压暗遮罩（Fluent 规范仅模态弹层使用），点击关闭
        AnimatedVisibility(
            visible = open,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(120)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closePopups() },
                    ),
            )
        }

        AnimatedVisibility(
            visible = open,
            enter = slideInVertically(
                animationSpec = LazyMotion.sheetSlideIn,
                initialOffsetY = { full -> full },
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                animationSpec = LazyMotion.sheetSlideOut,
                targetOffsetY = { full -> full },
            ) + fadeOut(tween(120)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(24.dp, sheetShape, clip = false)
                    .then(acrylic)
                    .border(1.dp, rimBrush, sheetShape)
                    // 消费弹层内部空白/把手区域点击，避免穿透到底层 Smoke 关闭遮罩
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = LazyDim.gap12),
            ) {
                // 顶部把手视觉
                Box(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(LazyDim.radiusPill))
                            .background(colors.borderStrong),
                    )
                }

                // 模型分组头行
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(horizontal = LazyDim.edge)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { viewModel.toggleModelSection() },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "模型",
                        style = TextStyle(
                            color = colors.textPrimary,
                            fontSize = LazyDim.textSection,
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    val selectedName = HomeViewModel.MODELS.firstOrNull { it.id == ui.selectedModelId }?.displayName ?: ui.selectedModelId
                    BasicText(
                        text = selectedName,
                        style = TextStyle(
                            color = colors.textMuted,
                            fontSize = LazyDim.textLabel,
                            fontFamily = FontFamily.Default,
                        ),
                    )
                    Spacer(modifier = Modifier.width(LazyDim.gap6))
                    val rotation by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (ui.modelSectionOpen) 0f else -90f,
                        animationSpec = tween(200, easing = LazyMotion.tailwindEase),
                        label = "modelChevronRot",
                    )
                    LazyIcon(
                        resId = R.drawable.ic_lz_chevron_down,
                        size = 16.dp,
                        tint = colors.textMuted,
                        modifier = Modifier.graphicsLayer { rotationZ = rotation },
                    )
                }

                AnimatedVisibility(
                    visible = ui.modelSectionOpen,
                    enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) +
                        fadeIn(tween(150, easing = LazyMotion.decelerateMax)),
                    exit = shrinkVertically(tween(150, easing = LazyMotion.accelerateMid)) +
                        fadeOut(tween(100, easing = LazyMotion.accelerateMid)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.edge),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.gap10),
                    ) {
                        // 提供商小胶囊筛选
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.gap8)) {
                            items(items = HomeViewModel.PROVIDERS, key = { it.id }) { p ->
                                val selected = ui.providerFilter == p.id
                                Box(
                                    modifier = Modifier
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(LazyDim.radiusPill))
                                        .background(if (selected) colors.primary else colors.glassFill)
                                        .border(1.dp, if (selected) colors.primary else colors.border, RoundedCornerShape(LazyDim.radiusPill))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                            viewModel.setProviderFilter(p.id)
                                        }
                                        .padding(horizontal = LazyDim.gap12),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = p.label,
                                        style = TextStyle(
                                            color = if (selected) colors.onPrimary else colors.textSecondary,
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
                        }

                        // 搜索框
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(RoundedCornerShape(LazyDim.radiusSm))
                                .background(colors.glassFill)
                                .border(1.dp, colors.border, RoundedCornerShape(LazyDim.radiusSm))
                                .padding(horizontal = LazyDim.gap10),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(LazyDim.gap8),
                        ) {
                            LazyIcon(R.drawable.ic_lz_search, size = 14.dp, tint = colors.textMuted)
                            BasicTextField(
                                value = ui.modelQuery,
                                onValueChange = { viewModel.setModelQuery(it) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = colors.textPrimary,
                                    fontSize = LazyDim.textLabel,
                                    fontFamily = FontFamily.Default,
                                ),
                                cursorBrush = SolidColor(colors.primary),
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (ui.modelQuery.isEmpty()) {
                                            BasicText(
                                                text = "搜索模型",
                                                style = TextStyle(
                                                    color = colors.textMuted,
                                                    fontSize = LazyDim.textLabel,
                                                    fontFamily = FontFamily.Default,
                                                ),
                                            )
                                        }
                                        inner()
                                    }
                                },
                            )
                        }

                        // 模型列表
                        val filteredModels = HomeViewModel.MODELS.filter { m ->
                            val provOk = ui.providerFilter == "all" || m.providerId == ui.providerFilter
                            val queryOk = ui.modelQuery.isBlank() || m.displayName.contains(ui.modelQuery.trim(), ignoreCase = true)
                            provOk && queryOk
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp),
                            verticalArrangement = Arrangement.spacedBy(LazyDim.gap2),
                        ) {
                            items(items = filteredModels, key = { it.id }) { model ->
                                val selected = ui.selectedModelId == model.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(LazyDim.radiusSm))
                                        .background(if (selected) colors.dragSurface else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (selected) colors.border else Color.Transparent,
                                            RoundedCornerShape(LazyDim.radiusSm),
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                            viewModel.selectModel(model.id)
                                        }
                                        .padding(horizontal = LazyDim.gap12),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    BasicText(
                                        text = model.displayName,
                                        style = TextStyle(
                                            color = if (selected) colors.textPrimary else colors.textSecondary,
                                            fontSize = LazyDim.textSection,
                                            fontFamily = FontFamily.Default,
                                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (selected) {
                                        LazyIcon(R.drawable.ic_lz_check, size = 15.dp, tint = colors.primary)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }

                Spacer(modifier = Modifier.height(LazyDim.gap10))
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.edge).height(1.dp).background(colors.border))

                // 思考强度折叠行
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(horizontal = LazyDim.edge)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { viewModel.toggleEffortSection() },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "思考强度",
                        style = TextStyle(
                            color = colors.textPrimary,
                            fontSize = LazyDim.textSection,
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    BasicText(
                        text = ui.reasoningEffort,
                        style = TextStyle(
                            color = colors.textMuted,
                            fontSize = LazyDim.textLabel,
                            fontFamily = FontFamily.Monospace,
                        ),
                    )
                    Spacer(modifier = Modifier.width(LazyDim.gap6))
                    val effortRot by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (ui.effortSectionOpen) 0f else -90f,
                        animationSpec = tween(200, easing = LazyMotion.tailwindEase),
                        label = "effortChevronRot",
                    )
                    LazyIcon(
                        resId = R.drawable.ic_lz_chevron_down,
                        size = 16.dp,
                        tint = colors.textMuted,
                        modifier = Modifier.graphicsLayer { rotationZ = effortRot },
                    )
                }

                AnimatedVisibility(
                    visible = ui.effortSectionOpen,
                    enter = expandVertically(tween(200, easing = LazyMotion.decelerateMax)) +
                        fadeIn(tween(150, easing = LazyMotion.decelerateMax)),
                    exit = shrinkVertically(tween(150, easing = LazyMotion.accelerateMid)) +
                        fadeOut(tween(100, easing = LazyMotion.accelerateMid)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.edge).padding(bottom = LazyDim.gap12),
                        verticalArrangement = Arrangement.spacedBy(LazyDim.gap8),
                    ) {
                        val currentIdx = HomeViewModel.EFFORT_WIRES.indexOf(ui.reasoningEffort).coerceAtLeast(0)
                        UnstyledSlider(
                            value = currentIdx.toFloat(),
                            onValueChange = { raw ->
                                val nextIdx = raw.roundToInt().coerceIn(0, HomeViewModel.EFFORT_WIRES.lastIndex)
                                if (nextIdx != currentIdx) {
                                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    viewModel.setReasoningEffort(HomeViewModel.EFFORT_WIRES[nextIdx])
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(28.dp),
                            valueRange = 0f..(HomeViewModel.EFFORT_WIRES.lastIndex.toFloat()),
                            steps = HomeViewModel.EFFORT_WIRES.size - 2,
                            track = { s ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(LazyDim.radiusPill))
                                        .background(colors.switchOffTrack),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(s.fraction.coerceIn(0f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(LazyDim.radiusPill))
                                            .background(colors.primary),
                                    )
                                }
                            },
                            thumb = { sliderState ->
                                // 上游 SliderState 暴露 isDragging / isPressed / isFocused（Slider.kt:102-104），对应 shadcn Thumb ring 光环反馈
                                val ringAlpha by androidx.compose.animation.core.animateFloatAsState(
                                    targetValue = if (sliderState.isDragging || sliderState.isPressed || sliderState.isFocused) 1f else 0f,
                                    animationSpec = tween(150, easing = LazyMotion.tailwindEase),
                                    label = "sliderThumbRing",
                                )
                                Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .border(3.dp, colors.ring.copy(alpha = 0.5f * ringAlpha), CircleShape),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(colors.primary)
                                            .border(1.dp, colors.borderStrong, CircleShape),
                                    )
                                }
                            },
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.gap6)) {
                            items(items = HomeViewModel.EFFORT_WIRES, key = { it }) { wire ->
                                val active = ui.reasoningEffort == wire
                                Box(
                                    modifier = Modifier
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(LazyDim.radiusPill))
                                        .background(if (active) colors.primary else colors.glassFill)
                                        .border(1.dp, if (active) colors.primary else colors.border, RoundedCornerShape(LazyDim.radiusPill))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                            viewModel.setReasoningEffort(wire)
                                        }
                                        .padding(horizontal = LazyDim.gap10),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = wire,
                                        style = TextStyle(
                                            color = if (active) colors.onPrimary else colors.textSecondary,
                                            fontSize = LazyDim.textPill,
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip,
                                    )
                                }
                            }
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = LazyDim.edge).height(1.dp).background(colors.border))

                // 子代理协作行：行级 toggleable(Role.Switch) 唯一拥有交互，开关传 onCheckedChange = null 只负责视觉
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = LazyDim.edge)
                        .toggleable(
                            value = ui.subAgentEnabled,
                            enabled = true,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Switch,
                            onValueChange = { next ->
                                haptic.performHapticFeedback(if (next) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                viewModel.setSubAgentEnabled(next)
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "子代理协作",
                        style = TextStyle(
                            color = colors.textPrimary,
                            fontSize = LazyDim.textSection,
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    LazyToggleSwitch(
                        checked = ui.subAgentEnabled,
                        onCheckedChange = null,
                    )
                }
            }
        }
    }
}
