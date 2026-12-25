package io.github.landrindkjuice.lazy.ui.design

import androidx.compose.ui.unit.dp

/**
 * Lazy 尺寸与间距 token —— 全部取自 shadcn 原版组件类名（1 个 Tailwind 单位 = 4dp）与字阶规范：
 * - Button/Input: h-9 (36dp), px-4 (16dp), px-3 (12dp), text-sm, rounded-md
 * - Card: px-6 (24dp), py-6 (24dp), gap-6 (24dp), rounded-xl
 * - Tabs (分段器): h-9 (36dp), p-[3px] (3dp), rounded-lg, 每项 rounded-md px-2 text-sm
 * - Switch (原版 switch.tsx): track w-8 (32dp) h-[1.15rem] (18.4dp), thumb size-4 (16dp), rounded-full
 * - Slider (原版 slider.tsx): track h-1.5 (6dp) rounded-full, thumb size-4 (16dp)
 * - Separator: 1px (1dp)
 * 组件里禁止裸写数字 .dp，一律引用本文件 token。
 */
object LazyDim {
    val zero = 0.dp
    val hairline = 1.dp
    val borderStrong = 2.dp

    // 间距刻度（4dp 网格 + shadcn 3px/6px 精确值）
    val s1 = 4.dp
    val s1_5 = 6.dp
    val s2 = 8.dp
    val s2_5 = 10.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 20.dp
    val s6 = 24.dp
    val s8 = 32.dp

    // 组件高度与尺寸
    val h7 = 28.dp
    val h8 = 32.dp
    val h9 = 36.dp
    val h10 = 40.dp
    val rowH = 48.dp          // 列表行触控热区 >= 48dp
    val tabsH = 36.dp         // tabs-list h-9
    val tabsInset = 3.dp      // tabs-list p-[3px]

    // 滑块（shadcn slider.tsx）
    val sliderTrackH = 6.dp   // h-1.5
    val sliderThumb = 16.dp   // size-4

    // 开关（shadcn switch.tsx）
    val switchW = 32.dp       // w-8
    val switchH = 18.4.dp     // h-[1.15rem]
    val switchThumb = 16.dp   // size-4
    val switchInset = 2.dp

    // 图标尺寸（shadcn 组件内 svg size-4、按钮内 size-5、方钮 size-9）
    val iconSm = 16.dp
    val iconMd = 20.dp
    val iconSlot = 36.dp

    // 气泡最大宽度比例（shadcn bubble.tsx max-w-[80%]）
    const val bubbleMaxFraction = 0.8f
    val pageMaxWidth = 680.dp
    val topBarHeight = 56.dp        // h-14 顶栏高度
    val drawerMaxWidth = 320.dp     // 抽屉上限宽
    val previewHeight = 160.dp      // 预览舱高度：容纳内部 116dp 内容 + 40dp 玻璃条
    val blurMaxRadius = 24.dp       // 渐进模糊最大半径上限
    val modelListMaxHeight = 240.dp // 模型列表最大可视高（包裹更少行不留白）
    val petCardWidth = 260.dp
    val petScreenSize = 164.dp
    val petSpriteSize = 132.dp
    val fileRowH = 56.dp            // h-14 双行文件行高度
}
