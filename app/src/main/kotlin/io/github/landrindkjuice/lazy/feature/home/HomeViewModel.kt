package io.github.landrindkjuice.lazy.feature.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.core.model.ModelItem
import io.github.landrindkjuice.lazy.core.model.ProviderFilter
import io.github.landrindkjuice.lazy.core.model.ToolStep
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HomePopup {
    NONE,
    OVERFLOW_MENU,
    CUSTOM_QA,
    ATTACH,
    MODEL_SHEET,
}

data class HomeUiState(
    val messages: List<ChatEntry> = emptyList(),
    val quickIds: List<String> = emptyList(),
    val draft: String = "",
    val voiceListening: Boolean = false,
    val agentRunning: Boolean = false,
    val popup: HomePopup = HomePopup.NONE,
    val selectedModelId: String = "deepseek-v3.2",
    val providerFilter: String = "all",
    val modelQuery: String = "",
    val reasoningEffort: String = "high",
    val subAgentEnabled: Boolean = true,
    val modelSectionOpen: Boolean = true,
    val effortSectionOpen: Boolean = false,
    val expandedThinking: Set<Long> = emptySet(),
    val expandedTools: Set<Long> = emptySet(),
    val toastTick: Long = 0L,
    val toastText: String = "",
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    companion object {
        private const val PREFS_NAME = "lazy_home_prefs"
        private const val KEY_QUICK_IDS = "quick_action_ids"

        val PROVIDERS: List<ProviderFilter> = listOf(
            ProviderFilter("all", "全部"),
            ProviderFilter("deepseek", "DeepSeek"),
            ProviderFilter("openai", "OpenAI"),
            ProviderFilter("anthropic", "Claude"),
        )

        val MODELS: List<ModelItem> = listOf(
            ModelItem("deepseek-v3.2", "deepseek", "DeepSeek V3.2"),
            ModelItem("deepseek-r1", "deepseek", "DeepSeek R1"),
            ModelItem("gpt-5.2", "openai", "GPT-5.2"),
            ModelItem("claude-sonnet-4.5", "anthropic", "Claude Sonnet 4.5"),
            ModelItem("gemini-3-pro", "google", "Gemini 3 Pro"),
        )

        val EFFORT_WIRES: List<String> = listOf(
            "off", "default", "minimal", "low", "medium", "high", "xhigh", "max",
        )
    }

    private val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var demoJob: Job? = null

    private val _ui = MutableStateFlow(
        HomeUiState(
            messages = seedMessages(),
            quickIds = resolveQuickIds(prefs.getString(KEY_QUICK_IDS, null)),
        ),
    )
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    fun openPopup(target: HomePopup) {
        _ui.update { state ->
            val next = if (state.popup == target) HomePopup.NONE else target
            state.copy(popup = next)
        }
    }

    fun closePopups() {
        _ui.update { it.copy(popup = HomePopup.NONE) }
    }

    fun openCustomQuickBar() {
        // 菜单卡原地保持展开，在同一张展开卡内平滑切换成管理卡（不关掉重开）
        _ui.update { it.copy(popup = HomePopup.CUSTOM_QA) }
    }

    fun moveQuick(from: Int, to: Int) {
        val current = _ui.value.quickIds
        val next = moveQuickIds(current, from, to)
        if (next == current) return
        prefs.edit().putString(KEY_QUICK_IDS, encodeQuickIds(next)).apply()
        _ui.update { it.copy(quickIds = next) }
    }

    fun toggleQuick(id: String) {
        val current = _ui.value.quickIds
        val next = toggleQuickId(current, id)
        if (next == current) return
        prefs.edit().putString(KEY_QUICK_IDS, encodeQuickIds(next)).apply()
        _ui.update { it.copy(quickIds = next) }
    }

    fun onQuickActionClick(id: String) {
        val item = QuickActionCatalog.byId(id) ?: run {
            emitToast("未知快捷入口：$id")
            return
        }
        when (item.kind) {
            QuickActionKind.PANEL -> openPopup(HomePopup.MODEL_SHEET)
            QuickActionKind.TOGGLE -> toggleVoice()
            QuickActionKind.COMMAND -> emitToast("${item.label} 将在后续接入")
        }
    }

    private fun toggleVoice() {
        _ui.update { state -> state.copy(voiceListening = !state.voiceListening) }
    }

    fun stopVoiceKeepDraft() {
        _ui.update { state -> state.copy(voiceListening = false) }
    }

    fun setDraft(text: String) {
        _ui.update { it.copy(draft = text) }
    }

    fun onPrimaryComposerAction() {
        val current = _ui.value
        if (current.agentRunning) {
            demoJob?.cancel()
            _ui.update { it.copy(agentRunning = false) }
            return
        }
        val text = current.draft.trim()
        if (text.isEmpty()) {
            emitToast("先输入想说的话")
            return
        }
        val baseId = System.currentTimeMillis()
        val userMsg = ChatEntry.UserBubble(id = baseId, text = text)
        _ui.update {
            it.copy(
                draft = "",
                agentRunning = true,
                popup = HomePopup.NONE,
                messages = it.messages + userMsg,
            )
        }
        // 壳子阶段本地演示执行态，让 ↑ 与 ■ 的状态切换可真实体验；模型接入后替换为真实请求生命周期。
        demoJob?.cancel()
        demoJob = viewModelScope.launch {
            delay(3200)
            val reply = ChatEntry.AgentTurn(
                id = baseId + 1L,
                thinking = "",
                tools = emptyList(),
                reply = "已收到：「$text」。模型接口接通后这里会显示真实执行结果。",
            )
            _ui.update { state ->
                state.copy(agentRunning = false, messages = state.messages + reply)
            }
        }
    }

    fun selectModel(modelId: String) {
        _ui.update { it.copy(selectedModelId = modelId) }
    }

    fun setProviderFilter(providerId: String) {
        _ui.update { it.copy(providerFilter = providerId) }
    }

    fun setModelQuery(query: String) {
        _ui.update { it.copy(modelQuery = query) }
    }

    fun setReasoningEffort(effort: String) {
        if (effort !in EFFORT_WIRES) {
            emitToast("未知思考档位：$effort")
            return
        }
        _ui.update { it.copy(reasoningEffort = effort) }
    }

    fun setSubAgentEnabled(enabled: Boolean) {
        _ui.update { it.copy(subAgentEnabled = enabled) }
    }

    fun toggleModelSection() {
        _ui.update { it.copy(modelSectionOpen = !it.modelSectionOpen) }
    }

    fun toggleEffortSection() {
        _ui.update { it.copy(effortSectionOpen = !it.effortSectionOpen) }
    }

    fun toggleThinking(entryId: Long) {
        _ui.update { state ->
            val next = state.expandedThinking.toMutableSet().apply {
                if (!add(entryId)) remove(entryId)
            }
            state.copy(expandedThinking = next)
        }
    }

    fun toggleTool(toolId: Long) {
        _ui.update { state ->
            val next = state.expandedTools.toMutableSet().apply {
                if (!add(toolId)) remove(toolId)
            }
            state.copy(expandedTools = next)
        }
    }

    fun emitToast(message: String) {
        _ui.update { it.copy(toastTick = it.toastTick + 1L, toastText = message) }
    }

    private fun seedMessages(): List<ChatEntry> {
        return listOf(
            ChatEntry.UserBubble(id = 1L, text = "截图都堆在相册里，帮我数数看。"),
            ChatEntry.AgentTurn(
                id = 2L,
                thinking = "先确认相册截图目录的文件数量与类型分布。",
                tools = listOf(
                    ToolStep(
                        id = 101L,
                        command = "ls /sdcard/DCIM",
                        cost = "0.2s",
                        output = listOf("Screenshots", "Camera"),
                    ),
                    ToolStep(
                        id = 102L,
                        command = "find /sdcard/DCIM -name \"*.png\"",
                        cost = "0.4s",
                        output = listOf("共匹配到 1,284 个 .png 文件"),
                    ),
                    ToolStep(
                        id = 103L,
                        command = "python3 dedupe.py --scan",
                        cost = "0.8s",
                        output = listOf("扫描完成：42 组内容哈希相同的副本"),
                    ),
                ),
                reply = "一共 1,284 张截图，占 186 MB。",
            ),
            ChatEntry.UserBubble(id = 3L, text = "重复的删掉，原图别动。"),
            ChatEntry.AgentTurn(
                id = 4L,
                thinking = "仅清理哈希完全一致的重复副本，保留每组第一份原图并复核。",
                tools = listOf(
                    ToolStep(
                        id = 104L,
                        command = "python3 dedupe.py --clean",
                        cost = "1.6s",
                        output = listOf("已清理 42 组重复副本"),
                    ),
                    ToolStep(
                        id = 105L,
                        command = "sha256sum -c list.sha256",
                        cost = "2.1s",
                        output = listOf("全部原图哈希校验通过"),
                    ),
                ),
                reply = "42 组重复副本已清理，原图完好。",
            ),
            ChatEntry.UserBubble(id = 5L, text = "顺便按拍摄月份建文件夹归档好。"),
            ChatEntry.AgentTurn(
                id = 6L,
                thinking = "按图片 EXIF 拍摄月份分组到 YYYY-MM 目录，先预演核对数量再执行移动。",
                tools = listOf(
                    ToolStep(
                        id = 106L,
                        command = "python3 archive_by_month.py --dry-run",
                        cost = "0.3s",
                        output = listOf("匹配到 18 个拍摄月份，预计归档 1,242 张原图"),
                    ),
                    ToolStep(
                        id = 107L,
                        command = "python3 archive_by_month.py --apply",
                        cost = "1.2s",
                        output = listOf("已创建 18 个月份目录并完成移动"),
                    ),
                ),
                reply = "已按月份归档到 18 个文件夹。",
            ),
            ChatEntry.UserBubble(id = 7L, text = "最后在桌面留一份清单。"),
            ChatEntry.AgentTurn(
                id = 8L,
                thinking = "导出 CSV 路径清单并复核行数与归档文件总数一致。",
                tools = listOf(
                    ToolStep(
                        id = 108L,
                        command = "python3 export_index.py --csv index.csv",
                        cost = "0.4s",
                        output = listOf("已导出 1,242 行路径记录并校验通过"),
                    ),
                ),
                reply = "清单已生成在桌面，共 1,242 个文件。",
            ),
            ChatEntry.UserBubble(id = 9L, text = "再把大于 5MB 的原图单独列出来。"),
            ChatEntry.AgentTurn(
                id = 10L,
                thinking = "用 find 按大小过滤原始照片，按体积从大到小排序输出前 20 张。",
                tools = listOf(
                    ToolStep(
                        id = 109L,
                        command = "find . -name '*.jpg' -size +5M",
                        cost = "0.5s",
                        output = listOf("找到 37 张大于 5MB 的原图，合计 286 MB"),
                    ),
                ),
                reply = "有 37 张超过 5MB 的原图，最大的是 11.8 MB。",
            ),
            ChatEntry.UserBubble(id = 11L, text = "先别压缩，只把这 37 张路径记下来。"),
            ChatEntry.AgentTurn(
                id = 12L,
                thinking = "仅记录大体积原图相对路径到独立文本，不改动图片本身。",
                tools = listOf(
                    ToolStep(
                        id = 110L,
                        command = "python3 record_large.py --append large.txt",
                        cost = "0.2s",
                        output = listOf("已追加 37 条路径到 large.txt"),
                    ),
                ),
                reply = "37 个路径已记到 large.txt，原图一张没动。",
            ),
            ChatEntry.UserBubble(id = 13L, text = "看看现在磁盘还剩多少空间。"),
            ChatEntry.AgentTurn(
                id = 14L,
                thinking = "读取 /sdcard 分区 df 统计可用容量。",
                tools = listOf(
                    ToolStep(
                        id = 111L,
                        command = "df -h /sdcard",
                        cost = "0.1s",
                        output = listOf("已用 142G / 总计 256G，可用 110G"),
                    ),
                ),
                reply = "还剩 110 GB 可用，空间很宽裕。",
            ),
            ChatEntry.UserBubble(id = 15L, text = "好，今天先整理到这里。"),
            ChatEntry.AgentTurn(
                id = 16L,
                thinking = "确认本次所有写操作已完成落盘，无需再执行新任务。",
                tools = emptyList(),
                reply = "好，清单和路径都保存在桌面了。",
            ),
        )
    }
}
