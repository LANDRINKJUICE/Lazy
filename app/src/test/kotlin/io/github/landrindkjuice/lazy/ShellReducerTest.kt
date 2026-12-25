package io.github.landrindkjuice.lazy

import io.github.landrindkjuice.lazy.core.model.ChatEntry
import io.github.landrindkjuice.lazy.feature.chat.SECTION_EFFORT
import io.github.landrindkjuice.lazy.feature.chat.SECTION_MODEL
import io.github.landrindkjuice.lazy.feature.chat.ShellEvent
import io.github.landrindkjuice.lazy.feature.chat.ShellReducer
import io.github.landrindkjuice.lazy.feature.chat.ShellUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellReducerTest {

    @Test
    fun effortWireValuesMatchFullNativeSet() {
        assertEquals(listOf("off", "default", "minimal", "low", "medium", "high", "xhigh", "max"), ShellUiState.EFFORT_WIRE_VALUES)
        assertEquals("high", ShellReducer.initialState().selectedEffort)
    }

    @Test
    fun effortIndexClampsAndSubAgentSetsExplicitValue() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.SelectEffortIndex(-3))
        assertEquals("off", s.selectedEffort)
        s = ShellReducer.reduce(s, ShellEvent.SelectEffortIndex(99))
        assertEquals("max", s.selectedEffort)
        s = ShellReducer.reduce(s, ShellEvent.SetSubAgent(false))
        assertFalse(s.subAgentEnabled)
        s = ShellReducer.reduce(s, ShellEvent.SetSubAgent(false))
        assertFalse(s.subAgentEnabled)
        assertEquals("max", s.selectedEffort)
    }

    @Test
    fun toggleSectionOpensAndClosesSectionsIdempotently() {
        var s = ShellReducer.initialState()
        assertEquals(null, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSection(SECTION_MODEL))
        assertEquals(SECTION_MODEL, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSection(SECTION_MODEL))
        assertEquals(null, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.ToggleSection(SECTION_EFFORT))
        assertEquals(SECTION_EFFORT, s.openSection)
    }

    @Test
    fun explicitSectionExpandedIsIdempotentAndSingleOpen() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.SetSectionExpanded(SECTION_MODEL, true))
        s = ShellReducer.reduce(s, ShellEvent.SetSectionExpanded(SECTION_MODEL, true))
        assertEquals(SECTION_MODEL, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.SetSectionExpanded(SECTION_EFFORT, true))
        assertEquals(SECTION_EFFORT, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.SetSectionExpanded(SECTION_EFFORT, false))
        assertEquals(null, s.openSection)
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
        assertTrue(s.visibleModels.isEmpty())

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
    fun newSessionProducesUniqueEmptySessionAndPreservesOld() {
        var s = ShellReducer.initialState()
        val originalSession = s.currentSession
        s = ShellReducer.reduce(s, ShellEvent.NewSession)
        val firstTitle = s.currentSession
        assertEquals("新会话", firstTitle)
        assertTrue(s.currentEntries.isEmpty())

        s = ShellReducer.reduce(s, ShellEvent.SendMessage("第一条消息"))
        assertEquals(1, s.currentEntries.size)

        s = ShellReducer.reduce(s, ShellEvent.NewSession)
        assertTrue(s.currentSession != firstTitle)
        assertTrue(s.currentEntries.isEmpty())

        s = ShellReducer.reduce(s, ShellEvent.SelectSession(originalSession))
        assertTrue(s.currentEntries.size > 1)
    }

    @Test
    fun toolAndThinkingTargetExpansionAreIdempotent() {
        var s = ShellReducer.initialState()
        assertTrue(s.expandedTools.isEmpty())
        s = ShellReducer.reduce(s, ShellEvent.SetToolExpanded(9101L, true))
        s = ShellReducer.reduce(s, ShellEvent.SetToolExpanded(9101L, true))
        assertTrue(9101L in s.expandedTools)
        s = ShellReducer.reduce(s, ShellEvent.SetToolExpanded(9101L, false))
        assertFalse(9101L in s.expandedTools)

        s = ShellReducer.reduce(s, ShellEvent.SetThinkingExpanded(9020L, true))
        assertTrue(9020L in s.expandedThinking)
        s = ShellReducer.reduce(s, ShellEvent.SetThinkingExpanded(9020L, false))
        assertFalse(9020L in s.expandedThinking)
    }

    @Test
    fun dualPaneSelectionKeysAndSendSelectedFilesAreIsolatedAndDeduplicated() {
        var s = ShellReducer.initialState()
        val leftKey = ShellReducer.fileKey(ShellUiState.SIDE_LEFT, "report.csv")
        val rightKey = ShellReducer.fileKey(ShellUiState.SIDE_RIGHT, "report.csv")
        assertTrue(leftKey != rightKey)

        val dedupeKey = ShellReducer.fileKey(ShellUiState.SIDE_RIGHT, "dedupe.py")
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(leftKey))
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(dedupeKey))
        assertEquals(setOf(leftKey, dedupeKey), s.selectedFileKeys)

        s = ShellReducer.reduce(s, ShellEvent.SendSelectedFilesToChat)
        assertTrue(s.selectedFileKeys.isEmpty())
        assertEquals(listOf("report.csv", "dedupe.py").sorted(), s.attachments.sorted())

        s = ShellReducer.reduce(s, ShellEvent.RemoveAttachment("report.csv"))
        assertEquals(listOf("dedupe.py"), s.attachments)
    }

    @Test
    fun copyAcrossPanesDeduplicatesAndClearsSelection() {
        var s = ShellReducer.initialState()
        val key = ShellReducer.fileKey(ShellUiState.SIDE_LEFT, "report.csv")
        s = ShellReducer.reduce(s, ShellEvent.ToggleFile(key))
        s = ShellReducer.reduce(s, ShellEvent.CopySelectedToOtherSide)
        assertEquals(1, s.rightFiles.count { it.name == "report.csv" })
        assertTrue(s.selectedFileKeys.isEmpty())
    }

    @Test
    fun addAttachmentTrimsAndDeduplicates() {
        var s = ShellReducer.initialState()
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("  photo_a.jpg  "))
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("photo_a.jpg"))
        s = ShellReducer.reduce(s, ShellEvent.AddAttachment("   "))
        assertEquals(listOf("photo_a.jpg"), s.attachments)
    }

    @Test
    fun modelPanelOpenFlagIsIdempotentAndDoesNotChangeSection() {
        var s = ShellReducer.initialState()
        assertFalse(s.modelPanelOpen)
        s = ShellReducer.reduce(s, ShellEvent.SetModelPanelOpen(true))
        assertTrue(s.modelPanelOpen)
        assertEquals(null, s.openSection)
        s = ShellReducer.reduce(s, ShellEvent.SetModelPanelOpen(false))
        s = ShellReducer.reduce(s, ShellEvent.SetModelPanelOpen(false))
        assertFalse(s.modelPanelOpen)
    }
}
