package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import io.github.landrindkjuice.lazy.R

/**
 * 像素字体 token：Fusion Pixel（中文正文，12px 点阵整数倍缩放）+ Press Start 2P（备用短英文）。
 */
object LazyType {
    val FusionPixel = FontFamily(
        Font(R.font.fusion_pixel_zh_hans, FontWeight.Normal, FontStyle.Normal),
    )
    val PressStart = FontFamily(
        Font(R.font.press_start_2p, FontWeight.Normal, FontStyle.Normal),
    )

    @Composable
    fun body(color: Color = LazyColors.Ink): TextStyle = TextStyle(
        fontFamily = FusionPixel,
        fontSize = LazyDim.fontBody,
        lineHeight = LazyDim.lineBody,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        color = color,
    )

    @Composable
    fun title(color: Color = LazyColors.Ink): TextStyle = TextStyle(
        fontFamily = FusionPixel,
        fontSize = LazyDim.fontTitle,
        lineHeight = LazyDim.lineTitle,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        color = color,
    )
}
