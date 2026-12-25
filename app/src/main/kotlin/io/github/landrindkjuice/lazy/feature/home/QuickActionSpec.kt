package io.github.landrindkjuice.lazy.feature.home

import io.github.landrindkjuice.lazy.R

enum class QuickActionKind {
    PANEL,
    TOGGLE,
    COMMAND,
}

data class QuickActionSpec(
    val id: String,
    val label: String,
    val iconRes: Int,
    val kind: QuickActionKind,
)

/**
 * 万物可接快捷项目录：后续设置功能只需向 QuickActionCatalog 注册新的 QuickActionSpec。
 */
object QuickActionCatalog {
    val all: List<QuickActionSpec> = listOf(
        QuickActionSpec("files", "文件", R.drawable.ic_lz_folder, QuickActionKind.COMMAND),
        QuickActionSpec("model", "模型", R.drawable.ic_lz_sparkles, QuickActionKind.PANEL),
        QuickActionSpec("voice", "语音", R.drawable.ic_lz_mic, QuickActionKind.TOGGLE),
        QuickActionSpec("term", "终端", R.drawable.ic_lz_terminal, QuickActionKind.COMMAND),
        QuickActionSpec("appearance", "外观", R.drawable.ic_lz_palette, QuickActionKind.COMMAND),
    )

    val defaultIds: List<String> = listOf("files", "model", "voice")

    private val idSet: Set<String> by lazy { all.map { it.id }.toSet() }

    fun byId(id: String): QuickActionSpec? = all.firstOrNull { it.id == id }

    fun isKnown(id: String): Boolean = id in idSet
}

/**
 * 纯逻辑迁移函数：不依赖 Android 类，供 JVM 单测覆盖全部边界。
 */
fun moveQuickIds(ids: List<String>, from: Int, to: Int): List<String> {
    if (from !in ids.indices || to !in ids.indices || from == to) return ids
    return ids.toMutableList().apply { add(to, removeAt(from)) }
}

fun toggleQuickId(ids: List<String>, id: String): List<String> {
    if (!QuickActionCatalog.isKnown(id)) return ids
    return if (id in ids) ids.filterNot { it == id } else ids + id
}

/**
 * 本地持久化顺序恢复：
 * - saved 为 null（首次安装）：返回默认三颗；
 * - saved 为空串（用户手动删空）：尊重用户空快捷栏，返回空列表；
 * - 其余情况：过滤未知 id、去重并保持用户顺序。
 */
fun resolveQuickIds(
    saved: String?,
    defaultIds: List<String> = QuickActionCatalog.defaultIds,
): List<String> {
    if (saved == null) return defaultIds.filter { QuickActionCatalog.isKnown(it) }
    return saved.split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() && QuickActionCatalog.isKnown(it) }
        .distinct()
}

fun encodeQuickIds(ids: List<String>): String = ids.joinToString(",")
