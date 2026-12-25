@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.landrindkjuice.lazy.feature.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.ACCENT_PRESETS
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.NEUTRAL_ACCENT
import io.github.landrindkjuice.lazy.core.model.ThemeMode
import io.github.landrindkjuice.lazy.core.model.argbToHsv
import io.github.landrindkjuice.lazy.core.model.formatHexColor
import io.github.landrindkjuice.lazy.core.model.hsvToArgb
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMonoFontFamily
import io.github.landrindkjuice.lazy.ui.design.LazyTheme
import kotlin.math.roundToInt

/**
 * 外观主题页：宏观布局由 M3 Scaffold / TopAppBar / Card / ListItem / SingleChoiceSegmentedButtonRow /
 * FilterChip / Slider / Switch / AlertDialog / Button / HorizontalDivider / Text 组成。
 * 所有组件内部文字间距、图标间距、行高与字阶完全遵循 Material 3 官方规范，本页只做组件块搭配。
 */
@Composable
fun AppearanceScreen(
    spec: AppearanceSpec,
    onAppearanceEvent: (AppearanceEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    var pickerOpen by remember { mutableStateOf(false) }
    var previewSwitch by remember { mutableStateOf(true) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("外观主题") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painter = painterResource(R.drawable.ic_lz_arrow_left), contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { onAppearanceEvent(AppearanceEvent.Reset) }) {
                        Icon(painter = painterResource(R.drawable.ic_lz_rotate_ccw), contentDescription = "重置")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LazyDim.screenPadding),
            verticalArrangement = Arrangement.spacedBy(LazyDim.blockSpacing),
        ) {
            // 顶部实时预览卡（M3 Card 官方容器）
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(LazyDim.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Surface(shape = MaterialTheme.shapes.large, color = scheme.primary, contentColor = scheme.onPrimary) {
                            Text("Lazy", modifier = Modifier.padding(horizontal = LazyDim.screenPadding, vertical = LazyDim.tightSpacing))
                        }
                    }
                    Text(
                        text = "ls /workspace   0.2s",
                        fontFamily = LazyMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    ListItem(
                        headlineContent = { Text("Aa") },
                        trailingContent = { Switch(checked = previewSwitch, onCheckedChange = { previewSwitch = it }) },
                        colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                    )
                }
            }

            // 模式
            SettingGroup("模式") {
                val modes = listOf(
                    ThemeMode.LIGHT to "浅色",
                    ThemeMode.DARK to "深色",
                    ThemeMode.SYSTEM to "跟随系统",
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = spec.themeMode == mode,
                            onClick = { onAppearanceEvent(AppearanceEvent.SetThemeMode(mode)) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            label = { Text(label) },
                        )
                    }
                }
                ListItem(
                    headlineContent = { Text("Monet 壁纸取色") },
                    trailingContent = {
                        Switch(checked = spec.monetEnabled, onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetMonetEnabled(it)) })
                    },
                )
                ListItem(
                    headlineContent = { Text("纯黑背景") },
                    trailingContent = {
                        Switch(checked = spec.pureBlack, onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetPureBlack(it)) })
                    },
                )
            }

            // 调色卡
            SettingGroup("调色卡") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    item {
                        FilterChip(
                            selected = spec.accentArgb == NEUTRAL_ACCENT && !spec.monetEnabled,
                            onClick = { onAppearanceEvent(AppearanceEvent.SetAccent(NEUTRAL_ACCENT)) },
                            label = { Text("黑白") },
                        )
                    }
                    items(items = ACCENT_PRESETS, key = { it.id }) { preset ->
                        FilterChip(
                            selected = !spec.monetEnabled && preset.argb == spec.accentArgb,
                            onClick = { onAppearanceEvent(AppearanceEvent.SetAccent(preset.argb)) },
                            label = { Text(preset.label) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { pickerOpen = true },
                            label = { Text("自定义") },
                            leadingIcon = {
                                Icon(painterResource(R.drawable.ic_lz_palette), contentDescription = null)
                            },
                        )
                    }
                }
            }

            // 缩放与圆角
            SettingGroup("缩放与圆角") {
                ListItem(
                    headlineContent = { Text("界面缩放") },
                    trailingContent = {
                        Text("${(spec.uiScale * 100f).roundToInt()}%", fontFamily = LazyMonoFontFamily)
                    },
                )
                Slider(
                    value = spec.uiScale,
                    onValueChange = { onAppearanceEvent(AppearanceEvent.SetUiScale(it)) },
                    valueRange = 0.85f..1.20f,
                    steps = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
                ListItem(
                    headlineContent = { Text("圆角") },
                    trailingContent = {
                        Text("${spec.cornerRadius.roundToInt()}", fontFamily = LazyMonoFontFamily)
                    },
                )
                Slider(
                    value = spec.cornerRadius,
                    onValueChange = { onAppearanceEvent(AppearanceEvent.SetCornerRadius(it)) },
                    valueRange = 0f..24f,
                    steps = 0,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // 字体
            SettingGroup("字体") {
                val fonts = listOf(false to "现代黑体", true to "等宽字体")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    fonts.forEachIndexed { index, (isMono, label) ->
                        SegmentedButton(
                            selected = spec.monoBody == isMono,
                            onClick = { onAppearanceEvent(AppearanceEvent.SetMonoBody(isMono)) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = fonts.size),
                            label = { Text(label) },
                        )
                    }
                }
                ListItem(
                    headlineContent = { Text("命令等宽字体") },
                    trailingContent = {
                        Switch(checked = spec.monoCommands, onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetMonoCommands(it)) })
                    },
                )
            }

            // 材质
            SettingGroup("材质") {
                ListItem(
                    headlineContent = { Text("渐进模糊") },
                    trailingContent = {
                        Switch(
                            checked = spec.progressiveBlurEnabled,
                            onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetProgressiveBlurEnabled(it)) },
                        )
                    },
                )
                if (spec.progressiveBlurEnabled) {
                    ListItem(
                        headlineContent = { Text("模糊强度") },
                        trailingContent = {
                            Text("${(spec.blurStrength * 100f).roundToInt()}%", fontFamily = LazyMonoFontFamily)
                        },
                    )
                    Slider(
                        value = spec.blurStrength,
                        onValueChange = { onAppearanceEvent(AppearanceEvent.SetBlurStrength(it)) },
                        valueRange = 0f..1f,
                        steps = 0,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // 手势与动效
            SettingGroup("手势") {
                ListItem(
                    headlineContent = { Text("全局侧滑返回") },
                    trailingContent = {
                        Switch(checked = spec.swipeBackEnabled, onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetSwipeBackEnabled(it)) })
                    },
                )
                ListItem(
                    headlineContent = { Text("预测性返回手势") },
                    trailingContent = {
                        Switch(
                            checked = spec.predictiveBackEnabled,
                            onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetPredictiveBackEnabled(it)) },
                            enabled = spec.swipeBackEnabled,
                        )
                    },
                )
                ListItem(
                    headlineContent = { Text("减少动态效果") },
                    trailingContent = {
                        Switch(checked = spec.reducedMotion, onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetReducedMotion(it)) })
                    },
                )
            }

            Spacer(modifier = Modifier.height(LazyDim.blockSpacing))
        }
    }

    if (pickerOpen) {
        CustomColorDialog(
            initialArgb = if (spec.accentArgb == NEUTRAL_ACCENT) resolveNeutralPreviewArgb() else spec.accentArgb,
            onSelect = { onAppearanceEvent(AppearanceEvent.SetAccent(it)) },
            onDismiss = { pickerOpen = false },
        )
    }
}

