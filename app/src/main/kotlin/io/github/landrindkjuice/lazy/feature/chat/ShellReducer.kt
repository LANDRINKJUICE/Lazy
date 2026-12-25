package io.github.landrindkjuice.lazy.feature.chat

import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.core.model.FileItem
import io.github.landrindkjuice.lazy.core.model.ModelItem
import io.github.landrindkjuice.lazy.core.model.ProviderFilter
import io.github.landrindkjuice.lazy.core.model.ToolStep

const val SECTION_MODEL = "model"
const val SECTION_EFFORT = "effort"

/**
 * 纯业务状态：只承载会话、消息、模型面板、附件与双栏文件选择。
 * 页面导航交给 Navigation3 `NavBackStack`，侧边抽屉交给 M3 `DrawerState`，
 * 下拉菜单/对话框/底部弹层由其官方组件自管可见性与返回关闭，不在此重复存状态。
 */
data class ShellUiState(
    val modelPanelOpen: Boolean = false,
    val openSection: String? = null,
    val sessions: List<String> = listOf("清理重复截图", "整理桌面文件", "写一个签到脚本"),
    val currentSession: String = "清理重复截图",
    val entriesBySession: Map<String, List<ChatEntry>> = demoSessions(),
    val expandedTools: Set<Long> = emptySet(),
    val expandedThinking: Set<Long> = emptySet(),
    val attachments: List<String> = emptyList(),
    val providers: List<ProviderFilter> = defaultProviders(),
    val selectedProviderId: String = PROVIDER_ALL,
    val models: List<ModelItem> = defaultModels(),
    val selectedModelId: String = "deepseek-v3.2",
    val modelQuery: String = "",
    val effortLevels: List<String> = EFFORT_WIRE_VALUES,
    val selectedEffort: String = "high",
    val subAgentEnabled: Boolean = true,
    val focusSide: String = SIDE_LEFT,
    val leftFiles: List<FileItem> = defaultLeftFiles(),
    val rightFiles: List<FileItem> = defaultRightFiles(),
    val selectedFileKeys: Set<String> = emptySet(),
) {
    val currentEntries: List<ChatEntry>
        get() = entriesBySession[currentSession].orEmpty()

    val currentModelName: String
        get() = models.firstOrNull { it.id == selectedModelId }?.displayName ?: selectedModelId

    val visibleModels: List<ModelItem>
        get() = models.filter { item ->
            val provOk = selectedProviderId == PROVIDER_ALL || item.providerId == selectedProviderId
            val queryOk = modelQuery.isBlank() || item.displayName.contains(modelQuery.trim(), ignoreCase = true)
            provOk && queryOk
        }

    val currentPath: String
        get() = if (focusSide == SIDE_LEFT) LEFT_ROOT_PATH else RIGHT_ROOT_PATH

    companion object {
        const val PROVIDER_ALL = "all"
        const val SIDE_LEFT = "left"
        const val SIDE_RIGHT = "right"
        const val LEFT_ROOT_PATH = "/storage/emulated/0/"
        const val RIGHT_ROOT_PATH = "/workspace/"

        val EFFORT_WIRE_VALUES: List<String> =
            listOf("off", "default", "minimal", "low", "medium", "high", "xhigh", "max")

        private fun defaultProviders() = listOf(
            ProviderFilter(PROVIDER_ALL, "全部"),
            ProviderFilter("deepseek", "DeepSeek"),
            ProviderFilter("openai", "OpenAI"),
            ProviderFilter("anthropic", "Anthropic"),
            ProviderFilter("google", "Google"),
            ProviderFilter("xai", "xAI"),
        )

        private fun defaultModels() = listOf(
            ModelItem("deepseek-v3.2", "deepseek", "DeepSeek V3.2"),
            ModelItem("deepseek-r1", "deepseek", "DeepSeek R1"),
            ModelItem("gpt-5.2", "openai", "GPT-5.2"),
            ModelItem("gpt-5-mini", "openai", "GPT-5 mini"),
            ModelItem("o3", "openai", "o3"),
            ModelItem("claude-sonnet-4-5", "anthropic", "Claude Sonnet 4.5"),
            ModelItem("claude-opus-4-5", "anthropic", "Claude Opus 4.5"),
            ModelItem("gemini-3-pro", "google", "Gemini 3 Pro"),
            ModelItem("gemini-3-flash", "google", "Gemini 3 Flash"),
            ModelItem("grok-4", "xai", "Grok 4"),
        )

        private fun demoSessions(): Map<String, List<ChatEntry>> = mapOf(
            "清理重复截图" to listOf(
                ChatEntry.UserBubble(9001, "截图都堆在相册里，帮我看看有多少。"),
                ChatEntry.AgentTurn(
                    id = 9010,
                    tools = listOf(
                        ToolStep(
                            id = 9101,
                            command = "ls /sdcard/DCIM/Screenshots",
                            cost = "0.2s",
                            output = listOf("screenshot_001.png", "screenshot_002.png", "1284 files total"),
                        ),
                    ),
                    reply = "相册里一共有 1,284 张截图，占 186 MB。",
                ),
                ChatEntry.UserBubble(9002, "重复的删掉，原图别动。"),
                ChatEntry.AgentTurn(
                    id = 9020,
                    thinking = "需要先确认目标目录里的文件清单，按哈希找出内容完全一致的副本，只处理副本不碰原图。",
                    tools = listOf(
                        ToolStep(
                            id = 9201,
                            command = "find /sdcard/DCIM/Screenshots -type f",
                            cost = "0.4s",
                            output = listOf("Found 1284 files", "Permissions OK"),
                        ),
                        ToolStep(
                            id = 9202,
                            command = "python3 /workspace/dedupe.py --dry-run",
                            cost = "0.8s",
                            output = listOf("Scanned 1284 files", "42 duplicate groups found", "Reclaimable: 186 MB"),
                        ),
                        ToolStep(
                            id = 9203,
                            command = "sha256sum -c manifest.sha256",
                            cost = "",
                            output = emptyList(),
                            running = true,
                        ),
                    ),
                    reply = "正在逐张校验原图哈希，确认不误删。",
                ),
            ),
            "整理桌面文件" to listOf(
                ChatEntry.UserBubble(91001, "帮我把下载目录里的安装包归类一下。"),
                ChatEntry.AgentTurn(91010, reply = "先帮你列出最近 30 天的安装包清单。"),
            ),
        )

        private fun defaultLeftFiles() = listOf(
            FileItem("..", isFolder = true, subInfo = "", isUp = true),
            FileItem("DCIM", isFolder = true, subInfo = "12 项"),
            FileItem("Download", isFolder = true, subInfo = "8 项"),
            FileItem("Pictures", isFolder = true, subInfo = "64 项"),
            FileItem("Documents", isFolder = true, subInfo = "15 项"),
            FileItem("report.csv", isFolder = false, subInfo = "12 KB"),
            FileItem("notes.md", isFolder = false, subInfo = "4 KB"),
            FileItem("todo.txt", isFolder = false, subInfo = "2 KB"),
        )

        private fun defaultRightFiles() = listOf(
            FileItem("..", isFolder = true, subInfo = "", isUp = true),
            FileItem("scripts", isFolder = true, subInfo = "6 项"),
            FileItem("projects", isFolder = true, subInfo = "4 项"),
            FileItem("dedupe.py", isFolder = false, subInfo = "8 KB"),
            FileItem("README.md", isFolder = false, subInfo = "2 KB"),
            FileItem("AGENTS.md", isFolder = false, subInfo = "6 KB"),
        )
    }
}

