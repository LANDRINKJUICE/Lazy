package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.composeunstyled.UnstyledSlider
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

/**
 * Lazy 滑块（包 Compose Unstyled 2.11 `UnstyledSlider` 原语）。
 * 视觉结构照 shadcn `slider.tsx`：track h-1.5 rounded-full bg-muted + 填充 bg-primary，
 * thumb size-4 白底 + border-primary 描边；上游处理拖动手势、点击轨道、离散步进吸附与键盘语义。
 *
 * @param steps 上游 `UnstyledSlider` 的 `steps` 参数（中间离散步数；不指定离散步进传 0 连续滑动后由上层取整）
 */
@Composable
fun LazySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

    UnstyledSlider(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = LazyDim.h10),
        track = { state ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LazyDim.sliderTrackH)
                    .clip(shapes.pill)
                    .background(colors.muted),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.fraction)
                        .fillMaxHeight()
                        .background(colors.accent),
                )
            }
        },
        thumb = {
            Box(
                modifier = Modifier
                    .size(LazyDim.sliderThumb)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(width = LazyDim.hairline, color = colors.accent, shape = CircleShape),
            )
        },
    )
}

@Preview(widthDp = 240, heightDp = 56, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazySliderPreview() {
    LazySlider(value = 0.5f, onValueChange = {}, valueRange = 0f..1f)
}
