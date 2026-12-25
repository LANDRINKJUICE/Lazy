package io.github.landrindkjuice.lazy.ui.pixel

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import io.github.landrindkjuice.lazy.ui.design.LazyColors

/**
 * 像素硬描边 + 零模糊硬阴影绘制原语。
 * 参考: neobrutalism-components `src/styling/globals.css` (--shadow) 与 `button.tsx` 按压位移规则。
 */
fun Modifier.pixelBox(
    background: Color,
    borderColor: Color = LazyColors.Ink,
    borderWidth: Dp,
    shadowOffset: Dp? = null,
): Modifier = this
    .drawBehind {
        val shadowPx = shadowOffset?.toPx() ?: 0f
        if (shadowPx > 0f) {
            drawRect(
                color = borderColor,
                topLeft = Offset(shadowPx, shadowPx),
                size = Size(size.width, size.height),
            )
        }
        drawRect(color = background)
    }
    .border(width = borderWidth, color = borderColor)

/**
 * 按压位移与阴影偏移取同一变量，保证按下落进影子原位。
 */
fun Modifier.pixelPressOffset(pressed: Boolean, distance: Dp): Modifier =
    if (pressed) this.offset(x = distance, y = distance) else this
