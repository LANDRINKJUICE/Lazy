package io.github.landrindkjuice.lazy.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.composeunstyled.UnstyledDisclosedContent
import com.composeunstyled.UnstyledDisclosure
import com.composeunstyled.UnstyledDisclosureButton

/**
 * Lazy 折叠面板（包 Compose Unstyled 2.11 `UnstyledDisclosure` / `UnstyledDisclosureButton` / `UnstyledDisclosedContent`）。
 * 上游处理展开状态回调、折叠按钮语义（expanded/role）、点击与无动画/自定义动画插槽；
 * 展开/收起默认使用上游插槽行为，不额外包动画避免与预测返回冲突。
 */
@Composable
fun LazyDisclosure(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (expanded: Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    UnstyledDisclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier.fillMaxWidth(),
    ) {
        UnstyledDisclosureButton(
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                header(expanded)
            }
        }
        UnstyledDisclosedContent {
            content()
        }
    }
}

@Preview(widthDp = 320, heightDp = 96, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun LazyDisclosurePreview() {
    LazyDisclosure(expanded = true, onExpandedChange = {}, header = { LazyText("标题") }) {
        LazyText("详情内容")
    }
}
