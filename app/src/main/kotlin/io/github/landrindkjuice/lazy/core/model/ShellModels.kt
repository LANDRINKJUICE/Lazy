package io.github.landrindkjuice.lazy.core.model

/** 工具调用步骤（折叠行标题直接展示真实命令）。 */
data class ToolStep(
    val id: Long,
    val command: String,
    val cost: String,
    val output: List<String>,
    val running: Boolean = false,
)

/** 聊天流条目。 */
sealed interface ChatEntry {
    val id: Long

    data class UserBubble(
        override val id: Long,
        val text: String,
    ) : ChatEntry

    data class AgentTurn(
        override val id: Long,
        val thinking: String = "",
        val tools: List<ToolStep> = emptyList(),
        val reply: String = "",
    ) : ChatEntry
}

data class ProviderFilter(
    val id: String,
    val label: String,
)

data class ModelItem(
    val id: String,
    val providerId: String,
    val displayName: String,
)

data class FileItem(
    val name: String,
    val isFolder: Boolean,
    val subInfo: String,
    val isUp: Boolean = false,
)