sealed interface ShellEvent {
    data class SetModelPanelOpen(val open: Boolean) : ShellEvent
    data class ToggleSection(val section: String) : ShellEvent
    data class SetSectionExpanded(val section: String, val expanded: Boolean) : ShellEvent
    data class SelectSession(val title: String) : ShellEvent
    data object NewSession : ShellEvent
    data class SetToolExpanded(val toolId: Long, val expanded: Boolean) : ShellEvent
    data class SetThinkingExpanded(val entryId: Long, val expanded: Boolean) : ShellEvent
    data class SelectProvider(val providerId: String) : ShellEvent
    data class ChangeModelQuery(val query: String) : ShellEvent
    data class SelectModel(val modelId: String) : ShellEvent
    data class SelectEffortIndex(val index: Int) : ShellEvent
    data class SetSubAgent(val enabled: Boolean) : ShellEvent
    data class SendMessage(val text: String) : ShellEvent
    data class FocusPane(val side: String) : ShellEvent
    data class ToggleFile(val key: String) : ShellEvent
    data object SendSelectedFilesToChat : ShellEvent
    data class RemoveAttachment(val name: String) : ShellEvent
    data class AddAttachment(val name: String) : ShellEvent
    data object CopySelectedToOtherSide : ShellEvent
}

/**
 * 纯函数业务状态迁移（UI 与 JVM 单测共用）。
 */
object ShellReducer {

    fun initialState(): ShellUiState = ShellUiState()

    fun fileKey(side: String, name: String): String = "$side:$name"

