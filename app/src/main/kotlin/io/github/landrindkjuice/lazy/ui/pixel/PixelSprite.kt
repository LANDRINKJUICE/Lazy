package io.github.landrindkjuice.lazy.ui.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

/**
 * 点阵精灵 Canvas 绘制原语：逐行合并连续同色像素段画矩形，边缘无抗锯齿。
 */
@Composable
fun PixelSprite(
    rows: List<String>,
    palette: Map<Char, Color>,
    modifier: Modifier = Modifier,
) {
    if (rows.isEmpty()) return
    val cols = rows.first().length
    if (cols == 0) return
    Canvas(modifier = modifier) {
        val cellW = size.width / cols
        val cellH = size.height / rows.size
        rows.forEachIndexed { y, row ->
            var x = 0
            while (x < row.length && x < cols) {
                val ch = row[x]
                var end = x + 1
                while (end < row.length && row[end] == ch) end++
                val color = palette[ch]
                if (color != null && color != Color.Transparent) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x * cellW, y * cellH),
                        size = Size((end - x) * cellW, cellH),
                    )
                }
                x = end
            }
        }
    }
}
