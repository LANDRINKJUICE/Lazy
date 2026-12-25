package io.github.landrindkjuice.lazy.ui.pixel

import io.github.landrindkjuice.lazy.ui.design.LazyColors

/**
 * 红围巾像素小企鹅点阵数据（22×22 网格，8 倍整数缩放绘制）。
 * 来源：Lazy 画布宠物稿经视觉核对的矩阵数据。
 */
object PetSprites {
    val Palette = mapOf(
        'k' to LazyColors.Ink,
        'w' to LazyColors.Surface,
        'y' to LazyColors.Main,
        'r' to LazyColors.Red,
    )

    val HeartPalette = mapOf('k' to LazyColors.Ink, 'r' to LazyColors.Red)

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

    val HeartFull: List<String> = listOf(
        "kkkkkkk",
        "krrkrrk",
        "krrrrrk",
        "krrrrrk",
        "kkrrrkk",
        ".kkrkk.",
        "..kkk..",
    )

    val HeartEmpty: List<String> = listOf(
        "kkkkkkk",
        "k..k..k",
        "k.....k",
        "k.....k",
        "kk...kk",
        ".kk.kk.",
        "..kkk..",
    )
}
