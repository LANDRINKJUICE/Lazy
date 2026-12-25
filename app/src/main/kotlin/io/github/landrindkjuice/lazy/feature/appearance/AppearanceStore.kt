package io.github.landrindkjuice.lazy.feature.appearance

import android.content.Context
import io.github.landrindkjuice.lazy.core.model.AppearanceReducer
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.ThemeMode

/**
 * 外观设置本地持久化（只写 App 私有 SharedPreferences，数据不出应用目录）。
 */
class AppearanceStore(context: Context) {
    val appContext: Context = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppearanceSpec {
        val migrated = prefs.getInt(KEY_VERSION, 1) >= STORE_VERSION
        val mode = when (prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
        val loaded = AppearanceSpec(
            themeMode = mode,
            accentArgb = if (migrated) prefs.getLong(KEY_ACCENT, AppearanceSpec().accentArgb) else AppearanceSpec().accentArgb,
            monetEnabled = migrated && prefs.getBoolean(KEY_MONET, false),
            uiScale = AppearanceReducer.snapUiScale(prefs.getFloat(KEY_SCALE, 1.0f)),
            cornerRadius = AppearanceReducer.snapRadius(prefs.getFloat(KEY_RADIUS, 12f)),
            swipeBackEnabled = prefs.getBoolean(KEY_SWIPE, true),
            predictiveBackEnabled = prefs.getInt(KEY_VERSION, 1) >= STORE_VERSION && prefs.getBoolean(KEY_PRED, false),
            progressiveBlurEnabled = prefs.getBoolean(KEY_BLUR, true),
            blurStrength = AppearanceReducer.clampBlurStrength(prefs.getFloat(KEY_BLUR_STR, 0.6f)),
            monoCommands = prefs.getBoolean(KEY_MONO_CMD, true),
            monoBody = prefs.getBoolean(KEY_MONO_BODY, false),
            reducedMotion = prefs.getBoolean(KEY_MOTION, false),
            pureBlack = prefs.getBoolean(KEY_PURE_BLACK, false),
        )
        if (!migrated) save(loaded)
        return loaded
    }

    fun save(spec: AppearanceSpec) {
        prefs.edit()
            .putInt(KEY_VERSION, STORE_VERSION)
            .putString(KEY_THEME_MODE, spec.themeMode.name)
            .putLong(KEY_ACCENT, spec.accentArgb)
            .putBoolean(KEY_MONET, spec.monetEnabled)
            .putFloat(KEY_SCALE, spec.uiScale)
            .putFloat(KEY_RADIUS, spec.cornerRadius)
            .putBoolean(KEY_SWIPE, spec.swipeBackEnabled)
            .putBoolean(KEY_PRED, spec.predictiveBackEnabled)
            .putBoolean(KEY_BLUR, spec.progressiveBlurEnabled)
            .putFloat(KEY_BLUR_STR, spec.blurStrength)
            .putBoolean(KEY_MONO_CMD, spec.monoCommands)
            .putBoolean(KEY_MONO_BODY, spec.monoBody)
            .putBoolean(KEY_MOTION, spec.reducedMotion)
            .putBoolean(KEY_PURE_BLACK, spec.pureBlack)
            .apply()
    }

    companion object {
        private const val STORE_VERSION = 3
        private const val KEY_VERSION = "store_version"
        private const val PREFS_NAME = "lazy_appearance"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT = "accent_argb"
        private const val KEY_MONET = "monet_enabled"
        private const val KEY_SCALE = "ui_scale"
        private const val KEY_RADIUS = "corner_radius"
        private const val KEY_SWIPE = "swipe_back"
        private const val KEY_PRED = "pred_back"
        private const val KEY_BLUR = "progressive_blur"
        private const val KEY_BLUR_STR = "blur_strength"
        private const val KEY_MONO_CMD = "mono_commands"
        private const val KEY_MONO_BODY = "mono_body"
        private const val KEY_MOTION = "reduced_motion"
        private const val KEY_PURE_BLACK = "pure_black"
    }
}
