package io.github.landrindkjuice.lazy.feature.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.core.model.ACCENT_PRESETS
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ThemeMode
import io.github.landrindkjuice.lazy.core.model.argbToHsv
import io.github.landrindkjuice.lazy.core.model.formatHexColor
import io.github.landrindkjuice.lazy.core.model.hsvToArgb
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.ui.components.LazyButton
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.components.LazySegmented
import io.github.landrindkjuice.lazy.ui.components.LazySlider
import io.github.landrindkjuice.lazy.ui.components.LazySwitch
import io.github.landrindkjuice.lazy.ui.components.LazyText
import io.github.landrindkjuice.lazy.ui.components.LazyTextRole
import io.github.landrindkjuice.lazy.ui.components.lazyBarBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes
import kotlin.math.roundToInt

/**
 * Lazy 独立设计的「外观主题」页（全新信息架构：细线分区 + 顶部玻璃预览舱，不套用任何 Eta 卡片骨架）。
 * 组件全部走上游骨架封装：LazySegmented(UnstyledTabGroup) / LazySwitch(UnstyledSwitch) /
 * LazySlider(UnstyledSlider) / LazyButton / Haze 渐进模糊。
 * 每行仅「标签 + 控件」，零解释小字。
 */
@Composable
fun AppearanceScreen(
    spec: AppearanceSpec,
    colorPickerOpen: Boolean,
    onColorPickerOpenChange: (Boolean) -> Unit,
    onAppearanceEvent: (AppearanceEvent) -> Unit,
    onShellEvent: (ShellEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val hazeState = rememberHazeState()

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(colors.bg)) {
        val pageWidth = minOf(maxWidth, LazyDim.pageMaxWidth)
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            // 顶栏：返回图标 + 标题 + 重置图标
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LazyDim.topBarHeight)
                    .padding(horizontal = LazyDim.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(iconRes = R.drawable.ic_lz_arrow_left, desc = "返回") {
                    onShellEvent(ShellEvent.Back)
                }
                LazyText(
                    text = "外观主题",
                    role = LazyTextRole.LG,
                    medium = true,
                    modifier = Modifier.weight(1f).padding(start = LazyDim.s2),
                )
                IconAction(iconRes = R.drawable.ic_lz_rotate_ccw, desc = "重置") {
                    onAppearanceEvent(AppearanceEvent.Reset)
                }
            }
            HairLine()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .width(pageWidth)
                        .padding(horizontal = LazyDim.s4)
                        .padding(top = LazyDim.s4, bottom = LazyDim.s8),
                ) {
                    // 0. 顶部玻璃实时预览舱（零文字标签，自身即预览）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LazyDim.previewHeight)
                            .clip(shapes.xl)
                            .border(LazyDim.hairline, colors.border, shapes.xl),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.muted)
                                .hazeSource(hazeState)
                                .padding(LazyDim.s4),
                            verticalArrangement = Arrangement.spacedBy(LazyDim.s2),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.46f)
                                        .clip(shapes.md)
                                        .background(colors.accent)
                                        .height(LazyDim.h8),
                                )
                            }
                            LazyText(
                                text = "ls /workspace  0.2s",
                                role = LazyTextRole.XS,
                                mono = spec.monoCommands,
                                color = colors.textSecondary,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.78f)
                                    .height(LazyDim.h9)
                                    .clip(shapes.md)
                                    .background(colors.surface),
                            )
                        }

                        // 舱底玻璃模糊条：直接演示当前渐进模糊强度
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(LazyDim.h10)
                                .then(
                                    if (spec.progressiveBlurEnabled) {
                                        Modifier.lazyBarBlur(
                                            hazeState = hazeState,
                                            enabled = true,
                                            strength = spec.blurStrength,
                                            tintColor = colors.bg,
                                            isTopBar = false,
                                        )
                                    } else {
                                        Modifier.background(colors.bg.copy(alpha = 0.92f))
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(LazyDim.s2), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(LazyDim.s2).clip(CircleShape).background(colors.accent))
                                LazyText(text = "Aa  16", mono = true, role = LazyTextRole.SM, color = colors.textSecondary, center = true)
                            }
                        }
                    }


                    // 1. 模式
                    SectionBlock(title = "模式") {
                        LazySegmented(
                            options = listOf(
                                ThemeMode.LIGHT to "浅色",
                                ThemeMode.DARK to "深色",
                                ThemeMode.SYSTEM to "跟随系统",
                            ),
                            selected = spec.themeMode,
                            onSelect = { onAppearanceEvent(AppearanceEvent.SetThemeMode(it)) },
                        )
                        SpacerV(LazyDim.s2)
                        SettingRow(label = "Monet 壁纸取色") {
                            LazySwitch(
                                checked = spec.monetEnabled,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetMonetEnabled(it)) },
                                label = "Monet 壁纸取色",
                            )
                        }
                        SettingRow(label = "纯黑背景") {
                            LazySwitch(
                                checked = spec.pureBlack,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetPureBlack(it)) },
                                label = "纯黑背景",
                            )
                        }
                    }

                    // 2. 调色卡
                    SectionBlock(title = "调色卡") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ACCENT_PRESETS.forEach { preset ->
                                val selected = !spec.monetEnabled && preset.argb == spec.accentArgb
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(LazyDim.rowH),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(LazyDim.h8)
                                            .clip(CircleShape)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(LazyDim.borderStrong, colors.accent, CircleShape)
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .padding(LazyDim.s1)
                                            .clip(CircleShape)
                                            .background(Color(preset.argb))
                                            .clickable { onAppearanceEvent(AppearanceEvent.SetAccent(preset.argb)) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            LazyIcon(
                                                resId = R.drawable.ic_lz_check,
                                                contentDescription = preset.label,
                                                size = LazyDim.iconSm,
                                                tint = colors.onAccent,
                                            )
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(LazyDim.h8)
                                    .height(LazyDim.h8)
                                    .clip(shapes.md)
                                    .border(LazyDim.hairline, colors.border, shapes.md)
                                    .clickable { onColorPickerOpenChange(true) },
                                contentAlignment = Alignment.Center,
                            ) {
                                LazyIcon(
                                    resId = R.drawable.ic_lz_palette,
                                    contentDescription = "自定义调色",
                                    size = LazyDim.iconMd,
                                )
                            }
                        }
                    }

                    // 3. 缩放与圆角
                    SectionBlock(title = "缩放与圆角") {
                        SliderSetting(
                            title = "界面缩放",
                            valueText = "${(spec.uiScale * 100f).roundToInt()}%",
                            value = spec.uiScale,
                            valueRange = 0.85f..1.20f,
                            steps = 6,
                            onValueChange = { onAppearanceEvent(AppearanceEvent.SetUiScale(it)) },
                        )
                        SpacerV(LazyDim.s3)
                        SliderSetting(
                            title = "圆角",
                            valueText = "${spec.cornerRadius.roundToInt()}",
                            value = spec.cornerRadius,
                            valueRange = 0f..24f,
                            steps = 0,
                            onValueChange = { onAppearanceEvent(AppearanceEvent.SetCornerRadius(it)) },
                        )
                    }

                    // 4. 字体
                    SectionBlock(title = "字体") {
                        LazyText(text = "正文字体", role = LazyTextRole.SM, modifier = Modifier.padding(vertical = LazyDim.s2))
                        LazySegmented(
                            options = listOf(false to "现代黑体", true to "等宽字体"),
                            selected = spec.monoBody,
                            onSelect = { onAppearanceEvent(AppearanceEvent.SetMonoBody(it)) },
                        )
                        SpacerV(LazyDim.s2)
                        SettingRow(label = "命令等宽字体") {
                            LazySwitch(
                                checked = spec.monoCommands,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetMonoCommands(it)) },
                                label = "命令等宽字体",
                            )
                        }
                    }

                    // 5. 材质
                    SectionBlock(title = "材质") {
                        SettingRow(label = "渐进模糊") {
                            LazySwitch(
                                checked = spec.progressiveBlurEnabled,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetProgressiveBlurEnabled(it)) },
                                label = "渐进模糊",
                            )
                        }
                        if (spec.progressiveBlurEnabled) {
                            SliderSetting(
                                title = "模糊强度",
                                valueText = "${(spec.blurStrength * 100f).roundToInt()}%",
                                value = spec.blurStrength,
                                valueRange = 0f..1f,
                                steps = 0,
                                onValueChange = { onAppearanceEvent(AppearanceEvent.SetBlurStrength(it)) },
                            )
                        }
                    }

                    // 6. 手势与动效（最后一组不画底部分隔线）
                    SectionBlock(title = "手势", last = true) {
                        SettingRow(label = "全局侧滑返回") {
                            LazySwitch(
                                checked = spec.swipeBackEnabled,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetSwipeBackEnabled(it)) },
                                label = "全局侧滑返回",
                            )
                        }
                        SettingRow(label = "预测性返回手势") {
                            LazySwitch(
                                checked = spec.predictiveBackEnabled,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetPredictiveBackEnabled(it)) },
                                enabled = spec.swipeBackEnabled,
                                label = "预测性返回手势",
                            )
                        }
                        SettingRow(label = "减少动态效果") {
                            LazySwitch(
                                checked = spec.reducedMotion,
                                onCheckedChange = { onAppearanceEvent(AppearanceEvent.SetReducedMotion(it)) },
                                label = "减少动态效果",
                            )
                        }
                    }
                }
            }
        }

        // 自定义调色盘弹层（同窗口内置，不跨窗口、不破坏预测返回）
        if (colorPickerOpen) {
            CustomColorOverlay(
                initialArgb = spec.accentArgb,
                onChange = { onAppearanceEvent(AppearanceEvent.SetAccent(it)) },
                onDismiss = { onColorPickerOpenChange(false) },
            )
        }
    }
}