    fun reduce(state: ShellUiState, event: ShellEvent): ShellUiState = when (event) {
        is ShellEvent.SetModelPanelOpen -> state.copy(
            modelPanelOpen = event.open,
            openSection = if (event.open) (state.openSection ?: SECTION_MODEL) else null,
        )


        is ShellEvent.ToggleSection -> state.copy(
            openSection = if (state.openSection == event.section) null else event.section,
            modelPanelOpen = true,
        )

        is ShellEvent.SetSectionExpanded -> state.copy(
            openSection = when {
                event.expanded -> event.section
                state.openSection == event.section -> null
                else -> state.openSection
            },
        )

        is ShellEvent.SelectSession -> state.copy(
            currentSession = event.title,
            sessions = if (state.sessions.contains(event.title)) state.sessions else state.sessions + event.title,
        )

        ShellEvent.NewSession -> {
            val base = "新会话"
            var index = 1
            while (state.sessions.contains(if (index == 1) base else "$base $index")) index++
            val newTitle = if (index == 1) base else "$base $index"
            state.copy(
                sessions = listOf(newTitle) + state.sessions,
                currentSession = newTitle,
                entriesBySession = state.entriesBySession + (newTitle to emptyList()),
                modelPanelOpen = false,
                openSection = null,
            )
        }

        is ShellEvent.SetToolExpanded -> state.copy(
            expandedTools = if (event.expanded) state.expandedTools + event.toolId else state.expandedTools - event.toolId,
        )

        is ShellEvent.SetThinkingExpanded -> state.copy(
            expandedThinking = if (event.expanded) state.expandedThinking + event.entryId else state.expandedThinking - event.entryId,
        )

        is ShellEvent.SelectProvider -> state.copy(selectedProviderId = event.providerId)

        is ShellEvent.ChangeModelQuery -> state.copy(modelQuery = event.query)

        is ShellEvent.SelectModel -> state.copy(selectedModelId = event.modelId)

        is ShellEvent.SelectEffortIndex -> {
            val safe = event.index.coerceIn(0, state.effortLevels.lastIndex)
            state.copy(selectedEffort = state.effortLevels[safe])
        }

        is ShellEvent.SetSubAgent -> state.copy(subAgentEnabled = event.enabled)

        is ShellEvent.SendMessage -> {
            val text = event.text.trim()
            if (text.isEmpty()) {
                state
            } else {
                val nextId = nextEntryId(state.entriesBySession)
                val entry = ChatEntry.UserBubble(id = nextId, text = text)
                val current = state.entriesBySession[state.currentSession].orEmpty()
                state.copy(entriesBySession = state.entriesBySession + (state.currentSession to (current + entry)))
            }
        }

        is ShellEvent.FocusPane -> {
            if (event.side == ShellUiState.SIDE_LEFT || event.side == ShellUiState.SIDE_RIGHT) {
                state.copy(focusSide = event.side)
            } else {
                state
            }
        }

        is ShellEvent.ToggleFile -> state.copy(
            selectedFileKeys = toggleInSet(state.selectedFileKeys, event.key),
        )

        ShellEvent.SendSelectedFilesToChat -> {
            val picked = state.selectedFileKeys.sorted().mapNotNull { key ->
                val parts = key.split(":", limit = 2)
                val name = parts.getOrElse(1) { return@mapNotNull null }
                val list = if (parts.firstOrNull() == ShellUiState.SIDE_LEFT) state.leftFiles else state.rightFiles
                val item = list.firstOrNull { it.name == name && !it.isUp }
                item?.name
            }.distinct()
            state.copy(
                attachments = (state.attachments + picked).distinct(),
                selectedFileKeys = emptySet(),
            )
        }

        is ShellEvent.RemoveAttachment -> state.copy(
            attachments = state.attachments.filter { it != event.name },
        )

        is ShellEvent.AddAttachment -> {
            val trimmed = event.name.trim()
            if (trimmed.isEmpty()) state else state.copy(attachments = (state.attachments + trimmed).distinct())
        }

        ShellEvent.CopySelectedToOtherSide -> {
            if (state.selectedFileKeys.isEmpty()) {
                state
            } else {
                val toRight = state.focusSide == ShellUiState.SIDE_LEFT
                val sourceList = if (toRight) state.leftFiles else state.rightFiles
                val targetList = if (toRight) state.rightFiles else state.leftFiles
                val toCopy = state.selectedFileKeys.mapNotNull { key ->
                    val side = key.substringBefore(":")
                    val name = key.substringAfter(":")
                    if (side == state.focusSide) {
                        sourceList.firstOrNull { it.name == name && !it.isFolder && !it.isUp }
                    } else {
                        null
                    }
                }.filter { copied -> targetList.none { it.name == copied.name } }

                if (toRight) {
                    state.copy(rightFiles = state.rightFiles + toCopy, selectedFileKeys = emptySet())
                } else {
                    state.copy(leftFiles = state.leftFiles + toCopy, selectedFileKeys = emptySet())
                }
            }
        }
    }

    private fun <T> toggleInSet(set: Set<T>, item: T): Set<T> =
        if (item in set) set - item else set + item

    private fun nextEntryId(map: Map<String, List<ChatEntry>>): Long {
        val maxId = map.values.flatten().maxOfOrNull { it.id } ?: 10_000L
        return maxOf(maxId + 1, 20_000L)
    }
}
