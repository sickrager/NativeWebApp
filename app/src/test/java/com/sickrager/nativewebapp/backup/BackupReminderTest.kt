package com.sickrager.nativewebapp.backup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the backup reminder decision logic (refs #262).
 */
class BackupReminderTest {

    private val now = 1000000000000L
    private val day = 24L * 60 * 60 * 1000

    @Test
    fun showsWhenNeverExportedAndNeverReminded() {
        assertTrue(BackupReminder.shouldShow(3, 0L, 0L, now))
    }

    @Test
    fun hidesWithoutWebApps() {
        assertFalse(BackupReminder.shouldShow(0, 0L, 0L, now))
    }

    @Test
    fun hidesWhenBackupIsFresh() {
        assertFalse(BackupReminder.shouldShow(3, now - 10 * day, 0L, now))
    }

    @Test
    fun showsWhenBackupIsOverdue() {
        assertTrue(BackupReminder.shouldShow(3, now - 31 * day, 0L, now))
    }

    @Test
    fun hidesWhenRemindedRecently() {
        assertFalse(BackupReminder.shouldShow(3, now - 60 * day, now - 2 * day, now))
    }

    @Test
    fun showsAgainAfterMinPause() {
        assertTrue(BackupReminder.shouldShow(3, now - 60 * day, now - 8 * day, now))
    }

    @Test
    fun showsExactlyAtIntervalBoundary() {
        assertTrue(BackupReminder.shouldShow(3, now - BackupReminder.DEFAULT_INTERVAL_MS, 0L, now))
    }
}
