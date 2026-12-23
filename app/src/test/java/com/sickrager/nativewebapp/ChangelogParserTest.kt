package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.ChangelogParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Hermetic regression tests for both changelog bullet prefixes (refs #381). */
class ChangelogParserTest {

    @Test
    fun starBulletIsParsed() {
        assertEquals("Älterer Eintrag", ChangelogParser.bulletText("* Älterer Eintrag"))
    }

    @Test
    fun hyphenBulletIsParsed() {
        assertEquals("Neuer Eintrag", ChangelogParser.bulletText("- Neuer Eintrag"))
    }

    @Test
    fun nonBulletLinesAreIgnored() {
        assertNull(ChangelogParser.bulletText("## Version 1.17.2"))
        assertNull(ChangelogParser.bulletText("**Deutsch**"))
        assertNull(ChangelogParser.bulletText("Normaler Text"))
        assertNull(ChangelogParser.bulletText(""))
        assertNull(ChangelogParser.bulletText("*"))
        assertNull(ChangelogParser.bulletText("-"))
    }
}
