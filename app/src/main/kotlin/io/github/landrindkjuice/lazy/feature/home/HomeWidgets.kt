package io.github.landrindkjuice.lazy.feature.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composeunstyled.Thumb
import com.composeunstyled.Track
import com.composeunstyled.UnstyledSwitch
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMotion
import io.github.landrindkjuice.lazy.ui.design.LazyTokens

@Composable
fun rememberPressScale(source: MutableInteractionSource, pressedScale: Float = 0.97f): Float {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = LazyMotion.pillPressSpring,
        label = "pressScale",
    ).value
}

@Composable
fun LazyIcon(
    resId: Int,
    size: Dp,
    tint: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val resolvedTint = if (tint == Color.Unspecified) LazyTokens.colors.textPrimary else tint
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(resolvedTint),
        modifier = modifier.size(size),
    )
}

@Composable
fun SquareIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = LazyDim.topButton,
    enabled: Boolean = true,
    ghost: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = LazyTokens.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = LazyMotion.pillPressSpring,
        label = "squareBtnScale",
    )
    val shape = RoundedCornerShape(LazyDim.radiusMd)
    val bg by animateColorAsState(
        targetValue = when {
            pressed -> colors.accent
            ghost -> Color.Transparent
            else -> colors.glassFill
        },
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "squareBtnBg",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(size)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (ghost) Color.Transparent else colors.border, shape)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * 同构快捷胶囊：图标 + 固定功能名，强制单行不折行，宽度随内容自适应（可由外部指定宽度）。
 */
@Composable
fun QuickPill(
    spec: QuickActionSpec,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = LazyTokens.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = LazyMotion.pillPressSpring,
        label = "pillScale",
    )
    val shape = RoundedCornerShape(LazyDim.radiusPill)
    val bg by animateColorAsState(
        targetValue = when {
            active -> colors.primary
            pressed -> colors.dragSurface
            else -> colors.glassFill
        },
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "pillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) colors.primary else colors.border,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "pillBorder",
    )
    val contentColor = if (active) colors.onPrimary else colors.textPrimary

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = source,
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(LazyDim.pillHeight)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .then(clickModifier)
            .padding(horizontal = LazyDim.pillHPad),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LazyDim.gap6, Alignment.CenterHorizontally),
    ) {
        LazyIcon(
            resId = spec.iconRes,
            size = LazyDim.pillIcon,
            tint = if (active) colors.onPrimary else colors.textSecondary,
        )
        BasicText(
            text = spec.label,
            style = TextStyle(
                color = contentColor,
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

@Composable
fun MenuRow(
    iconRes: Int,
    label: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val colors = LazyTokens.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) colors.accent else Color.Transparent,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "menuRowBg",
    )
    Row(
        modifier = modifier
            .height(LazyDim.shadcnMenuItemHeight)
            .clip(RoundedCornerShape(LazyDim.shadcnRadiusSm))
            .background(bg)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = LazyDim.gap8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LazyDim.gap8),
    ) {
        LazyIcon(iconRes, size = 16.dp, tint = colors.textMuted)
        BasicText(
            text = label,
            style = TextStyle(
                color = colors.textPrimary,
                fontSize = LazyDim.textSection,
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            Box(modifier = Modifier.weight(1f))
            trailing()
        }
    }
}

/**
 * Fluent Acrylic 亚克力材质（在官方 FluentMaterials 层叠管线上按黑底光影原理调校）：
 * - 不透明 backgroundColor 填在模糊采样最底层作底托，模糊输出 alpha 恒为 1，锐利底图物理上透不上来；
 * - blurRadius 32.dp（光晕集中，模糊后的亮斑明暗起伏饱满，能看清朦胧光影却看不清字形；60.dp 会把亮斑摊平成薄雾）；
 * - noiseFactor 0.035 细腻磨砂颗粒（Softlight）；
 * - colorEffects：少量 Luminosity（0.20，防过曝但保留 80% 模糊光影方差）+ 顶部珠光受光渐变光膜（官方 Brush tint）；
 * - performanceMode 用 Quality（全分辨率模糊输入）。
 */
@Composable
fun rememberFluentAcrylicStyle(
    containerColor: Color,
    luminosityOpacity: Float = 0.2f,
    fallbackColor: Color = containerColor,
): HazeBlurStyle = remember(containerColor, luminosityOpacity, fallbackColor) {
    HazeBlurStyle {
        blurRadius(32.dp)
        noiseFactor(0.035f)
        backgroundColor(containerColor)
        colorEffects(
            listOf(
                HazeColorEffect.tint(
                    color = containerColor.copy(alpha = luminosityOpacity),
                    blendMode = BlendMode.Luminosity,
                ),
                HazeColorEffect.tint(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x1FFFFFFF), Color(0x00FFFFFF)),
                    ),
                    blendMode = BlendMode.SrcOver,
                ),
            ),
        )
        fallbackColorEffect(HazeColorEffect.tint(fallbackColor))
    }
}

