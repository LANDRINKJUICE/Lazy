package io.github.landrindkjuice.lazy

import io.github.landrindkjuice.lazy.feature.home.QuickActionCatalog
import io.github.landrindkjuice.lazy.feature.home.encodeQuickIds
import io.github.landrindkjuice.lazy.feature.home.moveQuickIds
import io.github.landrindkjuice.lazy.feature.home.resolveQuickIds
import io.github.landrindkjuice.lazy.feature.home.toggleQuickId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickActionSpecTest {

    @Test
    fun `first launch defaults to three built-in pills`() {
        assertEquals(
            "First launch should return files, model and voice pills",
            listOf("files", "model", "voice"),
            resolveQuickIds(null),
        )
    }

    @Test
    fun `user emptied quick bar stays empty instead of resetting defaults`() {
        assertEquals(
            "When the user removes every pill the bar must stay empty",
            emptyList<String>(),
            resolveQuickIds(""),
        )
    }

    @Test
    fun `saved order filters unknown ids and deduplicates while keeping user order`() {
        assertEquals(
            "Persisted order should drop unknown ids, deduplicate and preserve user order",
            listOf("voice", "term", "model"),
            resolveQuickIds("voice,term,model,unknown_id,voice"),
        )
    }

    @Test
    fun `moveQuickIds moves forward and backward and ignores invalid indices`() {
        val start = listOf("files", "model", "voice", "term")
        assertEquals(
            "Moving index 0 to index 2 should place item at position 3",
            listOf("model", "voice", "files", "term"),
            moveQuickIds(start, 0, 2),
        )
        assertEquals(
            "Moving index 3 to index 1 should place item at position 2",
            listOf("files", "term", "model", "voice"),
            moveQuickIds(start, 3, 1),
        )
        assertEquals("Out-of-range from index should return unchanged list", start, moveQuickIds(start, -1, 2))
        assertEquals("Out-of-range to index should return unchanged list", start, moveQuickIds(start, 0, 4))
    }

    @Test
    fun `toggleQuickId adds new item at end and removes existing item preserving relative order`() {
        val base = listOf("files", "model", "voice")
        assertEquals("New pill should be appended at the end", listOf("files", "model", "voice", "term"), toggleQuickId(base, "term"))
        assertEquals("Removing a pill should preserve order of remaining pills", listOf("files", "voice"), toggleQuickId(base, "model"))
        assertEquals("Unknown id must not be added to quick bar", base, toggleQuickId(base, "not_registered"))
        assertEquals("encodeQuickIds and resolveQuickIds round-trip should match", base, resolveQuickIds(encodeQuickIds(base)))
    }

    @Test
    fun `catalog ids are unique and defaults are all registered`() {
        val allIds = QuickActionCatalog.all.map { it.id }
        assertEquals("Quick action catalog ids must be globally unique", allIds.size, allIds.toSet().size)
        assertFalse("Default quick id list must not be empty", QuickActionCatalog.defaultIds.isEmpty())
        assertTrue(
            "Every default quick id must exist in catalog",
            QuickActionCatalog.defaultIds.all { it in allIds },
        )
    }
}
