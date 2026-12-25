package io.github.landrindkjuice.lazy

import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.core.model.snapSliderIndex
import io.github.landrindkjuice.lazy.feature.chat.SECTION_EFFORT
import io.github.landrindkjuice.lazy.feature.chat.SECTION_MODEL
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellReducer
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import io.github.landrindkjuice.lazy.navigation.LazyRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellReducerTest {

    @Test
    fun effortWireValuesMatchFullNativeSet() {
        assertEquals(
            listOf("off", "default", "minimal", "low", "medium", "high", "xhigh", "max"),
            ShellUiState.EFFORT_WIRE_VALUES,
        )
        assertEquals("high", ShellReducer.initialState().selectedEffort)
    }

    @Test
    fun effortIndexClampsAndSubAgentTogglesIndependently() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.SelectEffortIndex(-3))
        assertEquals("off", s.selectedEffort)
        s = ShellReducer.reduce(s, ShellEvent.SelectEffortIndex(99))
        assertEquals("max", s.selectedEffort)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSubAgent)
        assertFalse(s.subAgentEnabled)
        assertEquals("max", s.selectedEffort)
    }

    @Test
    fun modelPanelOpensAndAccordionSwitchesSections() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.ToggleModelPanel)
        assertTrue(s.modelPanelOpen)
        assertEquals(SECTION_MODEL, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSection(SECTION_EFFORT))
        assertEquals(SECTION_EFFORT, s.openSection)
        assertTrue(s.modelPanelOpen)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSection(SECTION_EFFORT))
        assertEquals(null, s.openSection)
        assertTrue(s.modelPanelOpen)
    }

    @Test
    fun providerFilterShowsOnlySelectedProviderModels() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.SelectProvider("openai"))
        assertTrue(s.visibleModels.isNotEmpty())
        assertTrue(s.visibleModels.all { it.providerId == "openai" })

        s = ShellReducer.reduce(s, ShellEvent.ChangeModelQuery("mini"))
        assertEquals(listOf("GPT-5 mini"), s.visibleModels.map { it.displayName })

        s = ShellReducer.reduce(s, ShellEvent.SelectProvider("anthropic"))
        assertTrue(s.visibleModels.isEmpty(), "搜索关键字未命中 anthropic 时列表应为空而非越界")

        s = ShellReducer.reduce(s, ShellEvent.ChangeModelQuery(""))
        assertTrue(s.visibleModels.all { it.providerId == "anthropic" })

        s = ShellReducer.reduce(s, ShellEvent.SelectModel("claude-opus-4-5"))
        assertEquals("Claude Opus 4.5", s.currentModelName)
    }

    @Test
    fun sendMessageAddsOnlyNonBlankToCurrentSession() {
        var s = ShellReducer.initialState()
        val before = s.currentEntries.size
        s = ShellReducer.reduce(s, ShellEvent.SendMessage("   "))
        assertEquals(before, s.currentEntries.size)

        s = ShellReducer.reduce(s, ShellEvent.SendMessage("帮我整理一下"))
        assertEquals(before + 1, s.currentEntries.size)
        val last = s.currentEntries.last()
        assertTrue(last is ChatEntry.UserBubble && last.text == "帮我整理一下")
    }

    @Test
    fun newSessionProducesEmptyStateForPetAndSwitchBackRestoresMessages() {
        var s = ShellReducer.initialState()
        val originalSession = s.currentSession
        assertTrue(s.currentEntries.isNotEmpty())

        s = ShellReducer.reduce(s, ShellEvent.ToggleDrawer)
        assertTrue(s.drawerOpen)
        s = ShellReducer.reduce(s, ShellEvent.NewSession)
        assertFalse(s.drawerOpen)
        assertEquals("新会话", s.currentSession)
        assertTrue(s.currentEntries.isEmpty(), "新会话必须为空以展示像素宠物")

        s = ShellReducer.reduce(s, ShellEvent.SendMessage("第一条消息"))
        assertEquals(1, s.currentEntries.size)

        s = ShellReducer.reduce(s, ShellEvent.SelectSession(originalSession))
        assertEquals(originalSession, s.currentSession)
        assertTrue(s.currentEntries.size > 1, "切回原会话历史仍在")
    }

    @Test
    fun toolAndThinkingCollapseTogglesIndependently() {
        var s = ShellReducer.initialState()
        assertTrue(s.expandedTools.isEmpty(), "工具详情默认必须全部折叠")
        val defaultExpandedTool = 9202L
        s = ShellReducer.reduce(s, ShellEvent.ToggleTool(defaultExpandedTool))
        assertTrue(defaultExpandedTool in s.expandedTools)
        s = ShellReducer.reduce(s, ShellEvent.ToggleTool(defaultExpandedTool))
        assertFalse(defaultExpandedTool in s.expandedTools)
        s = ShellReducer.reduce(s, ShellEvent.ToggleThinking(9020L))
        assertTrue(9020L in s.expandedThinking)
    }

    @Test
    fun dualPaneSendToModelMovesSelectionIntoChatAttachments() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.OpenFiles)
        assertEquals(LazyRoute.Files, s.route)

        s = ShellReducer.reduce(s, ShellEvent.FocusPane(ShellUiState.SIDE_RIGHT))
        assertEquals(ShellUiState.RIGHT_ROOT_PATH, s.currentPath)

        val leftKey = ShellReducer.fileKey(ShellUiState.SIDE_LEFT, "report.csv")
        val rightKey = ShellReducer.fileKey(ShellUiState.SIDE_RIGHT, "report.csv")
        // 右栏当前假列表无 report.csv? 若有也不冲突，测试直接用右栏 dedupe.py 验证左右 key 隔离
        val dedupeKey = ShellReducer.fileKey(ShellUiState.SIDE_RIGHT, "dedupe.py")
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(leftKey))
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(dedupeKey))
        assertEquals(setOf(leftKey, dedupeKey), s.selectedFileKeys)

        s = ShellReducer.reduce(s, ShellEvent.SendSelectedFilesToChat)
        assertEquals(LazyRoute.Chat, s.route)
        assertTrue(s.selectedFileKeys.isEmpty())
        assertEquals(listOf("report.csv", "dedupe.py").sorted(), s.attachments.sorted())

        s = ShellReducer.reduce(s, ShellEvent.RemoveAttachment("report.csv"))
        assertEquals(listOf("dedupe.py"), s.attachments)
        assertTrue(leftKey != rightKey)
    }

    @Test
    fun backClosesTransientLayersInPriorityOrderBeforeNavigating() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.OpenFiles)
        s = ShellReducer.reduce(s, ShellEvent.ToggleModelPanel)
        assertTrue(s.modelPanelOpen && s.route == LazyRoute.Files)

        s = ShellReducer.reduce(s, ShellEvent.Back)
        assertFalse(s.modelPanelOpen)
        assertEquals(LazyRoute.Files, s.route)

        s = ShellReducer.reduce(s, ShellEvent.Back)
        assertEquals(LazyRoute.Chat, s.route)
    }

    @Test
    fun sliderSnapIndexUsesUniformGridAlignedWithStepCenters() {
        assertEquals(0, snapSliderIndex(-50f, 240f, 8))
        assertEquals(7, snapSliderIndex(500f, 240f, 8))
        assertEquals(0, snapSliderIndex(0f, 240f, 8))
        assertEquals(3, snapSliderIndex(119f, 240f, 8))
        assertEquals(4, snapSliderIndex(120f, 240f, 8))
        assertEquals(7, snapSliderIndex(240f, 240f, 8))
        assertEquals(0, snapSliderIndex(10f, 0f, 8))
        assertEquals(0, snapSliderIndex(10f, 100f, 1))

        // 每个档位中心吸附回自身，保证滑块与下方等分刻度格中心对齐
        for (k in 0 until 8) {
            val x = io.github.landrindkjuice.lazy.core.model.stepCenterFraction(k, 8) * 240f
            assertEquals(k, snapSliderIndex(x, 240f, 8))
        }
    }

    @Test
    fun addAttachmentDeduplicatesAndCloseTransientClearsOverlays() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("photo.png"))
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("photo.png"))
        assertEquals(listOf("photo.png"), s.attachments)
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("  "))
        assertEquals(listOf("photo.png"), s.attachments)

        s = ShellReducer.reduce(s, ShellEvent.ToggleDrawer)
        assertTrue(s.drawerOpen)
        s = ShellReducer.reduce(s, ShellEvent.CloseTransient)
        assertEquals(0, s.overlayCount)
        assertEquals(null, s.openSection)
    }

    @Test
    fun secondNewSessionAfterTypingStillProducesEmptyPetScreen() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.NewSession)
        val firstTitle = s.currentSession
        s = ShellReducer.reduce(s, ShellEvent.SendMessage("在新会话里说了一句话"))
        assertEquals(1, s.currentEntries.size)

        s = ShellReducer.reduce(s, ShellEvent.NewSession)
        assertTrue(s.currentSession != firstTitle, "再次新会话必须生成不同标题的新空会话")
        assertTrue(s.currentEntries.isEmpty(), "再次新会话必须是空会话触发宠物页")
    }

    @Test
    fun closePopupsDoesNotCloseModelPanelAndCopyAcrossPanesWorks() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.ToggleModelPanel)
        s = ShellReducer.reduce(s, ShellEvent.ClosePopups)
        assertTrue(s.modelPanelOpen, "关闭 Popup 不应误关 Column 内嵌的模型面板")

        s = ShellReducer.reduce(s, ShellEvent.OpenFiles)
        val key = ShellReducer.fileKey(ShellUiState.SIDE_LEFT, "report.csv")
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(key))
        val before = s.rightFiles.count { it.name == "report.csv" }
        s = ShellReducer.reduce(s, ShellEvent.CopySelectedToOtherSide)
        assertEquals(before + 1, s.rightFiles.count { it.name == "report.csv" })
        assertTrue(s.selectedFileKeys.isEmpty())
    }
}
