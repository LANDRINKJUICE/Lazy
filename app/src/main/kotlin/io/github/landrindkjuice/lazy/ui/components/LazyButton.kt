package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

enum class LazyButtonVariant { Primary, Secondary, Outline, Ghost }

/**
 * Lazy 按钮（视觉与尺寸结构照 shadcn `button.tsx`：h-9 px-4 text-sm font-medium rounded-md / icon size-9）。
 */
@Composable
fun LazyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: LazyButtonVariant = LazyButtonVariant.Primary,
    height: Dp = LazyDim.h9,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val bg = when (variant) {
        LazyButtonVariant.Primary -> colors.accent
        LazyButtonVariant.Secondary -> colors.muted
        LazyButtonVariant.Outline, LazyButtonVariant.Ghost -> Color.Transparent
    }
    val alpha = if (!enabled) 0.45f else if (pressed) 0.85f else 1f

    Row(
        modifier = modifier
            .height(height)
            .semantics { role = Role.Button }
            .clip(shapes.md)
            .background(bg.copy(alpha = alpha * bg.alpha))
            .then(
                if (variant == LazyButtonVariant.Outline) {
                    Modifier.border(LazyDim.hairline, colors.border, shapes.md)
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = LazyDim.s4),
        horizontalArrangement = Arrangement.spacedBy(LazyDim.s2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Preview(widthDp = 140, heightDp = 56, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazyButtonPreview() {
    LazyButton(onClick = {}) {
        LazyText("新会话", color = LocalLazyColors.current.onAccent, medium = true)
    }
}
