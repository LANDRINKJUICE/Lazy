package io.github.landrindkjuice.lazy.core.model

/**
 * Lazy 自建的干净外观设置模型（纯 Kotlin 数据与纯函数，不依赖任何 Eta 壳、不依赖 Android 类，便于 JVM 单测）。
 * 所有字段只在此定义，Reducer 为唯一状态迁移入口。
 */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AccentPreset(
    val id: String,
    val label: String,
    val argb: Long,
)

data class AppearanceSpec(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentArgb: Long = NEUTRAL_ACCENT,
    val monetEnabled: Boolean = false,
    val uiScale: Float = 1.0f,
    val cornerRadius: Float = 12f,
    val swipeBackEnabled: Boolean = true,
    val predictiveBackEnabled: Boolean = false,
    val progressiveBlurEnabled: Boolean = true,
    val blurStrength: Float = 0.6f,
    val monoCommands: Boolean = true,
    val monoBody: Boolean = false,
    val reducedMotion: Boolean = false,
    val pureBlack: Boolean = false,
) {
    val isPredictiveBackEffective: Boolean
        get() = swipeBackEnabled && predictiveBackEnabled
}

sealed interface AppearanceEvent {
    data class SetThemeMode(val mode: ThemeMode) : AppearanceEvent
    data class SetAccent(val argb: Long) : AppearanceEvent
    data class SetMonetEnabled(val enabled: Boolean) : AppearanceEvent
    data class MonetColorResolved(val argb: Long) : AppearanceEvent
    data class SetUiScale(val scale: Float) : AppearanceEvent
    data class SetCornerRadius(val radiusDp: Float) : AppearanceEvent
    data class SetSwipeBackEnabled(val enabled: Boolean) : AppearanceEvent
    data class SetPredictiveBackEnabled(val enabled: Boolean) : AppearanceEvent
    data class SetProgressiveBlurEnabled(val enabled: Boolean) : AppearanceEvent
    data class SetBlurStrength(val strength: Float) : AppearanceEvent
    data class SetMonoCommands(val enabled: Boolean) : AppearanceEvent
    data class SetMonoBody(val enabled: Boolean) : AppearanceEvent
    data class SetReducedMotion(val enabled: Boolean) : AppearanceEvent
    data class SetPureBlack(val enabled: Boolean) : AppearanceEvent
    data object Reset : AppearanceEvent
}

object AppearanceReducer {
    const val MIN_SCALE = 0.85f
    const val MAX_SCALE = 1.20f
    const val MAX_RADIUS = 24f

    fun snapUiScale(scale: Float): Float {
        if (scale.isNaN() || scale.isInfinite()) return 1.0f
        return (kotlin.math.round(scale * 20f) / 20f).coerceIn(MIN_SCALE, MAX_SCALE)
    }

    fun snapRadius(radius: Float): Float {
        if (radius.isNaN() || radius.isInfinite()) return 12f
        return kotlin.math.round(radius).coerceIn(0f, MAX_RADIUS)
    }

    fun clampBlurStrength(strength: Float): Float {
        if (strength.isNaN() || strength.isInfinite()) return 0.6f
        return strength.coerceIn(0f, 1f)
    }

    fun reduce(spec: AppearanceSpec, event: AppearanceEvent): AppearanceSpec = when (event) {
        is AppearanceEvent.SetThemeMode -> spec.copy(themeMode = event.mode)
        is AppearanceEvent.SetAccent -> spec.copy(accentArgb = event.argb, monetEnabled = false)
        is AppearanceEvent.SetMonetEnabled -> spec.copy(monetEnabled = event.enabled)
        is AppearanceEvent.MonetColorResolved ->
            if (spec.monetEnabled) spec.copy(accentArgb = event.argb) else spec
        is AppearanceEvent.SetUiScale -> spec.copy(uiScale = snapUiScale(event.scale))
        is AppearanceEvent.SetCornerRadius -> spec.copy(cornerRadius = snapRadius(event.radiusDp))
        is AppearanceEvent.SetSwipeBackEnabled -> spec.copy(swipeBackEnabled = event.enabled)
        is AppearanceEvent.SetPredictiveBackEnabled -> spec.copy(predictiveBackEnabled = event.enabled)
        is AppearanceEvent.SetProgressiveBlurEnabled -> spec.copy(progressiveBlurEnabled = event.enabled)
        is AppearanceEvent.SetBlurStrength -> spec.copy(blurStrength = clampBlurStrength(event.strength))
        is AppearanceEvent.SetMonoCommands -> spec.copy(monoCommands = event.enabled)
        is AppearanceEvent.SetMonoBody -> spec.copy(monoBody = event.enabled)
        is AppearanceEvent.SetReducedMotion -> spec.copy(reducedMotion = event.enabled)
        is AppearanceEvent.SetPureBlack -> spec.copy(pureBlack = event.enabled)
        AppearanceEvent.Reset -> AppearanceSpec()
    }
}

