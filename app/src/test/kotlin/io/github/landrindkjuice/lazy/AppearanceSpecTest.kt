package io.github.landrindkjuice.lazy

import io.github.landrindkjuice.lazy.core.model.ACCENT_PRESETS
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceReducer
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ThemeMode
import io.github.landrindkjuice.lazy.core.model.argbToHsv
import io.github.landrindkjuice.lazy.core.model.contrastForegroundArgb
import io.github.landrindkjuice.lazy.core.model.contrastRatio
import io.github.landrindkjuice.lazy.core.model.formatHexColor
import io.github.landrindkjuice.lazy.core.model.hsvToArgb
import io.github.landrindkjuice.lazy.core.model.NEUTRAL_ACCENT
import io.github.landrindkjuice.lazy.core.model.resolveAccentArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceSpecTest {

    @Test
    fun presetAccentSwatchesAllPassContrastWithComputedForeground() {
        for (preset in ACCENT_PRESETS) {
            val fg = contrastForegroundArgb(preset.argb)
            val ratio = contrastRatio(fg, preset.argb)
            assertTrue("${preset.label} 文字对比度 $ratio 必须 >= 4.5", ratio >= 4.5)
        }
    }

    @Test
    fun uiScaleSnapsToFivePercentStepsAndClampsBounds() {
        var s = AppearanceSpec()
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetUiScale(0.3f))
        assertEquals(0.85f, s.uiScale, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetUiScale(5f))
        assertEquals(1.2f, s.uiScale, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetUiScale(1.07f))
        assertEquals(1.05f, s.uiScale, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetUiScale(Float.NaN))
        assertEquals(1.0f, s.uiScale, 0.0001f)
    }

    @Test
    fun cornerRadiusAndBlurStrengthAreClamped() {
        var s = AppearanceSpec()
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetCornerRadius(-10f))
        assertEquals(0f, s.cornerRadius, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetCornerRadius(99f))
        assertEquals(24f, s.cornerRadius, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetBlurStrength(1.8f))
        assertEquals(1f, s.blurStrength, 0.0001f)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetBlurStrength(-0.5f))
        assertEquals(0f, s.blurStrength, 0.0001f)
    }

    @Test
    fun predictiveBackDependsOnBothMasterSwipeSwitchAndOwnSwitch() {
        var s = AppearanceSpec(swipeBackEnabled = true, predictiveBackEnabled = true)
        assertTrue(s.isPredictiveBackEffective)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetSwipeBackEnabled(false))
        assertFalse("关闭全局侧滑返回后预测性返回不得生效", s.isPredictiveBackEffective)
        assertTrue("只关总开关不篡改子项偏好值", s.predictiveBackEnabled)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetSwipeBackEnabled(true))
        assertTrue(s.isPredictiveBackEffective)
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetPredictiveBackEnabled(false))
        assertFalse(s.isPredictiveBackEffective)
    }

    @Test
    fun settingAccentTurnsOffMonetAndMonetColorIgnoredWhenDisabled() {
        var s = AppearanceSpec()
        s = AppearanceReducer.reduce(s, AppearanceEvent.SetMonetEnabled(true))
        assertTrue(s.monetEnabled)
        s = AppearanceReducer.reduce(s, AppearanceEvent.MonetColorResolved(0xFF112233L))
        assertEquals(0xFF112233L, s.accentArgb)

        s = AppearanceReducer.reduce(s, AppearanceEvent.SetAccent(0xFF6D28D9L))
        assertFalse("手选色卡后关闭 Monet", s.monetEnabled)
        val before = s.accentArgb
        s = AppearanceReducer.reduce(s, AppearanceEvent.MonetColorResolved(0xFF445566L))
        assertEquals("Monet 关闭后收到的壁纸色不覆盖手选色卡", before, s.accentArgb)
    }

    @Test
    fun hsvArgbRoundTripKeepsColorChannelsWithinTolerance() {
        val samples = listOf(0xFF2563EBL, 0xFFDC2626L, 0xFF047857L, 0xFF000000L, 0xFFFFFFFFL)
        for (argb in samples) {
            val (h, s, v) = argbToHsv(argb)
            val back = hsvToArgb(h, s, v)
            for (shift in listOf(16, 8, 0)) {
                val a = ((argb shr shift) and 0xFFL).toInt()
                val b = ((back shr shift) and 0xFFL).toInt()
                assertTrue("HSV 往返通道误差应 <=1: $a vs $b", kotlin.math.abs(a - b) <= 1)
            }
        }
    }

    @Test
    fun hexFormattingAndResetWork() {
        assertEquals("#0A1B2C", formatHexColor(0xFF0A1B2CL))
        val custom = AppearanceReducer.reduce(AppearanceSpec(), AppearanceEvent.SetUiScale(1.2f))
        val reset = AppearanceReducer.reduce(custom, AppearanceEvent.Reset)
        assertEquals(AppearanceSpec(), reset)
        assertEquals(ThemeMode.SYSTEM, reset.themeMode)
    }

    @Test
    fun neutralAccentResolvesPureBlackWhiteByThemeAndCustomOverrides() {
        val neutral = AppearanceSpec()
        assertEquals(NEUTRAL_ACCENT, neutral.accentArgb)
        assertEquals(0xFFF5F5F5L, resolveAccentArgb(neutral, true))
        assertEquals(0xFF171717L, resolveAccentArgb(neutral, false))
        val colored = AppearanceReducer.reduce(neutral, AppearanceEvent.SetAccent(0xFF2563EBL))
        assertEquals(0xFF2563EBL, resolveAccentArgb(colored, true))
    }
}