@Composable
private fun CustomColorOverlay(
    initialArgb: Long,
    onChange: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val hsvInit = remember(initialArgb) { argbToHsv(initialArgb) }
    var h by remember(initialArgb) { mutableStateOf(hsvInit.first) }
    var s by remember(initialArgb) { mutableStateOf(hsvInit.second) }
    var v by remember(initialArgb) { mutableStateOf(hsvInit.third) }
    val previewArgb = hsvToArgb(h, s, v)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(shapes.xl)
                .background(colors.surface)
                .border(LazyDim.hairline, colors.border, shapes.xl)
                .clickable(enabled = true, onClick = {}) // 吞掉卡片内点击不穿透关闭
                .padding(LazyDim.s5),
            verticalArrangement = Arrangement.spacedBy(LazyDim.s3),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(LazyDim.h10)
                        .clip(shapes.md)
                        .background(Color(previewArgb))
                        .border(LazyDim.hairline, colors.border, shapes.md),
                )
                LazyText(
                    text = formatHexColor(previewArgb),
                    mono = true,
                    medium = true,
                    modifier = Modifier.padding(start = LazyDim.s3).weight(1f),
                )
            }
            HsvRow(label = "H", value = h, range = 0f..360f, onChange = { h = it; onChange(hsvToArgb(h, s, v)) })
            HsvRow(label = "S", value = s, range = 0f..1f, onChange = { s = it; onChange(hsvToArgb(h, s, v)) })
            HsvRow(label = "V", value = v, range = 0f..1f, onChange = { v = it; onChange(hsvToArgb(h, s, v)) })

            LazyButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LazyText(text = "完成", color = colors.onAccent, medium = true)
            }
        }
    }
}

