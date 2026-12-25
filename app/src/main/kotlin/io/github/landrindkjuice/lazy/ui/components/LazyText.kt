package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.ui.design.LazyType
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors

/**
 * Lazy 纯文本组件（Foundation BasicText，零 Material 依赖）。
 */
@Composable
fun LazyText(
    text: String,
    modifier: Modifier = Modifier,
    role: LazyTextRole = LazyTextRole.SM,
    color: Color = LocalLazyColors.current.text,
    mono: Boolean = false,
    medium: Boolean = false,
    maxLines: Int = 1,
    center: Boolean = false,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    val base = when (role) {
        LazyTextRole.XS -> LazyType.xs(color, mono, medium)
        LazyTextRole.SM -> LazyType.sm(color, mono, medium)
        LazyTextRole.BASE -> LazyType.base(color, mono, medium)
        LazyTextRole.LG -> LazyType.lg(color, mono, medium)
    }
    BasicText(
        text = text,
        modifier = modifier,
        style = base.copy(textAlign = if (center) TextAlign.Center else TextAlign.Start),
        maxLines = maxLines,
        overflow = overflow,
    )
}

enum class LazyTextRole { XS, SM, BASE, LG }

@Preview(widthDp = 200, heightDp = 48, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazyTextPreview() {
    LazyText(text = "Lazy 极简文本", role = LazyTextRole.SM)
}
