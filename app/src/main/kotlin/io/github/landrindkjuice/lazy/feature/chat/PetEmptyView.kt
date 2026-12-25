package io.github.landrindkjuice.lazy.feature.chat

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
import androidx.compose.ui.tooling.preview.Preview
import io.github.landrindkjuice.lazy.R
import io.github.landrindkjuice.lazy.ui.components.PixelIcon
import io.github.landrindkjuice.lazy.ui.design.LazyColors
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.pixel.PetSprites
import io.github.landrindkjuice.lazy.ui.pixel.PixelSprite
import io.github.landrindkjuice.lazy.ui.pixel.pixelBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private enum class PetMode { Idle, Happy, Sleep }

/**
 * 新会话空态像素宠物机（本地互动、零网络、零解释文案）。
 * 角色矩阵与画布 `新会话宠物` 一致（22×22 点阵按 24 物理像素/格整数缩放）。
 * 卡片宽度固定，高度随内容包裹，由外层居中。
 */
@Composable
fun PetEmptyView(modifier: Modifier = Modifier) {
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
        val cardWidth = minOf(maxWidth * 0.86f, LazyDim.px(768))
        Column(
            modifier = Modifier
                .width(cardWidth)
                .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
                .padding(LazyDim.s4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LazyDim.s4),
        ) {
            Box(
                modifier = Modifier
                    .size(LazyDim.px(576))
                    .pixelBox(background = LazyColors.Bg, borderWidth = LazyDim.border)
                    .clickable {
                        mode = PetMode.Happy
                        mood = (mood + 1).coerceAtMost(3)
                    },
                contentAlignment = Alignment.Center,
            ) {
                PixelSprite(
                    rows = spriteRows,
                    palette = PetSprites.Palette,
                    modifier = Modifier.size(LazyDim.px(528)),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(LazyDim.s2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) { index ->
                    PixelSprite(
                        rows = if (index < mood) PetSprites.HeartFull else PetSprites.HeartEmpty,
                        palette = PetSprites.HeartPalette,
                        modifier = Modifier.size(LazyDim.px(84)),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(LazyDim.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PetActionButton(iconRes = R.drawable.ic_px_heart, label = "摸头") {
                    mode = PetMode.Happy
                    mood = (mood + 1).coerceAtMost(3)
                }
                PetActionButton(iconRes = R.drawable.ic_px_gamepad, label = "玩耍") {
                    mode = PetMode.Happy
                    mood = (mood + 1).coerceAtMost(3)
                }
                PetActionButton(iconRes = R.drawable.ic_px_moon, label = "睡觉") {
                    mode = PetMode.Sleep
                }
            }
        }
    }
}

@Composable
private fun PetActionButton(iconRes: Int, label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(LazyDim.h48)
            .pixelBox(background = LazyColors.Surface, borderWidth = LazyDim.border, shadowOffset = LazyDim.shadow)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(resId = iconRes, contentDescription = label, modifier = Modifier.size(LazyDim.iconLg))
    }
}

@Preview(widthDp = 375, heightDp = 812, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun PetEmptyViewPreview() {
    PetEmptyView()
}
