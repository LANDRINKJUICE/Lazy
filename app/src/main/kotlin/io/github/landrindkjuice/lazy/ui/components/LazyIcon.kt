package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors

/**
 * Lazy 细线图标渲染（Lucide 官方 SVG 转 stroke VectorDrawable，统一 tint）。
 * 图标来源: lucide-icons/lucide (ISC)。
 */
@Composable
fun LazyIcon(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = LazyDim.iconSm,
    tint: Color = LocalLazyColors.current.text,
) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}

@Preview(widthDp = 48, heightDp = 48, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazyIconPreview() {
    LazyIcon(
        resId = R.drawable.ic_lz_folder,
        contentDescription = null,
        size = LazyDim.iconMd,
    )
}
