package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.pixel.PixelSprite
import io.github.landrindkjuice.lazy.ui.pixel.PetSprites
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private enum class PetMode { Idle, Happy, Sleep }

/**
 * 新会话空态：极简小彩蛋卡（M3 Card + IconButton 官方组件），小企鹅围巾随当前主色变化。
 */
@Composable
fun PetEmptyView(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    var mode by remember { mutableStateOf(PetMode.Idle) }
    var blinking by remember { mutableStateOf(false) }
    var mood by remember { mutableIntStateOf(1) }

    LaunchedEffect(mode) {
        blinking = false
        if (mode == PetMode.Idle) {
            while (isActive) {
                delay(4_200)
                blinking = true
                delay(180)
                blinking = false
            }
        } else if (mode == PetMode.Happy) {
            delay(1_300)
            mode = PetMode.Idle
        }
    }

    val spriteRows = when {
        mode == PetMode.Happy -> PetSprites.Happy
        mode == PetMode.Sleep || blinking -> PetSprites.Blink
        else -> PetSprites.Idle
    }

    val spritePalette = mapOf<Char, Color>(
        'k' to scheme.onSurface,
        'w' to scheme.surface,
        'y' to scheme.primary,
        'r' to scheme.onSurfaceVariant,
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(shape = MaterialTheme.shapes.large) {
            Column(
                modifier = Modifier.padding(LazyDim.blockSpacing),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = scheme.surfaceContainerHighest,
                    modifier = Modifier.size(LazyDim.colorPreviewHeight * 4),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PixelSprite(
                            rows = spriteRows,
                            palette = spritePalette,
                            modifier = Modifier.size(LazyDim.colorPreviewHeight * 3),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    repeat(3) { index ->
                        Icon(
                            painter = painterResource(R.drawable.ic_lz_heart),
                            contentDescription = null,
                            tint = if (index < mood) scheme.primary else scheme.outline,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing)) {
                    IconButton(onClick = { mode = PetMode.Happy; mood = (mood + 1).coerceAtMost(3) }) {
                        Icon(painterResource(R.drawable.ic_lz_heart), contentDescription = "摸头")
                    }
                    IconButton(onClick = { mode = PetMode.Happy; mood = (mood + 1).coerceAtMost(3) }) {
                        Icon(painterResource(R.drawable.ic_lz_gamepad_2), contentDescription = "玩耍")
                    }
                    IconButton(onClick = { mode = PetMode.Sleep }) {
                        Icon(painterResource(R.drawable.ic_lz_moon), contentDescription = "睡觉")
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 375, heightDp = 640)
@Composable
private fun PetEmptyViewPreview() {
    MaterialTheme {
        PetEmptyView()
    }
}