const val NEUTRAL_ACCENT = 0L

/** 解析强调色：NEUTRAL_ACCENT 时浅色用墨黑、深色用银白（纯黑白灰中性主色，不带任何偏色）。 */
fun resolveAccentArgb(spec: AppearanceSpec, dark: Boolean): Long =
    if (spec.accentArgb == NEUTRAL_ACCENT) {
        if (dark) 0xFFF5F5F5L else 0xFF171717L
    } else {
        spec.accentArgb
    }

/** 彩色主题色卡（不含中性黑白卡，中性卡由 NEUTRAL_ACCENT 单独表示）：白字对比度全部 >= 4.5:1。 */
val ACCENT_PRESETS: List<AccentPreset> = listOf(
    AccentPreset("blue", "冰蓝", 0xFF2563EBL),
    AccentPreset("cyan", "深青", 0xFF0E7490L),
    AccentPreset("green", "翠绿", 0xFF047857L),
    AccentPreset("amber", "琥珀", 0xFFB45309L),
    AccentPreset("red", "朱红", 0xFFDC2626L),
    AccentPreset("violet", "紫罗兰", 0xFF6D28D9L),
    AccentPreset("pink", "品红", 0xFFBE185DL),
    AccentPreset("slate", "钛灰", 0xFF334155L),
)

/** HSV -> ARGB（h: 0..360, s/v: 0..1），纯数学不依赖 Android 类。 */
fun hsvToArgb(h: Float, s: Float, v: Float): Long {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val value = v.coerceIn(0f, 1f)
    val c = value * sat
    val hp = hue / 60f
    val x = c * (1f - kotlin.math.abs(hp % 2f - 1f))
    val m = value - c
    val (r1, g1, b1) = when {
        hp < 1f -> Triple(c, x, 0f)
        hp < 2f -> Triple(x, c, 0f)
        hp < 3f -> Triple(0f, c, x)
        hp < 4f -> Triple(0f, x, c)
        hp < 5f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val r = kotlin.math.round((r1 + m) * 255f).toInt().coerceIn(0, 255)
    val g = kotlin.math.round((g1 + m) * 255f).toInt().coerceIn(0, 255)
    val b = kotlin.math.round((b1 + m) * 255f).toInt().coerceIn(0, 255)
    return (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
}

/** ARGB -> Triple(hue 0..360, saturation 0..1, value 0..1)。 */
fun argbToHsv(argb: Long): Triple<Float, Float, Float> {
    val r = ((argb shr 16) and 0xFFL).toInt() / 255f
    val g = ((argb shr 8) and 0xFFL).toInt() / 255f
    val b = (argb and 0xFFL).toInt() / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val h = when {
        delta == 0f -> 0f
        max == r -> (60f * ((g - b) / delta)) % 360f
        max == g -> 60f * ((b - r) / delta) + 120f
        else -> 60f * ((r - g) / delta) + 240f
    }.let { ((it % 360f) + 360f) % 360f }
    val s = if (max == 0f) 0f else delta / max
    return Triple(h, s, max)
}

fun formatHexColor(argb: Long): String {
    val rgb = (argb and 0xFFFFFFL).toInt()
    val hex = rgb.toString(16).uppercase()
    return "#" + "0".repeat(6 - hex.length) + hex
}

private fun relativeLuminance(channel255: Int): Double {
    val c = channel255 / 255.0
    return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
}

fun contrastRatio(argb1: Long, argb2: Long): Double {
    fun lum(c: Long): Double {
        val r = relativeLuminance(((c shr 16) and 0xFFL).toInt())
        val g = relativeLuminance(((c shr 8) and 0xFFL).toInt())
        val b = relativeLuminance((c and 0xFFL).toInt())
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
    val l1 = lum(argb1)
    val l2 = lum(argb2)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

/** 在给定背景色上选择对比度更高的前景文字色（白 或 深墨）。 */
fun contrastForegroundArgb(bgArgb: Long): Long {
    val white = 0xFFFFFFFFL
    val dark = 0xFF171717L
    return if (contrastRatio(white, bgArgb) >= contrastRatio(dark, bgArgb)) white else dark
}
