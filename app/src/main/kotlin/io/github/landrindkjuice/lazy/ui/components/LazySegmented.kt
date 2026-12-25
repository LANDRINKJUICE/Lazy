package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.composeunstyled.Tab
import com.composeunstyled.TabList
import com.composeunstyled.UnstyledTabGroup
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LocalLazyColors
import io.github.landrindkjuice.lazy.ui.design.LocalLazyShapes

/**
 * Lazy 分段选择器（包 Compose Unstyled 2.11 `UnstyledTabGroup` + `TabList` + `Tab`）。
 * 视觉结构照 shadcn `tabs.tsx`：列表 h-9 rounded-lg bg-muted p-[3px]，选中项 rounded-md bg-background。
 */
@Composable
fun <T> LazySegmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLazyColors.current
    val shapes = LocalLazyShapes.current

    UnstyledTabGroup(
        selectedTab = selected,
        onSelectedTabChange = onSelect,
        tabs = options.map { it.first },
        modifier = modifier.fillMaxWidth(),
    ) {
        TabList(
            modifier = Modifier
                .fillMaxWidth()
                .height(LazyDim.tabsH)
                .clip(shapes.lg)
                .background(colors.muted)
                .padding(LazyDim.tabsInset),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(LazyDim.s1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEach { (key, label) ->
                    val active = key == selected
                    Tab(
                        key = key,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(shapes.md)
                            .background(if (active) colors.surfaceRaised else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        LazyText(
                            text = label,
                            color = if (active) colors.text else colors.textSecondary,
                            medium = active,
                            maxLines = 1,
                            center = true,
                        )
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 320, heightDp = 56, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazySegmentedPreview() {
    LazySegmented(
        options = listOf("light" to "浅色", "dark" to "深色", "system" to "跟随系统"),
        selected = "dark",
        onSelect = {},
    )
}
