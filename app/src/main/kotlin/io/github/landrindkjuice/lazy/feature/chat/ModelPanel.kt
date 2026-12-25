package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.snapSliderIndex
import io.github.landrindkjuice.lazy.core.model.stepCenterFraction
import io.github.landrindkjuice.lazy.ui.components.LazySwitch
import io.github.landrindkjuice.lazy.ui.components.PixelIcon
import io.github.landrindkjuice.lazy.ui.components.PixelText
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyType
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 一级生成设置面板（从输入框芯片图标点开）：
 * 行1 模型（展开模型选择卡：已接入提供商筛选 + 搜索 + 单列模型列表）；
 * 行2 思考强度（展开多档英文 wire 滑块）；行3 子代理协作（独立 Switch）。
 * 参考: neobrutalism-components `slider.tsx`、`switch.tsx`、`tabs.tsx`；Eta `Reasoning.kt` wire 值。
 */
@Composable
fun ModelPanel(
    state: ShellUiState,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchState = rememberTextFieldState(initialText = state.modelQuery)
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.distinctUntilChanged().collect { text ->
            onEvent(ShellEvent.ChangeModelQuery(text))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
            .padding(LazyDim.s2),
        verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
    ) {
        // 行 1：模型
        PanelRow(
            iconRes = R.drawable.ic_px_cpu,
            label = "模型",
            value = state.currentModelName,
            expanded = state.openSection == SECTION_MODEL,
            onClick = { onEvent(ShellEvent.ToggleSection(SECTION_MODEL)) },
        )
        if (state.openSection == SECTION_MODEL) {
            ModelSelectCard(
                state = state,
                searchContent = { modifierInner ->
                    BasicTextField(
                        state = searchState,
                        modifier = modifierInner,
                        textStyle = LazyType.body(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        cursorBrush = SolidColor(LazyColors.Ink),
                        decorator = TextFieldDecorator { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                                if (searchState.text.isEmpty()) {
                                    PixelText(text = "搜索模型", muted = true, fill = false)
                                }
                                innerTextField()
                            }
                        },
                    )
                },
                onEvent = onEvent,
            )
        }

        // 行 2：思考强度
        PanelRow(
            iconRes = R.drawable.ic_px_zap,
            label = "思考强度",
            value = state.selectedEffort,
            expanded = state.openSection == SECTION_EFFORT,
            onClick = { onEvent(ShellEvent.ToggleSection(SECTION_EFFORT)) },
        )
        if (state.openSection == SECTION_EFFORT) {
            EffortSlider(
                levels = state.effortLevels,
                selectedIndex = state.effortLevels.indexOf(state.selectedEffort).coerceAtLeast(0),
                onSelect = { index -> onEvent(ShellEvent.SelectEffortIndex(index)) },
            )
        }

        // 行 3：子代理协作（行内独立开关，无解释文字）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.h48)
                .padding(horizontal = LazyDim.s2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelIcon(R.drawable.ic_px_git_branch, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
            PixelText(
                text = "子代理协作",
                modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
            )
            LazySwitch(
                checked = state.subAgentEnabled,
                onCheckedChange = { onEvent(ShellEvent.ToggleSubAgent) },
            )
        }
    }
}

@Composable
private fun PanelRow(
    iconRes: Int,
    label: String,
    value: String,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LazyDim.h48)
            .background(if (expanded) LazyColors.SurfaceAlt else LazyColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = LazyDim.s2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelIcon(iconRes, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
        PixelText(
            text = label,
            modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
            maxLines = 1,
        )
        PixelText(text = value, muted = true, maxLines = 1, fill = false)
        PixelIcon(
            resId = if (expanded) R.drawable.ic_px_chevron_down else R.drawable.ic_px_chevron_right,
            contentDescription = null,
            modifier = Modifier.size(LazyDim.iconSm).padding(start = LazyDim.s1),
            tint = LazyColors.Muted,
        )
    }
}

@Composable
private fun ModelSelectCard(
    state: ShellUiState,
    searchContent: @Composable (Modifier) -> Unit,
    onEvent: (ShellEvent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border)
            .padding(LazyDim.s2),
        verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
    ) {
        // 已添加提供商横滑筛选条
        LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.s1)) {
            items(items = state.providers, key = { it.id }) { provider ->
                val active = provider.id == state.selectedProviderId
                Box(
                    modifier = Modifier
                        .height(LazyDim.h32)
                        .pixelBox(
                            background = if (active) LazyColors.Main else LazyColors.Surface,
                            borderWidth = LazyDim.border,
                        )
                        .clickable { onEvent(ShellEvent.SelectProvider(provider.id)) }
                        .padding(horizontal = LazyDim.s2),
                    contentAlignment = Alignment.Center,
                ) {
                    PixelText(text = provider.label, maxLines = 1, fill = false)
                }
            }
        }

        // 搜索行
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.h32)
                .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border)
                .padding(horizontal = LazyDim.s2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelIcon(R.drawable.ic_px_search, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm), tint = LazyColors.Muted)
            searchContent(Modifier.weight(1f).padding(start = LazyDim.s2))
        }

        // 单列模型列表（4 行可视，内部滚动）
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.px(420)),
            verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
        ) {
            items(items = state.visibleModels, key = { it.id }) { model ->
                val selected = model.id == state.selectedModelId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LazyDim.h32)
                        .pixelBox(
                            background = if (selected) LazyColors.Main else LazyColors.Surface,
                            borderWidth = LazyDim.border,
                        )
                        .clickable { onEvent(ShellEvent.SelectModel(model.id)) }
                        .padding(horizontal = LazyDim.s2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PixelText(text = model.displayName, modifier = Modifier.weight(1f), maxLines = 1)
                    if (selected) {
                        PixelIcon(R.drawable.ic_px_check, contentDescription = null, modifier = Modifier.size(LazyDim.iconSm))
                    }
                }
            }
        }
    }
}