/**
 * 顶栏悬浮玻璃：照 Google 官方 Jetchat 顶栏的渐隐模糊做法（`reference/jetchat/.../Conversation.kt` L341-347）：
 * - 顶栏容器透明（`JetchatAppBar` `containerColor = Color.Transparent`），聊天内容从下面滚过；
 * - 模糊竖向渐变：上 50% 保持满模糊，50%→100% 渐隐到 0（Jetchat `BlurStop(0.5f, 32.dp), BlurStop(1f, 0.dp)`），
 *   用 Haze 官方 `progressive`（`docs/blur/usage.md`「Progressive Blur and masks」）等价表达；
 * - 兜底照 Jetchat `fallbackColor = surface.copy(alpha = 0.5f)`（深色 surface `#171717`），Haze 会同样套用 progressive 遮罩；
 * - 不设不透明底托/顶部光膜，不画分割线：静止时与 `#0A0A0A` 页面融为一体，滚动时内容在顶栏下柔和模糊。
 * 模糊半径按六维表 §3 取 28dp（Jetchat 原值 32dp，Lazy 顶栏落值 28dp）。
 */
@Composable
fun rememberTopBarGlassStyle(): HazeBlurStyle {
    val surface = LazyTokens.colors.surface
    return remember(surface) {
        HazeBlurStyle {
            blurRadius(28.dp)
            noiseFactor(0f)
            progressive(
                HazeProgressive.Brush(
                    Brush.verticalGradient(
                        0f to Color.Black,
                        0.5f to Color.Black,
                        1f to Color.Transparent,
                    ),
                ),
            )
            fallbackColorEffect(HazeColorEffect.tint(surface.copy(alpha = 0.5f)))
        }
    }
}

@Composable
fun rememberAcrylicModifier(hazeState: HazeState, shape: Shape, style: HazeBlurStyle): Modifier {
    return remember(hazeState, shape, style) {
        Modifier
            .clip(shape)
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = style,
                performanceMode = HazePerformanceMode.Quality,
            )
    }
}

@Composable
fun glassHighlightBrush(): Brush = Brush.linearGradient(
    colors = listOf(Color(0x36FFFFFF), Color(0x16FFFFFF), Color(0x0AFFFFFF)),
    start = Offset.Zero,
    end = Offset(700f, 1100f),
)

@Composable
fun LazyToggleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = LazyTokens.colors
    val haptic = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.switchOffTrack,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "switchTrack",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.onPrimary else colors.textPrimary,
        animationSpec = tween(150, easing = LazyMotion.tailwindEase),
        label = "switchThumbColor",
    )

    // UnstyledSwitch Thumb 默认 animationSpec 是 snap()，这里显式传官方 spring 物理弹簧。
    // 外层 20x20 容器随轨道高度满高，内层 14dp 圆点居中，两端自然各留 3dp 对称内边距。
    UnstyledSwitch(
        checked = checked,
        onCheckedChange = if (onCheckedChange != null) {
            { next ->
                haptic.performHapticFeedback(
                    if (next) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                )
                onCheckedChange.invoke(next)
            }
        } else {
            null
        },
        modifier = modifier.width(LazyDim.switchTrackWidth).height(LazyDim.switchTrackHeight),
    ) {
        Track(
            modifier = Modifier
                .width(LazyDim.switchTrackWidth)
                .height(LazyDim.switchTrackHeight)
                .clip(RoundedCornerShape(LazyDim.radiusPill))
                .background(trackColor),
        ) {
            Thumb(
                modifier = Modifier.size(LazyDim.switchThumbOuter),
                animationSpec = LazyMotion.thumbSpring,
            ) {
                Box(
                    modifier = Modifier.width(LazyDim.switchThumbOuter).height(LazyDim.switchTrackHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(LazyDim.switchThumbInner)
                            .clip(CircleShape)
                            .background(thumbColor),
                    )
                }
            }
        }
    }
}
