package io.github.landrindkjuice.lazy.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.components.LazyIcon
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes
import io.github.landrindkjuice.lazy.ui.pixel.PetSprites
import io.github.landrindkjuice.lazy.ui.pixel.PixelSprite
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private enum class PetMode { Idle, Happy, Sleep }

/**
 * 新会话空态：小企鹅作为唯一像素彩蛋安置在现代圆角容器里（围巾色跟随主题强调色，零解释文案）。
 */
@Composable
fun PetEmptyView(modifier: Modifier = Modifier) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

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

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val cardWidth = minOf(maxWidth * 0.78f, LazyDim.petCardWidth)
        Column(
            modifier = Modifier
                .width(cardWidth)
                .clip(shapes.xl)
                .background(colors.surface)
                .border(LazyDim.hairline, colors.border, shapes.xl)
                .padding(LazyDim.s5),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LazyDim.s4),
        ) {
            Box(
                modifier = Modifier
                    .size(LazyDim.petScreenSize)
                    .clip(shapes.lg)
                    .background(colors.muted)
                    .clickable {
                        mode = PetMode.Happy
                        mood = (mood + 1).coerceAtMost(3)
                    },
                contentAlignment = Alignment.Center,
            ) {
                PixelSprite(
                    rows = spriteRows,
                    palette = PetSprites.petPalette(colors),
                    modifier = Modifier.size(LazyDim.petSpriteSize),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(LazyDim.s2)) {
                repeat(3) { index ->
                    LazyIcon(
                        resId = R.drawable.ic_lz_heart,
                        contentDescription = null,
                        size = LazyDim.iconSm,
                        tint = if (index < mood) colors.danger else colors.border,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(LazyDim.s3)) {
                PetCircleButton(iconRes = R.drawable.ic_lz_heart, label = "摸头") {
                    mode = PetMode.Happy
                    mood = (mood + 1).coerceAtMost(3)
                }
                PetCircleButton(iconRes = R.drawable.ic_lz_gamepad_2, label = "玩耍") {
                    mode = PetMode.Happy
                    mood = (mood + 1).coerceAtMost(3)
                }
                PetCircleButton(iconRes = R.drawable.ic_lz_moon, label = "睡觉") {
                    mode = PetMode.Sleep
                }
            }
        }
    }
}

@Composable
private fun PetCircleButton(iconRes: Int, label: String, onClick: () -> Unit) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    Box(
        modifier = Modifier
            .size(LazyDim.rowH)
            .clip(shapes.pill)
            .background(colors.muted)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LazyIcon(resId = iconRes, contentDescription = label, size = LazyDim.iconMd)
    }
}

@Preview(widthDp = 375, heightDp = 640, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun PetEmptyViewPreview() {
    PetEmptyView()
}
