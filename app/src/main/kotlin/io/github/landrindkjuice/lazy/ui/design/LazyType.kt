package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import io.github.landrindkjuice.lazy.R

/** 仅命令/参数/路径使用的等宽代码字体；正文与组件字阶一律用 M3 官方 Typography() 默认规范。 */
val LazyMonoFontFamily = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium, FontStyle.Normal),
)
