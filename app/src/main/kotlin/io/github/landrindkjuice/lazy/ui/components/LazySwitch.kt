package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox

/**
 * 像素方块开关（方角轨道 + 方角拨块）。
 * 参考: neobrutalism-components `src/components/ui/switch.tsx`（checked 时 bg-main、圆角 token 置 0）。
 */
@Composable
fun LazySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 外层热区高 >= 48dp，视觉轨道保持比例居中不变形
    Box(
        modifier = modifier
            .height(LazyDim.h48)
            .width(LazyDim.px(168))
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(LazyDim.px(168))
                .height(LazyDim.h24)
                .pixelBox(
                    background = if (checked) LazyColors.Main else LazyColors.Surface,
                    borderWidth = LazyDim.border,
                )
                .padding(horizontal = LazyDim.s1),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .size(width = LazyDim.px(48), height = LazyDim.px(40))
                    .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border),
            )
        }
    }
}

@Preview(widthDp = 72, heightDp = 56, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazySwitchPreview() {
    LazySwitch(checked = true, onCheckedChange = {})
}
