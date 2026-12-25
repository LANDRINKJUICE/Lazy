package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim

/**
 * 像素图标通用渲染（Foundation Image + tint，不引 Material Icon）。
 * 图标来源: pixelarticons (MIT)，由本地 SVG 1:1 转为 VectorDrawable。
 */
@Composable
fun PixelIcon(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LazyColors.Ink,
) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}

@Preview(widthDp = 48, heightDp = 48, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun PixelIconPreview() {
    PixelIcon(
        resId = R.drawable.ic_px_folder,
        contentDescription = null,
        modifier = Modifier.size(LazyDim.iconLg),
    )
}