@Composable
private fun HsvRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LazyText(text = label, mono = true, role = LazyTextRole.SM, modifier = Modifier.width(LazyDim.h8))
        Box(modifier = Modifier.weight(1f)) {
            LazySlider(value = value, onValueChange = onChange, valueRange = range)
        }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    last: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = LocalLazyColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        SpacerV(LazyDim.s5)
        LazyText(
            text = title,
            role = LazyTextRole.XS,
            color = colors.textSecondary,
            medium = true,
            modifier = Modifier.padding(bottom = LazyDim.s2),
        )
        content()
        SpacerV(LazyDim.s5)
        if (!last) HairLine()
    }
}

@Composable
private fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LazyDim.rowH),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LazyText(
            text = label,
            role = LazyTextRole.SM,
            modifier = Modifier.weight(1f).padding(end = LazyDim.s3),
        )
        control()
    }
}

@Composable
private fun SliderSetting(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
) {
    val colors = LocalLazyColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(LazyDim.h8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyText(text = title, role = LazyTextRole.SM, modifier = Modifier.weight(1f))
            LazyText(text = valueText, role = LazyTextRole.SM, mono = true, color = colors.textSecondary)
        }
        LazySlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
        )
    }
}

@Composable
private fun IconAction(iconRes: Int, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(LazyDim.iconSlot).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(resId = iconRes, contentDescription = desc, size = LazyDim.iconMd)
    }
}

@Composable
private fun HairLine() {
    Box(modifier = Modifier.fillMaxWidth().height(LazyDim.hairline).background(LocalLazyColors.current.border))
}

@Composable
private fun SpacerV(height: androidx.compose.ui.unit.Dp) {
    Box(modifier = Modifier.height(height))
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun AppearanceScreenPreview() {
    AppearanceScreen(spec = AppearanceSpec(), colorPickerOpen = false, onColorPickerOpenChange = {}, onAppearanceEvent = {}, onShellEvent = {})
}
