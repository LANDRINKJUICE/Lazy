package io.github.landrindkjuice.lazy.feature.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import io.github.landrindkjuice.lazy.R
import androidx.compose.ui.text.input.ImeAction
import io.github.landrindkjuice.lazy.core.model.AppearanceEvent
import io.github.landrindkjuice.lazy.core.model.AppearanceSpec
import io.github.landrindkjuice.lazy.core.model.NEUTRAL_ACCENT
import io.github.landrindkjuice.lazy.core.model.argbToHsv
import io.github.landrindkjuice.lazy.core.model.formatHexColor
import io.github.landrindkjuice.lazy.core.model.hsvToArgb
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.ui.design.LazyDim
import io.github.landrindkjuice.lazy.ui.design.LazyMonoFontFamily

/**
 * 由 Navigation3 `DialogSceneStrategy` 承载的对话框内容（M3 `Card` 容器）。
 * 返回关闭与点外关闭由外层官方 `DialogScene` 统一驱动 `onBack` 弹栈；
 * 内容内部的「关闭/完成」按钮也只调用传入的 `onClose`（同一弹栈动作），不再自建第二套返回逻辑。
 */
@Composable
fun SearchDialogContent(
    state: ShellUiState,
    onSelectSession: (String) -> Unit,
    onClose: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString().trim()
    val matched = if (query.isEmpty()) state.sessions else state.sessions.filter { it.contains(query, ignoreCase = true) }

    Card(modifier = Modifier.fillMaxWidth().widthIn(min = LazyDim.drawerMaxWidth)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(LazyDim.screenPadding),
            verticalArrangement = Arrangement.spacedBy(LazyDim.blockSpacing),
        ) {
            Text("搜索对话", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                state = searchState,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("会话标题") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = LazyDim.modelListMaxHeight),
                verticalArrangement = Arrangement.spacedBy(LazyDim.tightSpacing),
            ) {
                items(items = matched, key = { it }) { title ->
                    ListItem(
                        headlineContent = { Text(title) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                        modifier = Modifier.clickable { onSelectSession(title) },
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onClose) { Text("关闭") }
            }
        }
    }
}

@Composable
fun PaletteDialogContent(
    spec: AppearanceSpec,
    onAppearanceEvent: (AppearanceEvent) -> Unit,
    onClose: () -> Unit,
) {
    val initial = if (spec.accentArgb == NEUTRAL_ACCENT) 0xFF2563EBL else spec.accentArgb
    val hsv = remember(initial) { argbToHsv(initial) }
    var h by remember(initial) { mutableStateOf(hsv.first) }
    var s by remember(initial) { mutableStateOf(hsv.second) }
    var v by remember(initial) { mutableStateOf(hsv.third) }
    val currentArgb = hsvToArgb(h, s, v)

    Card(modifier = Modifier.fillMaxWidth().widthIn(min = LazyDim.drawerMaxWidth)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(LazyDim.screenPadding),
            verticalArrangement = Arrangement.spacedBy(LazyDim.itemSpacing),
        ) {
            Text(formatHexColor(currentArgb), fontFamily = LazyMonoFontFamily, style = MaterialTheme.typography.titleMedium)
            Surface(
                modifier = Modifier.fillMaxWidth().height(LazyDim.colorPreviewHeight),
                shape = MaterialTheme.shapes.medium,
                color = Color(currentArgb),
            ) {}
            Text("H", style = MaterialTheme.typography.labelMedium)
            Slider(value = h, onValueChange = { h = it; onAppearanceEvent(AppearanceEvent.SetAccent(hsvToArgb(h, s, v))) }, valueRange = 0f..360f)
            Text("S", style = MaterialTheme.typography.labelMedium)
            Slider(value = s, onValueChange = { s = it; onAppearanceEvent(AppearanceEvent.SetAccent(hsvToArgb(h, s, v))) }, valueRange = 0f..1f)
            Text("V", style = MaterialTheme.typography.labelMedium)
            Slider(value = v, onValueChange = { v = it; onAppearanceEvent(AppearanceEvent.SetAccent(hsvToArgb(h, s, v))) }, valueRange = 0f..1f)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onClose) { Text("完成") }
            }
        }
    }
}

@Composable
fun AttachmentSourceContent(
    onPickFolder: () -> Unit,
    onPickImage: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Card(modifier = Modifier.fillMaxWidth().widthIn(min = LazyDim.drawerMaxWidth)) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = LazyDim.itemSpacing)) {
            ListItem(
                headlineContent = { Text("文件夹") },
                leadingContent = { Icon(painterResource(R.drawable.ic_lz_folder), contentDescription = null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                modifier = Modifier.clickable { onPickFolder() },
            )
            ListItem(
                headlineContent = { Text("图片") },
                leadingContent = { Icon(painterResource(R.drawable.ic_lz_image), contentDescription = null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent, contentColor = scheme.onSurface),
                modifier = Modifier.clickable { onPickImage() },
            )
        }
    }
}
