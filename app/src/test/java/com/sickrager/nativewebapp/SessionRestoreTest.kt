package com.sickrager.nativewebapp

import android.os.Bundle
import com.sickrager.nativewebapp.util.SessionRestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hermetische Tests der Entscheidungslogik der Sitzungs-Wiederherstellung
 * (resolves #247): Restore ja/nein, Schluessel-Isolation je Web-App und
 * Fallback bei fehlendem oder nicht wiederherstellbarem Zustand.
 */
@RunWith(RobolectricTestRunner::class)
class SessionRestoreTest {

    @Test
    fun roundTripRestoresSavedUrlIncludingFragment() {
        val bundle = Bundle()
        SessionRestore.save(bundle, 7, "https://example.com/article?x=1#section")
        assertEquals(
            "Die gespeicherte URL muss inklusive Fragment zurueckkommen",
            "https://example.com/article?x=1#section",
            SessionRestore.restoreUrl(bundle, 7)
        )
    }

    @Test
    fun missingStateYieldsNull() {
        assertNull("Ohne Instance-State (Kaltstart) muss null geliefert werden", SessionRestore.restoreUrl(null, 7))
        assertNull(SessionRestore.restoreUrl(Bundle(), 7))
    }

    @Test
    fun otherWebAppIdIsIsolated() {
        val bundle = Bundle()
        SessionRestore.save(bundle, 7, "https://example.com")
        assertNull("Der Zustand einer anderen Web-App darf nicht zurueckkommen", SessionRestore.restoreUrl(bundle, 8))
        assertEquals("https://example.com", SessionRestore.restoreUrl(bundle, 7))
    }

    @Test
    fun embeddedErrorPageUrlIsNotRestorable() {
        val errorPage = "https://appassets.androidplatform.net/assets/errorSite/error_de.html?retry=https%3A%2F%2Fexample.com"
        assertFalse(SessionRestore.isRestorable(errorPage))
        val bundle = Bundle()
        SessionRestore.save(bundle, 7, errorPage)
        assertNull("Fehlerseiten-duerfen nicht persistiert werden", SessionRestore.restoreUrl(bundle, 7))
    }

    @Test
    fun aboutBlankIsNotRestorable() {
        assertFalse(SessionRestore.isRestorable("about:blank"))
        val bundle = Bundle()
        SessionRestore.save(bundle, 7, "about:blank")
        assertNull(SessionRestore.restoreUrl(bundle, 7))
    }

    @Test
    fun httpAndFileUrlsAreRestorable() {
        assertTrue(SessionRestore.isRestorable("http://example.com"))
        assertTrue(SessionRestore.isRestorable("file:///storage/emulated/0/doc.html"))
    }
}
