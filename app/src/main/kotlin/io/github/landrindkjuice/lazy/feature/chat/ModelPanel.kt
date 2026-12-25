@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMonoFontFamily
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.roundToInt

/**
 * 模型与生成设置底部弹层内容（由 M3 `ModalBottomSheet` 承载，下拉关闭/返回手势全部官方自管）。
 * 内部全部使用 M3 官方组件（ListItem / FilterChip / OutlinedTextField / Slider / Switch / Text），
 * 排版间距与字阶由 M3 组件自身规范决定，不手写图标/文字对齐内边距。
 */
@Composable
fun ModelSheetContent(
    state: ShellUiState,
    appearance: AppearanceSpec,
    onEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val searchState = rememberTextFieldState(initialText = state.modelQuery)

    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.distinctUntilChanged().collect { text ->
            onEvent(ShellEvent.ChangeModelQuery(text))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 组 1：模型
        ListItem(
            headlineContent = { Text("模型") },
            supportingContent = { Text(state.currentModelName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingContent = {
                Icon(
                    painter = painterResource(
                        if (state.openSection == SECTION_MODEL) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right,
                    ),
                    contentDescription = null,
                )
            },
            modifier = Modifier.clickable { onEvent(ShellEvent.ToggleSection(SECTION_MODEL)) },
        )
        if (state.openSection == SECTION_MODEL) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LazyDim.screenPadding),
                verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    items(items = state.providers, key = { it.id }) { provider ->
                        FilterChip(
                            selected = provider.id == state.selectedProviderId,
                            onClick = { onEvent(ShellEvent.SelectProvider(provider.id)) },
                            label = { Text(provider.label) },
                        )
                    }
                }

                OutlinedTextField(
                    state = searchState,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索模型") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = MaterialTheme.typography.bodyLarge,
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = LazyDim.modelListMaxHeight),
                ) {
                    items(items = state.visibleModels, key = { it.id }) { model ->
                        val selected = model.id == state.selectedModelId
                        ListItem(
                            headlineContent = { Text(model.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingContent = if (selected) {
                                { Icon(painter = painterResource(R.drawable.ic_lz_check), contentDescription = null) }
                            } else {
                                null
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (selected) scheme.secondaryContainer else Color.Transparent,
                                contentColor = scheme.onSurface,
                            ),
                            modifier = Modifier.clickable { onEvent(ShellEvent.SelectModel(model.id)) },
                        )
                    }
                }
            }
            HorizontalDivider()
        }

        // 组 2：思考强度（上游 M3 Slider 多档拖动 + 英文 wire 档位）
        ListItem(
            headlineContent = { Text("思考强度") },
            supportingContent = { Text(state.selectedEffort, fontFamily = LazyMonoFontFamily) },
            trailingContent = {
                Icon(
                    painter = painterResource(
                        if (state.openSection == SECTION_EFFORT) R.drawable.ic_lz_chevron_down else R.drawable.ic_lz_chevron_right,
                    ),
                    contentDescription = null,
                )
            },
            modifier = Modifier.clickable { onEvent(ShellEvent.ToggleSection(SECTION_EFFORT)) },
        )
        if (state.openSection == SECTION_EFFORT) {
            val count = state.effortLevels.size
            val selectedIdx = state.effortLevels.indexOf(state.selectedEffort).coerceAtLeast(0)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LazyDim.screenPadding),
                verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
            ) {
                Slider(
                    value = selectedIdx.toFloat(),
                    onValueChange = { v -> onEvent(ShellEvent.SelectEffortIndex(v.roundToInt())) },
                    valueRange = 0f..(count - 1).coerceAtLeast(1).toFloat(),
                    steps = (count - 2).coerceAtLeast(0),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    items(items = state.effortLevels) { wire ->
                        FilterChip(
                            selected = wire == state.selectedEffort,
                            onClick = { onEvent(ShellEvent.SelectEffortIndex(state.effortLevels.indexOf(wire))) },
                            label = { Text(wire, fontFamily = LazyMonoFontFamily) },
                        )
                    }
                }
            }
            HorizontalDivider()
        }

        // 组 3：子代理协作（M3 官方 Switch）
        ListItem(
            headlineContent = { Text("子代理协作") },
            trailingContent = {
                Switch(
                    checked = state.subAgentEnabled,
                    onCheckedChange = { enabled -> onEvent(ShellEvent.SetSubAgent(enabled)) },
                )
            },
        )
    }
}

