package io.github.landrindkjuice.lazy.core.model

/**
 * 滑块位置到离散档位的吸附计算（纯函数，UI 与单测共用同一份实现）。
 * 采用等分格模型：第 k 档中心位于 (k + 0.5) / steps * trackWidthPx，与下方刻度按钮中心严格同公式。
 */
fun snapSliderIndex(positionPx: Float, trackWidthPx: Float, steps: Int): Int {
    if (steps <= 1 || trackWidthPx <= 0f) return 0
    val ratio = (positionPx / trackWidthPx).coerceIn(0f, 0.999999f)
    return (ratio * steps).toInt().coerceIn(0, steps - 1)
}

/** 第 index 档的中心在轨道宽度中的比例（与下方等分刻度格中心完全一致）。 */
fun stepCenterFraction(index: Int, steps: Int): Float {
    if (steps <= 0) return 0f
    val safeIndex = index.coerceIn(0, steps - 1)
    return (safeIndex + 0.5f) / steps.toFloat()
}
