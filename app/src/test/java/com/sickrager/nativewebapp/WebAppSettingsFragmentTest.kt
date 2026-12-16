package com.sickrager.nativewebapp

import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.sickrager.nativewebapp.fragments.webappsettings.WebAppSettingsFragment
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * Hermetic tests for the WebAppSettingsFragment extraction (two-pane stage 1,
 * refs #260). The settings screen must survive the move from the activity into
 * a hosted fragment: launch via the unchanged intent contract, correct toolbar
 * title for regular and global web apps, global screen element visibility.
 */
@RunWith(RobolectricTestRunner::class)
class WebAppSettingsFragmentTest {

    /**
     * Seeds the user agent preset cache so UserAgentPresetStore.refreshIfStale
     * returns early and the test never touches the network.
     */
    private fun seedUserAgentPresetCache() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("user_agent_presets", Activity.MODE_PRIVATE)
        prefs.edit()
            .putString("presets_json", "[]")
            .putLong("updated_at", System.currentTimeMillis())
            .apply()
    }

    private fun addWebApp(url: String): Int {
        val dm = DataManager.getInstance()
        val site = WebApp(url, dm.incrementedID, dm.incrementedOrder)
        site.applySettingsForNewWebApp()
        dm.addWebsite(site)
        return site.ID
    }

    @Test
    fun regularWebAppLaunchesFragmentWithStandardTitle() {
        seedUserAgentPresetCache()
        val id = addWebApp("https://fragment-test-regular.example")
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, WebAppSettingsActivity::class.java)
            .putExtra(Const.INTENT_WEBAPPID, id)
        val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
        val activity = controller.setup().get()

        val fragment = activity.supportFragmentManager.findFragmentById(R.id.webapp_settings_container)
        assertNotNull(fragment)
        assertTrue(fragment is WebAppSettingsFragment)
        assertEquals(activity.getString(R.string.web_app_settings), activity.supportActionBar?.title)
        // Regular web app: the shortcut button is visible
        assertEquals(View.VISIBLE, activity.findViewById<View>(R.id.btnRecreateShortcut).visibility)
    }

    @Test
    fun globalWebAppLaunchesFragmentWithGlobalTitleAndHiddenElements() {
        seedUserAgentPresetCache()
        val id = DataManager.getInstance().settings.globalWebApp.ID
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, WebAppSettingsActivity::class.java)
            .putExtra(Const.INTENT_WEBAPPID, id)
        val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
        val activity = controller.setup().get()

        val fragment = activity.supportFragmentManager.findFragmentById(R.id.webapp_settings_container)
        assertTrue(fragment is WebAppSettingsFragment)
        assertEquals(activity.getString(R.string.global_web_app_settings), activity.supportActionBar?.title)
        // Global web app: shortcut and sandbox sections are hidden
        assertEquals(View.GONE, activity.findViewById<View>(R.id.btnRecreateShortcut).visibility)
        assertEquals(View.GONE, activity.findViewById<View>(R.id.sectionSandbox).visibility)
    }
}
