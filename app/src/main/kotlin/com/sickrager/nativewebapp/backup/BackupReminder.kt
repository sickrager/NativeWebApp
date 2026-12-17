package com.sickrager.nativewebapp.backup

/**
 * Pure decision logic for the backup reminder (refs #262): dezent, no
 * automatic upload, only points to the encrypted full backup (refs #273).
 * The reminder appears when there is something worth backing up, the last
 * export is older than the reminder interval, and the user has not been
 * reminded within the minimum pause between reminders.
 */
object BackupReminder {

    /** Default reminder interval: 30 days after the last full backup export. */
    const val DEFAULT_INTERVAL_MS: Long = 30L * 24 * 60 * 60 * 1000

    /** Minimum pause between two reminders so the dialog stays dezent. */
    const val MIN_PAUSE_MS: Long = 7L * 24 * 60 * 60 * 1000

    fun shouldShow(
        activeWebApps: Int,
        lastBackupExportTime: Long,
        lastReminderShownTime: Long,
        now: Long,
        reminderIntervalMs: Long = DEFAULT_INTERVAL_MS,
        minPauseMs: Long = MIN_PAUSE_MS
    ): Boolean {
        if (activeWebApps <= 0) return false
        if (lastBackupExportTime > 0 && now - lastBackupExportTime < reminderIntervalMs) return false
        if (now - lastReminderShownTime < minPauseMs) return false
        return true
    }
}
