package com.sickrager.nativewebapp

import android.app.Activity
import com.sickrager.nativewebapp.fragments.webapplist.WebAppListAdapter
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Robolectric

/**
 * Reproduktionstest fuer #190: Der Plus-Button oeffnet zwar das Eingabeformular,
 * aber nach OK erscheint die Web-App weder sofort noch nach App-Neustart.
 *
 * Die Tests bilden den kompletten Add-Pfad aus
 * MainActivity.buildAddWebsiteDialog() nach:
 *  1. WebApp anlegen (inkl. Protokoll-Praefix-Logik des Dialogs),
 *  2. applySettingsForNewWebApp(globalDefault),
 *  3. DataManager.addWebsite() (speichert in die Shared Preferences),
 *  4. Adapter-Update (sofortige Anzeige) bzw.
 *  5. loadAppData() (Anzeige nach App-Neustart).
 *
 * Hinweis: Reine Diagnose-Tests, keine Produktionsaenderung (refs #190).
 *
 * Da der DataManager ein JVM-Singleton ist und Robolectric die Application
 * pro Test neu erzeugt, werden die Tests gegen den Zustand vor dem Add
 * getestet (Delta- und Mitglieds-Assertions statt absoluter Groessen).
 */
@RunWith(RobolectricTestRunner::class)
class DataManagerAddWebAppTest {

    /** Legt eine WebApp exakt so an wie der OK-Handler des Add-Dialogs. */
    private fun addWebAppLikeDialog(url: String): String {
        val urlWithProtocol =
            if (url.startsWith("https://") || url.startsWith("http://")) url else "https://" + url
        val data = DataManager.getInstance()
        val newSite = WebApp(
            urlWithProtocol,
            data.incrementedID,
            data.incrementedOrder
        )
        newSite.applySettingsForNewWebApp(data.settings.globalWebApp.isUseIsolatedProfile)
        data.addWebsite(newSite)
        return urlWithProtocol
    }

    /**
     * Szenario "OK gedrueckt": Die Web-App muss sofort in DataManager.websites
     * und in der aktiven Liste (displayedWebsites) auftauchen.
     */
    @Test
    fun addWebsiteIsImmediatelyVisibleInDataAndActiveList() {
        val url = "https://addtest-immediate.example"
        val dm = DataManager.getInstance()
        val activeBefore = dm.activeWebsitesCount

        addWebAppLikeDialog(url)

        assertEquals(activeBefore + 1, dm.activeWebsitesCount)
        assertTrue(dm.websites.any { it.baseUrl == url })
        assertTrue(dm.displayedWebsites.any { it.baseUrl == url })
    }

    /**
     * Szenario "App-Neustart": addWebsite speichert persistiert; loadAppData
     * (onResume des Neustarts) muss die Web-App wiederherstellen.
     */
    @Test
    fun addWebsiteSurvivesSaveAndReload() {
        val url = "addtest-reload.example"
        val dm = DataManager.getInstance()

        addWebAppLikeDialog(url)
        dm.saveWebAppData()

        dm.loadAppData()
        assertTrue(
            "Die neu hinzugefuegte Web-App muss nach loadAppData noch vorhanden sein",
            dm.websites.any { it.baseUrl == "https://" + url }
        )
        assertTrue(dm.activeWebsites.any { it.baseUrl == "https://" + url })
        assertEquals(
            "Die geladene Web-App muss als aktiver Eintrag gezaehlt werden",
            dm.activeWebsites.count { it.baseUrl == "https://" + url },
            1
        )
    }

    /**
     * Szenario "Listenanzeige": WebAppListAdapter.updateWebAppList() (der Pfad,
     * den der OK-Handler ueber WebAppListFragment.updateWebAppList() triggert)
     * muss den neuen Eintrag in dataSet uebernehmen.
     */
    @Test
    fun adapterUpdateReflectsNewlyAddedWebApp() {
        val activity = Robolectric.buildActivity(Activity::class.java).get()
        val adapter = WebAppListAdapter(DataManager.getInstance().displayedWebsites, activity)
        val countBefore = adapter.itemCount

        addWebAppLikeDialog("https://addtest-adapter.example")
        adapter.updateWebAppList()

        assertEquals(countBefore + 1, adapter.itemCount)
        assertTrue(adapter.dataSet.any { it.baseUrl == "https://addtest-adapter.example" })
    }

    @Test
    fun addWebsiteUsesDisabledGlobalDefaultWithoutChangingExistingApps() {
        val dm = DataManager.getInstance()
        val previousDefault = dm.settings.globalWebApp.isUseIsolatedProfile
        val existing = WebApp("https://addtest-existing.example", dm.incrementedID, dm.incrementedOrder)
        existing.isUseIsolatedProfile = true
        dm.addWebsite(existing)
        try {
            dm.settings.globalWebApp.isUseIsolatedProfile = false
            dm.saveGlobalSettings()
            val newUrl = "https://addtest-global-default.example"

            addWebAppLikeDialog(newUrl)

            assertFalse(dm.websites.first { it.baseUrl == newUrl }.isUseIsolatedProfile)
            assertTrue(dm.websites.first { it.baseUrl == existing.baseUrl }.isUseIsolatedProfile)
        } finally {
            dm.settings.globalWebApp.isUseIsolatedProfile = previousDefault
            dm.saveGlobalSettings()
        }
    }
}
