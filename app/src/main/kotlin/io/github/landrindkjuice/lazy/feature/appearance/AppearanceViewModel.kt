package io.github.landrindkjuice.lazy.feature.appearance

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceReducer
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 外观状态 ViewModel：唯一状态源为 StateFlow<AppearanceSpec>，Reducer 迁移后落私有持久化。
 */
class AppearanceViewModel(private val store: AppearanceStore) : ViewModel() {
    private val _uiState = MutableStateFlow(store.load())
    val uiState: StateFlow<AppearanceSpec> = _uiState.asStateFlow()

    fun onEvent(event: AppearanceEvent) {
        onEventInternal(event)
        if (event is AppearanceEvent.SetMonetEnabled && event.enabled) {
            refreshMonetColorIfNeeded()
        }
    }

    fun refreshMonetColorIfNeeded() {
        if (!_uiState.value.monetEnabled) return
        val context = store.appContext
        val argb = readWallpaperSeedArgb(context)
        if (argb != null) {
            // Monet 壁纸色直接作背景种子时若太亮，压暗到适合做强调色的明度，保证文字可读
            val tuned = tuneAccentForReadability(argb)
            onEventInternal(AppearanceEvent.MonetColorResolved(tuned))
        }
    }

    private fun onEventInternal(event: AppearanceEvent) {
        _uiState.update { current -> AppearanceReducer.reduce(current, event) }
        store.save(_uiState.value)
    }

    private fun readWallpaperSeedArgb(context: Context): Long? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) {
            Log.w(TAG, "Monet requires API 27+, skipped: code=SDK_TOO_LOW stage=read actualSdk=${Build.VERSION.SDK_INT}")
            return null
        }
        return try {
            val c = WallpaperManager.getInstance(context)
                .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                ?.primaryColor
            c?.let { (it.toArgb().toLong() and 0xFFFFFFFFL) }
        } catch (e: RuntimeException) {
            Log.w(TAG, "readWallpaperColors failed: code=WALLPAPER_READ stage=read detail=${e.message}")
            null
        }
    }

    private fun tuneAccentForReadability(argb: Long): Long {
        // 若壁纸色过亮（亮度对比白字不足 3:1），与白字对比太低就稍微压暗；若过暗则提亮，避免按钮变成黑疙瘩
        var result = argb
        for (i in 0 until 8) {
            val crWhite = io.github.landrindkjuice.lazy.core.model.contrastRatio(0xFFFFFFFFL, result)
            val crDark = io.github.landrindkjuice.lazy.core.model.contrastRatio(0xFF0F172AL, result)
            val best = maxOf(crWhite, crDark)
            if (best >= 4.5) return result
            if (crWhite > crDark) {
                // 压暗一档
                result = scaleChannels(result, 0.85)
            } else {
                // 提亮一档
                result = scaleChannels(result, 1.18)
            }
        }
        return result
    }

    private fun scaleChannels(argb: Long, factor: Double): Long {
        val r = (((argb shr 16) and 0xFFL).toInt() * factor).toInt().coerceIn(0, 255)
        val g = (((argb shr 8) and 0xFFL).toInt() * factor).toInt().coerceIn(0, 255)
        val b = ((argb and 0xFFL).toInt() * factor).toInt().coerceIn(0, 255)
        return (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }

    companion object {
        private const val TAG = "LazyAppearance"

        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppearanceViewModel(AppearanceStore(context.applicationContext)) as T
                }
            }
    }
}
