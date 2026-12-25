package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.ui.unit.dp

/**
 * 仅「宏观布局块之间」的间距 token（对应 Material Design 页面边距 16dp、组件块间距 16dp、小件间距 8dp）。
 * 组件内部的文字行距、图标与文字间距、行高、按钮/输入框内边距一律由 Material 3 官方组件自身规范决定，
 * 禁止在 feature 里为这些组件内部元素手写 padding/size 去排版。
 */
object LazyDim {
    val screenPadding = 16.dp      // M3 页面标准外边距
    val blockSpacing = 16.dp       // 宏观区块间距
    val itemSpacing = 8.dp         // 宏观小件间距（如 chips 横向排列、Row 宏观小件）
    val tightSpacing = 8.dp        // 气泡内部等少量宏观内衬（对齐规范刻度）
    const val bubbleMaxFraction = 0.78f

    val modelListMaxHeight = 320.dp // 底部弹层内模型列表最大宏观高度
    val drawerMaxWidth = 320.dp
    val colorPreviewHeight = 48.dp   // 调色预览色块宏观高度
    val bottomBarHeight = 64.dp      // 底部操作栏宏观高度
    val brandIconSize = 40.dp        // 抽屉品牌图标宏观尺寸
    val drawerTintAlpha = 0.84f      // 抽屉玻璃模糊材质底色不透明度（透感与可读性平衡）
    val blurMaxRadius = 24.dp      // Haze 模糊材质最大半径（非布局间距）
}
