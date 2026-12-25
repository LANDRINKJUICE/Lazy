package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.landrindkjuice.lazy.R

/**
 * Lazy 字阶与字体 token（对齐 Tailwind / shadcn 原版字阶：text-xs / text-sm / text-base / text-lg）。
 * 中文正文走系统现代黑体 SansSerif；命令、路径、模型参数、数字走打包的 IBM Plex Mono 等宽字体。
 */
object LazyType {
    val MonoFamily = FontFamily(
        Font(R.font.ibm_plex_mono_regular, FontWeight.Normal, FontStyle.Normal),
        Font(R.font.ibm_plex_mono_medium, FontWeight.Medium, FontStyle.Normal),
    )
    val SansFamily = FontFamily.SansSerif

    val xsSize = 12.sp
    val xsLine = 16.sp
    val smSize = 14.sp
    val smLine = 20.sp
    val baseSize = 16.sp
    val baseLine = 24.sp
    val lgSize = 18.sp
    val lgLine = 28.sp

    fun xs(color: Color, mono: Boolean = false, medium: Boolean = false): TextStyle =
        make(xsSize, xsLine, color, mono, medium)

    fun sm(color: Color, mono: Boolean = false, medium: Boolean = false): TextStyle =
        make(smSize, smLine, color, mono, medium)

    fun base(color: Color, mono: Boolean = false, medium: Boolean = false): TextStyle =
        make(baseSize, baseLine, color, mono, medium)

    fun lg(color: Color, mono: Boolean = false, medium: Boolean = false): TextStyle =
        make(lgSize, lgLine, color, mono, medium)

    private fun make(
        size: TextUnit,
        lineHeight: TextUnit,
        color: Color,
        mono: Boolean,
        medium: Boolean,
    ): TextStyle = TextStyle(
        fontFamily = if (mono) MonoFamily else SansFamily,
        fontSize = size,
        lineHeight = lineHeight,
        fontWeight = if (medium) FontWeight.Medium else FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        color = color,
    )
}