@Composable
private fun EffortSlider(
    levels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val safeCount = levels.size.coerceAtLeast(1)
    val safeIndex = selectedIndex.coerceIn(0, safeCount - 1)
    val label = levels.getOrElse(safeIndex) { levels.firstOrNull().orEmpty() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = LazyDim.s1),
        verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
    ) {
        // 当前英文 wire 档位小方牌
        Box(
            modifier = Modifier
                .height(LazyDim.h32)
                .pixelBox(background = LazyColors.Main, borderWidth = LazyDim.border)
                .padding(horizontal = LazyDim.s2),
            contentAlignment = Alignment.Center,
        ) {
            PixelText(text = label, maxLines = 1, fill = false)
        }

        // 像素滑轨（拖动选档走吸附函数）+ 下方等分刻度（点按选档）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.px(96))
                .pointerInput(levels.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            onSelect(snapSliderIndex(offset.x, size.width.toFloat(), levels.size))
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            onSelect(snapSliderIndex(change.position.x, size.width.toFloat(), levels.size))
                        },
                    )
                },
        ) {
            val borderPx = LazyDim.border
            val trackH = LazyDim.px(36)
            val thumbSize = LazyDim.px(60)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val b = borderPx.toPx()
                val tH = trackH.toPx()
                val th = thumbSize.toPx()
                val yTrack = (size.height - tH) / 2f
                val innerH = (tH - 2f * b).coerceAtLeast(1f)
                val centerX = stepCenterFraction(safeIndex, safeCount) * size.width

                // 轨道外框与内底
                drawRect(color = LazyColors.Ink, topLeft = Offset(0f, yTrack), size = Size(size.width, tH))
                drawRect(
                    color = LazyColors.Surface,
                    topLeft = Offset(b, yTrack + b),
                    size = Size((size.width - 2f * b).coerceAtLeast(0f), innerH),
                )
                // 已选黄色填充（从轨道内左沿到滑块中心）
                val fillW = (centerX - b).coerceIn(0f, (size.width - 2f * b).coerceAtLeast(0f))
                drawRect(color = LazyColors.Main, topLeft = Offset(b, yTrack + b), size = Size(fillW, innerH))

                // 滑块方块（外黑内白）
                val left = (centerX - th / 2f).coerceIn(0f, (size.width - th).coerceAtLeast(0f))
                val yThumb = (size.height - th) / 2f
                drawRect(color = LazyColors.Ink, topLeft = Offset(left, yThumb), size = Size(th, th))
                drawRect(
                    color = LazyColors.Surface,
                    topLeft = Offset(left + b, yThumb + b),
                    size = Size((th - 2f * b).coerceAtLeast(0f), (th - 2f * b).coerceAtLeast(0f)),
                )
            }
        }

        // 下方等分可点击刻度（与滑块中心同 stepCenterFraction 公式）
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LazyDim.s1)) {
            levels.forEachIndexed { index, wire ->
                val active = index == safeIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(LazyDim.h40)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (active) LazyDim.s2 else LazyDim.s1)
                            .background(if (active) LazyColors.Ink else LazyColors.Muted),
                    )

                }
            }
        }
    }
}

@Preview(widthDp = 375, heightDp = 640, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ModelPanelPreview() {
    ModelPanel(
        state = ShellReducer.initialState().copy(openSection = SECTION_MODEL, modelPanelOpen = true),
        onEvent = {},
    )
}
