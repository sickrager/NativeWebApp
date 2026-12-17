package com.sickrager.nativewebapp.backup

/**
 * One web app from the backup file, reduced to the fields the import planning
 * needs (refs #273). IDs from the file are never reused: imported apps always
 * become NEW entries with fresh IDs assigned by the caller.
 */
data class ImportCandidate(val baseUrl: String, val title: String, val order: Int)

data class PlannedImport(
    val candidate: ImportCandidate,
    val finalTitle: String,
    val isCollision: Boolean
)

/**
 * Import planning for the encrypted full backup (refs #273).
 *
 * Collision strategy (user decision 18.12.2026): a backup web app whose base
 * URL already exists as an active entry is ALWAYS imported as a new copy; the
 * copy keeps the original base URL and receives a numbered title suffix
 * ("Title (2)", "Title (3)", ...). Non-colliding apps keep their title.
 */
object BackupImportPlanner {

    fun plan(
        existingBaseUrls: Set<String>,
        existingTitles: Set<String>,
        incoming: List<ImportCandidate>
    ): List<PlannedImport> {
        val usedTitles = HashSet(existingTitles)
        val result = ArrayList<PlannedImport>(incoming.size)
        for (candidate in incoming) {
            val collision = existingBaseUrls.contains(candidate.baseUrl)
            var title = candidate.title
            if (collision) {
                var suffix = 2
                title = candidate.title + " (" + suffix + ")"
                while (usedTitles.contains(title)) {
                    suffix += 1
                    title = candidate.title + " (" + suffix + ")"
                }
            }
            usedTitles.add(title)
            result.add(PlannedImport(candidate, title, collision))
        }
        return result
    }
}
