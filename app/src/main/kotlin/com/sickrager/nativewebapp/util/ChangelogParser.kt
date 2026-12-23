package com.sickrager.nativewebapp.util

/**
 * Extracts Markdown bullet text used by the in-app changelog (refs #381).
 * Both prefix styles occur in the localized changelog files.
 */
object ChangelogParser {

    fun bulletText(line: String): String? = when {
        line.startsWith("* ") -> line.removePrefix("* ")
        line.startsWith("- ") -> line.removePrefix("- ")
        else -> null
    }
}