private fun resolveNeutralPreviewArgb(): Long = 0xFF2563EBL

@Composable
private fun CustomColorDialog(
    initialArgb: Long,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val hsv = remember(initialArgb) { argbToHsv(initialArgb) }
    var h by remember(initialArgb) { mutableStateOf(hsv.first) }
    var s by remember(initialArgb) { mutableStateOf(hsv.second) }
    var v by remember(initialArgb) { mutableStateOf(hsv.third) }
    val currentArgb = hsvToArgb(h, s, v)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(formatHexColor(currentArgb), fontFamily = LazyMonoFontFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(LazyDim.colorPreviewHeight),
                    shape = MaterialTheme.shapes.medium,
                    color = Color(currentArgb),
                ) {}
                Text("H", style = MaterialTheme.typography.labelMedium)
                Slider(value = h, onValueChange = { h = it; onSelect(hsvToArgb(h, s, v)) }, valueRange = 0f..360f)
                Text("S", style = MaterialTheme.typography.labelMedium)
                Slider(value = s, onValueChange = { s = it; onSelect(hsvToArgb(h, s, v)) }, valueRange = 0f..1f)
                Text("V", style = MaterialTheme.typography.labelMedium)
                Slider(value = v, onValueChange = { v = it; onSelect(hsvToArgb(h, s, v)) }, valueRange = 0f..1f)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("完成") }
        },
    )
}

@Composable
private fun SettingGroup(title: String, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = scheme.onSurfaceVariant)
        content()
        HorizontalDivider()
    }
}

@Preview(widthDp = 375, heightDp = 812)
@Composable
private fun AppearanceScreenPreview() {
    LazyTheme(spec = AppearanceSpec()) {
        AppearanceScreen(spec = AppearanceSpec(), onAppearanceEvent = {}, onBack = {})
    }
}
