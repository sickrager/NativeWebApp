package com.sickrager.nativewebapp

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.CompoundButton
import android.widget.TextView
import com.sickrager.nativewebapp.fragments.webappsettings.WebAppSettingsFragment
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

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
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("user_agent_presets", Activity.MODE_PRIVATE)
        prefs.edit()
            .putString("presets_json", "[]")
            .putLong("updated_at", System.currentTimeMillis())
            .apply()
    }

    private fun addWebApp(url: String): Int {
        val dm = DataManager.getInstance()
        val site = WebApp(url, dm.incrementedID, dm.incrementedOrder)
        site.applySettingsForNewWebApp(true)
        dm.addWebsite(site)
        return site.ID
    }

    @Test
    fun regularWebAppLaunchesFragmentWithStandardTitle() {
        seedUserAgentPresetCache()
        val id = addWebApp("https://fragment-test-regular.example")
        val context = RuntimeEnvironment.getApplication()
        val intent = Intent(context, WebAppSettingsActivity::class.java)
            .putExtra(Const.INTENT_WEBAPPID, id)
        val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
        val activity = controller.setup().get()

        val fragment = activity.supportFragmentManager.findFragmentById(R.id.webapp_settings_container)
        assertNotNull(fragment)
        assertTrue(fragment is WebAppSettingsFragment)
        assertEquals(activity.getString(R.string.web_app_settings), activity.supportActionBar?.title)
        // Regular web app: the shortcut button and per-app isolation controls are visible
        assertEquals(View.VISIBLE, activity.findViewById<View>(R.id.btnRecreateShortcut).visibility)
        val isolationSwitch = activity.findViewById<CompoundButton>(R.id.switchIsolatedProfile)
        assertEquals(View.VISIBLE, isolationSwitch.visibility)
        assertEquals(View.VISIBLE, activity.findViewById<View>(R.id.textIsolatedProfileHint).visibility)
        assertTrue(isolationSwitch.isChecked)
    }

    @Test
    fun globalWebAppLaunchesFragmentWithGlobalTitleAndVisibleIsolationDefault() {
        seedUserAgentPresetCache()
        val data = DataManager.getInstance()
        val previousDefault = data.settings.globalWebApp.isUseIsolatedProfile
        data.settings.globalWebApp.isUseIsolatedProfile = true
        data.saveGlobalSettings()
        try {
            val intent = Intent(RuntimeEnvironment.getApplication(), WebAppSettingsActivity::class.java)
                .putExtra(Const.INTENT_WEBAPPID, data.settings.globalWebApp.ID)
            val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
            val activity = controller.setup().get()

            val fragment = activity.supportFragmentManager.findFragmentById(R.id.webapp_settings_container)
            assertTrue(fragment is WebAppSettingsFragment)
            assertEquals(activity.getString(R.string.global_web_app_settings), activity.supportActionBar?.title)
            assertEquals(View.GONE, activity.findViewById<View>(R.id.btnRecreateShortcut).visibility)
            val isolationSwitch = activity.findViewById<CompoundButton>(R.id.switchIsolatedProfile)
            val hint = activity.findViewById<TextView>(R.id.textIsolatedProfileHint)
            assertEquals(View.VISIBLE, isolationSwitch.visibility)
            assertEquals(View.VISIBLE, hint.visibility)
            assertTrue(isolationSwitch.isChecked)
            assertEquals(activity.getString(R.string.sandbox_global_default), isolationSwitch.text)
            assertEquals(activity.getString(R.string.sandbox_global_default_hint), hint.text)
        } finally {
            data.settings.globalWebApp.isUseIsolatedProfile = previousDefault
            data.saveGlobalSettings()
        }
    }

    @Test
    fun regularWebAppShowsDisabledIsolationState() {
        seedUserAgentPresetCache()
        val id = addWebApp("https://fragment-test-isolation-disabled.example")
        val data = DataManager.getInstance()
        data.websites[id].isUseIsolatedProfile = false
        data.saveWebAppData()
        val context = RuntimeEnvironment.getApplication()
        val intent = Intent(context, WebAppSettingsActivity::class.java)
            .putExtra(Const.INTENT_WEBAPPID, id)
        val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
        val activity = controller.setup().get()

        val isolationSwitch = activity.findViewById<CompoundButton>(R.id.switchIsolatedProfile)
        assertFalse(isolationSwitch.isChecked)
    }

    @Test
    fun globalWebAppShowsDisabledIsolationDefault() {
        seedUserAgentPresetCache()
        val data = DataManager.getInstance()
        val previousDefault = data.settings.globalWebApp.isUseIsolatedProfile
        data.settings.globalWebApp.isUseIsolatedProfile = false
        data.saveGlobalSettings()
        try {
            val intent = Intent(RuntimeEnvironment.getApplication(), WebAppSettingsActivity::class.java)
                .putExtra(Const.INTENT_WEBAPPID, data.settings.globalWebApp.ID)
            val controller = Robolectric.buildActivity(WebAppSettingsActivity::class.java, intent)
            val activity = controller.setup().get()

            val isolationSwitch = activity.findViewById<CompoundButton>(R.id.switchIsolatedProfile)
            assertEquals(View.VISIBLE, isolationSwitch.visibility)
            assertFalse(isolationSwitch.isChecked)
            assertEquals(activity.getString(R.string.sandbox_global_default), isolationSwitch.text)
        } finally {
            data.settings.globalWebApp.isUseIsolatedProfile = previousDefault
            data.saveGlobalSettings()
        }
    }
}
