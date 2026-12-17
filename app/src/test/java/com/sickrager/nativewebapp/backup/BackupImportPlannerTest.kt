package com.sickrager.nativewebapp.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the import planning of the encrypted full backup
 * (refs #273). Collision strategy (user decision 18.12.2026): web apps whose
 * base URL already exists are always imported as a new copy with a numbered
 * title suffix.
 */
class BackupImportPlannerTest {

    private fun candidate(url: String, title: String, order: Int = 0) = ImportCandidate(url, title, order)

    @Test
    fun newBaseUrlKeepsOriginalTitle() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = setOf("https://existing.org"),
            existingTitles = setOf("Existing"),
            incoming = listOf(candidate("https://new.org", "New"))
        )
        assertEquals("New", plan[0].finalTitle)
        assertFalse(plan[0].isCollision)
    }

    @Test
    fun collisionCreatesCopyWithSuffix() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = setOf("https://example.org"),
            existingTitles = setOf("Example"),
            incoming = listOf(candidate("https://example.org", "Example"))
        )
        assertTrue(plan[0].isCollision)
        assertEquals("Example (2)", plan[0].finalTitle)
    }

    @Test
    fun suffixSkipsAlreadyUsedNumbers() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = setOf("https://example.org"),
            existingTitles = setOf("Example", "Example (2)"),
            incoming = listOf(candidate("https://example.org", "Example"))
        )
        assertEquals("Example (3)", plan[0].finalTitle)
    }

    @Test
    fun duplicateUrlsInsideBackupGetDistinctSuffixes() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = setOf("https://example.org"),
            existingTitles = setOf("Example"),
            incoming = listOf(candidate("https://example.org", "Example"), candidate("https://example.org", "Example"))
        )
        assertEquals("Example (2)", plan[0].finalTitle)
        assertEquals("Example (3)", plan[1].finalTitle)
        assertTrue(plan[0].isCollision)
        assertTrue(plan[1].isCollision)
    }

    @Test
    fun sameTitleDifferentUrlIsNotACollision() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = setOf("https://one.org"),
            existingTitles = setOf("Example"),
            incoming = listOf(candidate("https://two.org", "Example"))
        )
        assertFalse(plan[0].isCollision)
        assertEquals("Example", plan[0].finalTitle)
    }

    @Test
    fun orderOfIncomingListIsPreserved() {
        val plan = BackupImportPlanner.plan(
            existingBaseUrls = emptySet(),
            existingTitles = emptySet(),
            incoming = listOf(candidate("https://a.org", "A", 7), candidate("https://b.org", "B", 3))
        )
        assertEquals(listOf("A", "B"), plan.map { it.finalTitle })
        assertEquals(listOf(7, 3), plan.map { it.candidate.order })
    }
}
