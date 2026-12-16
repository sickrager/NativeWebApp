package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.LanguageUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Hermetic tests for the in-app language switch tag list (refs #223).
 */
class LanguageUtilsTest {

    @Test
    fun supportedTagsAreValidBcp47AndUnique() {
        val tags = LanguageUtils.SUPPORTED_LANGUAGE_TAGS
        assertEquals(12L, tags.size.toLong())
        assertEquals(tags.size, tags.toSet().size)
        for (tag in tags) {
            assertEquals("Tag nicht BCP-47-normalisiert: $tag", tag, Locale.forLanguageTag(tag).toLanguageTag())
        }
    }

    @Test
    fun displayNamesAreNonEmptyAndInOwnLanguage() {
        for (tag in LanguageUtils.SUPPORTED_LANGUAGE_TAGS) {
            val name = LanguageUtils.displayName(tag)
            assertTrue("Leerer Anzeigename fuer Tag: $tag", name.isNotBlank())
        }
        assertEquals("Deutsch", LanguageUtils.displayName("de"))
    }
}
