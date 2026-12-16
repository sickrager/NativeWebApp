package com.sickrager.nativewebapp.util

import java.util.Locale

/**
 * Supported in-app UI languages for the per-app locale switch (refs #223).
 * Keep in sync with the values-* resource folders and the news suffixes in LocaleUtils.
 */
object LanguageUtils {

    val SUPPORTED_LANGUAGE_TAGS: List<String> = listOf(
        "en", "de", "es", "pt-BR", "hu", "sl", "hr", "sk", "cs", "it", "fr", "uk"
    )

    /**
     * Display name of a language tag in its own language, e.g. "Deutsch" for "de",
     * so each list entry is readable for speakers of that language.
     */
    fun displayName(tag: String): String {
        val locale = Locale.forLanguageTag(tag)
        return locale.getDisplayName(locale)
    }
}
