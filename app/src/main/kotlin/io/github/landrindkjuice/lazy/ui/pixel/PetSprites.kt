package io.github.landrindkjuice.lazy.ui.pixel

import androidx.compose.ui.graphics.Color
import io.github.landrindkjuice.lazy.ui.design.LazyPalette

/**
 * 红围巾像素小企鹅点阵数据（22×22 网格，按比例矩阵绘制）。
 * 来源：Lazy 画布宠物稿经视觉核对的矩阵数据。
 */
object PetSprites {
    fun petPalette(p: LazyPalette): Map<Char, Color> = mapOf(
        'k' to p.text,
        'w' to p.surface,
        'y' to p.accent,
        'r' to p.danger,
    )

    val Idle: List<String> = listOf(
        "......................",
        "......................",
        ".......kkkkkkkk.......",
        ".....kkkkkkkkkkkk.....",
        "....kkkkkkkkkkkkkk....",
        "....kkkkkwwwwkkkkk....",
        "...kkkwwwwwwwwwwkkk...",
        "...kkwwkkwwwwkkwwkk...",
        "...kkwwkkwwwwkkwwkk...",
        "..kkwwwwwwyywwwwwwkk..",
        "..kkwwwwwwwwwwwwwwkk..",
        "..krrrrrrrrrrrrrrrrk..",
        ".kkrrrrrrrrrrrrrrrrkk.",
        ".kkkwwwwwwwwwwwwwwkkk.",
        "..kkwwwwwwwwwwwwwwkk..",
        "...kwwwwwwwwwwwwwwk...",
        "....kwwwwwwwwwwwwk....",
        ".....wwwwwwwwwwww.....",
        "......wwwwwwwwww......",
        ".....yyyywwwwyyyy.....",
        ".....yyyy....yyyy.....",
        "......................",
    )

    val Blink: List<String> = listOf(
        "......................",
        "......................",
        ".......kkkkkkkk.......",
        ".....kkkkkkkkkkkk.....",
        "....kkkkkkkkkkkkkk....",
        "....kkkkkwwwwkkkkk....",
        "...kkkwwwwwwwwwwkkk...",
        "...kkwwwwwwwwwwwwkk...",
        "...kkwwkkwwwwkkwwkk...",
        "..kkwwwwwwyywwwwwwkk..",
        "..kkwwwwwwwwwwwwwwkk..",
        "..krrrrrrrrrrrrrrrrk..",
        ".kkrrrrrrrrrrrrrrrrkk.",
        ".kkkwwwwwwwwwwwwwwkkk.",
        "..kkwwwwwwwwwwwwwwkk..",
        "...kwwwwwwwwwwwwwwk...",
        "....kwwwwwwwwwwwwk....",
        ".....wwwwwwwwwwww.....",
        "......wwwwwwwwww......",
        ".....yyyywwwwyyyy.....",
        ".....yyyy....yyyy.....",
        "......................",
    )

    val Happy: List<String> = listOf(
        "......................",
        "......................",
        ".......kkkkkkkk.......",
        ".....kkkkkkkkkkkk.....",
        "....kkkkkkkkkkkkkk....",
        "....kkkkkwwwwkkkkk....",
        "...kkkwwwwwwwwwwkkk...",
        "...kkwwwkwwwwkwwwkk...",
        "...kkwwkwkwwkwkwwkk...",
        "..kkwwwwwwyywwwwwwkk..",
        "..kkwwwwwwwwwwwwwwkk..",
        "..krrrrrrrrrrrrrrrrk..",
        ".kkrrrrrrrrrrrrrrrrkk.",
        ".kkkwwwwwwwwwwwwwwkkk.",
        "..kkwwwwwwwwwwwwwwkk..",
        "...kwwwwwwwwwwwwwwk...",
        "....kwwwwwwwwwwwwk....",
        ".....wwwwwwwwwwww.....",
        "......wwwwwwwwww......",
        ".....yyyywwwwyyyy.....",
        ".....yyyy....yyyy.....",
        "......................",
    )
}
