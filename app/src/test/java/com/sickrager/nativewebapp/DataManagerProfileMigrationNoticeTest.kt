package com.sickrager.nativewebapp

import android.content.Context
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.util.App
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hermetischer Test zum einmaligen Bestandsdaten-Hinweis der Profil-Migration
 * (refs #246): Der Hinweis wird über das Flag profileMigrationNoticeShown in
 * den GENERAL_INFO-SharedPreferences gesteuert und muss einen App-Neustart
 * überdauern, damit er Bestandsinstallationen genau einmal erreicht.
 */
@RunWith(RobolectricTestRunner::class)
class DataManagerProfileMigrationNoticeTest {

    /** Direkter Zugriff auf die persistierten GENERAL_INFO-SharedPreferences. */
    private fun generalInfoPrefs() = App.getAppContext()!!
        .getSharedPreferences("com.sickrager.nativewebapp.GENERAL_INFO", Context.MODE_PRIVATE)

    /** Default: Der Hinweis wurde noch nicht gezeigt (Schlüssel liegt nicht in GENERAL_INFO). */
    @Test
    fun noticeFlagDefaultsToFalseAndWritesNoKey() {
        // Robolectric erzeugt je Testmethode eine frische Application, der
        // GENERAL_INFO-Speicher enthält den Schlüssel also noch nicht.
        val dm = DataManager.getInstance()
        assertFalse(dm.profileMigrationNoticeShown)
        assertFalse(generalInfoPrefs().contains(DataManager.PROFILE_MIGRATION_NOTICE_SHOWN))
    }

    /** Setzen des Flags landet persistiert in GENERAL_INFO (Simulation des Neustarts). */
    @Test
    fun noticeFlagPersistsInGeneralInfoAcrossRestart() {
        val dm = DataManager.getInstance()
        dm.profileMigrationNoticeShown = true
        assertTrue(dm.profileMigrationNoticeShown)
        // Simulation des App-Neustarts: Das Flag muss im persistierten
        // GENERAL_INFO-Schlüsselspeicher liegen, nicht nur im Singleton-Zustand.
        assertTrue(generalInfoPrefs().getBoolean(DataManager.PROFILE_MIGRATION_NOTICE_SHOWN, false))
    }

    @Test
    fun noticeIsRequiredOnlyForExistingAppsAndOnlyOnce() {
        assertTrue(MainActivity.shouldShowProfileMigrationNotice(false, 1))
        assertFalse(MainActivity.shouldShowProfileMigrationNotice(true, 1))
        assertFalse(MainActivity.shouldShowProfileMigrationNotice(false, 0))
    }

    @Test
    fun freshInstallationIsMarkedWithoutShowingNotice() {
        assertTrue(MainActivity.shouldMarkProfileMigrationNoticeShown(false, 0))
        assertFalse(MainActivity.shouldMarkProfileMigrationNoticeShown(false, 1))
        assertFalse(MainActivity.shouldMarkProfileMigrationNoticeShown(true, 0))
    }
}
