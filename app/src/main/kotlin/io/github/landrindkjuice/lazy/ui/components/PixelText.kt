package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyType

/**
 * 纯像素文本封装：只用 Foundation BasicText + LazyType token（不引 Material Text）。
 */
@Composable
fun PixelText(
    text: String,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    title: Boolean = false,
    center: Boolean = false,
    maxLines: Int = 1,
    fill: Boolean = true,
    color: Color? = null,
) {
    val textColor = color ?: (if (muted) LazyColors.Muted else LazyColors.Ink)
    val base = if (title) LazyType.title(textColor) else LazyType.body(textColor)
    val effectiveModifier = if (fill) modifier.fillMaxWidth() else modifier
    BasicText(
        text = text,
        modifier = effectiveModifier,
        style = base.copy(textAlign = if (center) TextAlign.Center else TextAlign.Start),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(widthDp = 200, heightDp = 48, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun PixelTextPreview() {
    PixelText(text = "Lazy 像素文本", muted = true)
}
