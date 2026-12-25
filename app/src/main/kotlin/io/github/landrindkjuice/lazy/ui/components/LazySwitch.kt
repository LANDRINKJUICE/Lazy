package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.composeunstyled.Thumb
import com.composeunstyled.Track
import com.composeunstyled.UnstyledSwitch
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

/**
 * 像素圆角开关 -> 极简胶囊开关（LazySwitch）。
 * 交互骨架: Compose Unstyled 2.11 `UnstyledSwitch` + `SwitchScope.Track` + `SwitchTrackScope.Thumb`
 * （上游负责 toggleable 手势、语义 Role.Switch 与位移动画；视觉尺寸来自 shadcn `switch.tsx`）。
 *
 * 位移精确推导（照上游 `measureSwitchTrack`: x = (trackW - thumbW) * fraction）：
 * 外层固定轨道尺寸 Box 居中承载内层 Track（宽 = switchW - 2*inset，高 = thumbD），
 * 使拨块两端内距严格等于 switchInset，且垂直方向完全居中。
 */
@Composable
fun LazySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val innerTrackWidth = LazyDim.switchW - LazyDim.switchInset * 2

    Box(
        modifier = modifier
            .height(LazyDim.rowH)
            .width(LazyDim.h10)
            .semantics { if (label != null) contentDescription = label }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // 内层 onCheckedChange = null 关闭上游内置小热区，由外层带 Role.Switch 语义的 48dp toggleable 统一接收；拨块位移用上游 SwitchThumb 动画插槽
        UnstyledSwitch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.size(width = LazyDim.switchW, height = LazyDim.switchH),
        ) {
            Box(
                modifier = Modifier
                    .size(width = LazyDim.switchW, height = LazyDim.switchH)
                    .clip(shapes.pill)
                    .background(
                        when {
                            !enabled -> colors.muted
                            checked -> colors.accent
                            else -> colors.switchTrackOff
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Track(
                    modifier = Modifier.size(width = innerTrackWidth, height = LazyDim.switchThumb),
                ) {
                    Thumb(
                        modifier = Modifier
                            .size(LazyDim.switchThumb)
                            .clip(shapes.pill)
                            .background(
                                when {
                                    !enabled -> colors.border
                                    checked -> colors.onAccent
                                    else -> colors.textSecondary
                                },
                            ),
                        animationSpec = tween(durationMillis = 150),
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 72, heightDp = 56, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazySwitchPreview() {
    LazySwitch(checked = true, onCheckedChange = {})
}
