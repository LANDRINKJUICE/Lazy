package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.components.LazyDisclosure
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.components.LazySwitch
import io.github.landrindkjuice.lazy.ui.components.LazyText
import io.github.landrindkjuice.lazy.ui.components.LazyTextRole
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyType
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.roundToInt

/**
 * 一级生成设置面板（从输入框 cpu 图标打开）：
 * 行1 模型（上游 Disclosure 展开：已接入提供商筛选 + 搜索 + 单列模型卡）；
 * 行2 思考强度（上游 Slider 拖动英文 wire 档位 + 下方刻度圆点）；
 * 行3 子代理协作（上游 Switch 行内独立开关）。
 */
@Composable
fun ModelPanel(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

    val searchState = rememberTextFieldState(initialText = state.modelQuery)
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.distinctUntilChanged().collect { text ->
            onEvent(ShellEvent.ChangeModelQuery(text))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(colors.surface)
            .border(LazyDim.hairline, colors.border, shapes.lg)
            .padding(horizontal = LazyDim.s3, vertical = LazyDim.s1),
    ) {
        // 行 1：模型
        LazyDisclosure(
            expanded = state.openSection == SECTION_MODEL,
            onExpandedChange = { target -> onEvent(ShellEvent.SetSectionExpanded(SECTION_MODEL, target)) },
            header = { expanded ->
                PanelHeader(
                    iconRes = R.drawable.ic_lz_cpu,
                    label = "模型",
                    value = state.currentModelName,
                    expanded = expanded,
                    monoValue = appearance.monoCommands,
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = LazyDim.s1, bottom = LazyDim.s2),
                verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.s2)) {
                    items(items = state.providers, key = { it.id }) { provider ->
                        val active = provider.id == state.selectedProviderId
                        Box(
                            modifier = Modifier
                                .height(LazyDim.h8)
                                .clip(shapes.pill)
                                .background(if (active) colors.accentSoft else colors.surface)
                                .border(LazyDim.hairline, if (active) colors.accent else colors.border, shapes.pill)
                                .clickable { onEvent(ShellEvent.SelectProvider(provider.id)) }
                                .padding(horizontal = LazyDim.s3),
                            contentAlignment = Alignment.Center,
                        ) {
                            LazyText(text = provider.label, role = LazyTextRole.XS, medium = active)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LazyDim.h9)
                        .clip(shapes.md)
                        .background(colors.muted)
                        .padding(horizontal = LazyDim.s3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LazyIcon(R.drawable.ic_lz_search, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary)
                    Box(modifier = Modifier.weight(1f).padding(start = LazyDim.s2)) {
                        BasicTextField(
                            state = searchState,
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LazyType.sm(colors.text),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            cursorBrush = SolidColor(colors.accent),
                            decorator = TextFieldDecorator { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                                    if (searchState.text.isEmpty()) {
                                        LazyText(text = "搜索模型", role = LazyTextRole.SM, color = colors.textSecondary)
                                    }
                                    innerTextField()
                                }
                            },
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = LazyDim.modelListMaxHeight),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.s1),
                ) {
                    items(items = state.visibleModels, key = { it.id }) { model ->
                        val selected = model.id == state.selectedModelId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(LazyDim.h10)
                                .clip(shapes.md)
                                .background(if (selected) colors.accentSoft else colors.surface)
                                .clickable { onEvent(ShellEvent.SelectModel(model.id)) }
                                .padding(horizontal = LazyDim.s3),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LazyText(
                                text = model.displayName,
                                role = LazyTextRole.SM,
                                mono = appearance.monoCommands,
                                medium = selected,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                LazyIcon(R.drawable.ic_lz_check, contentDescription = null, size = LazyDim.iconSm)
                            }
                        }
                    }
                }
            }
        }

        // 行 2：思考强度（英文 wire 全档位滑块）
        LazyDisclosure(
            expanded = state.openSection == SECTION_EFFORT,
            onExpandedChange = { target -> onEvent(ShellEvent.SetSectionExpanded(SECTION_EFFORT, target)) },
            header = { expanded ->
                PanelHeader(
                    iconRes = R.drawable.ic_lz_zap,
                    label = "思考强度",
                    value = state.selectedEffort,
                    expanded = expanded,
                    monoValue = true,
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = LazyDim.s1, bottom = LazyDim.s3),
                verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
            ) {
                val count = state.effortLevels.size
                val selectedIdx = state.effortLevels.indexOf(state.selectedEffort).coerceAtLeast(0)
                LazyText(
                    text = state.selectedEffort,
                    role = LazyTextRole.SM,
                    mono = true,
                    medium = true,
                    color = colors.accent,
                )
                io.github.landrindkjuice.lazy.ui.components.LazySlider(
                    value = selectedIdx.toFloat(),
                    onValueChange = { v -> onEvent(ShellEvent.SelectEffortIndex(v.roundToInt())) },
                    valueRange = 0f..(count - 1).coerceAtLeast(1).toFloat(),
                    steps = (count - 2).coerceAtLeast(0),
                )
                // 下方等分刻度圆点（不摆长英文避免溢出重叠，点选直达档位）
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LazyDim.s1)) {
                    state.effortLevels.forEachIndexed { index, _ ->
                        val active = index == selectedIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(LazyDim.h7)
                                .clickable { onEvent(ShellEvent.SelectEffortIndex(index)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (active) LazyDim.s2 else LazyDim.s1_5)
                                    .clip(shapes.pill)
                                    .background(if (active) colors.accent else colors.border),
                            )
                        }
                    }
                }
            }
        }

        // 行 3：子代理协作
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.rowH),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyIcon(R.drawable.ic_lz_git_branch, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary)
            LazyText(
                text = "子代理协作",
                role = LazyTextRole.SM,
                medium = true,
                modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
            )
            LazySwitch(
                checked = state.subAgentEnabled,
                onCheckedChange = { onEvent(ShellEvent.ToggleSubAgent) },
                label = "子代理协作",
            )
        }
    }
}

@Composable
private fun PanelHeader(
    iconRes: Int,
    label: String,
    value: String,
    expanded: Boolean,
    monoValue: Boolean,
) {
    val colors = LocalLazyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LazyDim.rowH),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LazyIcon(iconRes, contentDescription = null, size = LazyDim.iconSm, tint = colors.textSecondary)
        LazyText(
            text = label,
            role = LazyTextRole.SM,
            medium = true,
            modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
        )
        LazyText(
            text = value,
            role = LazyTextRole.XS,
            mono = monoValue,
            color = colors.textSecondary,
            modifier = Modifier.widthIn(max = LazyDim.pageMaxWidth * 0.38f),
        )
        LazyIcon(
            resId = if (expanded) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right,
            contentDescription = null,
            size = LazyDim.iconSm,
            tint = colors.textSecondary,
            modifier = Modifier.padding(start = LazyDim.s1),
        )
    }
}

@Preview(widthDp = 375, heightDp = 560, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ModelPanelPreview() {
    ModelPanel(
        state = ShellReducer.initialState().copy(openSection = SECTION_MODEL, modelPanelOpen = true),
        appearance = AppearanceSpec(),
        onEvent = {},
    )
}
