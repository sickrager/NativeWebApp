package com.sickrager.nativewebapp.model

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import android.util.Base64InputStream
import android.util.Base64OutputStream
import android.view.Gravity
import android.widget.Toast
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.model.deserializer.GlobalSettingsDeserializer
import com.sickrager.nativewebapp.model.deserializer.WebAppDeserializer
import com.sickrager.nativewebapp.util.App
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DiagnosticLog
import com.sickrager.nativewebapp.util.InvalidChecksumException
import com.sickrager.nativewebapp.util.ShortcutIconUtils
import com.sickrager.nativewebapp.util.Utility
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.text.Collator
import java.util.TreeMap

class DataManager private constructor() {

    var eulaData: Boolean
        get() = generalInfo.getBoolean(EULA_ACCEPTED, false)
        set(newValue) {
            generalInfo.edit().putBoolean(EULA_ACCEPTED, newValue).apply()
        }

    var hasAdblockCrashed: Boolean
        get() = generalInfo.getBoolean(ADBLOCK_CRASH, false)
        set(newValue) {
            generalInfo.edit().putBoolean(ADBLOCK_CRASH, newValue).apply()
        }

    var lastShownUpdate: Int
        get() = generalInfo.getInt(LAST_SHOWN_UPDATE, 0)
        set(newValue) {
            generalInfo.edit().putInt(LAST_SHOWN_UPDATE, newValue).apply()
        }

    var lastBackupExportTime: Long
        get() = generalInfo.getLong(LAST_BACKUP_EXPORT, 0L)
        set(newValue) {
            generalInfo.edit().putLong(LAST_BACKUP_EXPORT, newValue).apply()
        }

    var lastBackupReminderShown: Long
        get() = generalInfo.getLong(LAST_BACKUP_REMINDER_SHOWN, 0L)
        set(newValue) {
            generalInfo.edit().putLong(LAST_BACKUP_REMINDER_SHOWN, newValue).apply()
        }

    private var _settings = GlobalSettings()
    var settings: GlobalSettings
        get() = _settings
        set(value) {
            _settings = value
            saveGlobalSettings()
        }

    private var _websites = ArrayList<WebApp>()
    private var appdata: SharedPreferences? = null

    val websites: ArrayList<WebApp>
        get() = _websites

    val incrementedID: Int
        get() = _websites.size

    val incrementedOrder: Int
        get() = activeWebsitesCount + 1

    private val generalInfo: SharedPreferences
        get() {
            Utility.Assert(App.getAppContext() != null, "App.getAppContext() null before saving sharedpref")
            return App.getAppContext()!!.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE)
        }

    fun saveWebAppData() {
        Utility.Assert(App.getAppContext() != null, "App.getAppContext() null before saving sharedpref")

        appdata = App.getAppContext()!!.getSharedPreferences(SHARED_PREF_KEY, Context.MODE_PRIVATE)
        val editor = appdata!!.edit()
        val json = Gson().toJson(_websites)
        editor.putString(shared_pref_webappdata, json)
        SandboxManager.getInstance()?.let { editor.putInt(shared_pref_next_container, it.nextContainer) }
        editor.apply()
        DiagnosticLog.i("DataManager", "saveWebAppData: " + _websites.size + " websites (" + activeWebsitesCount + " active)")
    }

    fun loadAppData() {
        Utility.Assert(App.getAppContext() != null, "App.getAppContext() null before loading sharedpref")

        appdata = App.getAppContext()!!.getSharedPreferences(SHARED_PREF_KEY, Context.MODE_PRIVATE)
        // Webapp data
        if (appdata!!.contains(shared_pref_webappdata)) {
            val gsonBuilder = GsonBuilder()
            gsonBuilder.registerTypeAdapter(WebApp::class.java, WebAppDeserializer())
            val gson = gsonBuilder.create()
            val json = appdata!!.getString(shared_pref_webappdata, "")
            val oldDataFormat = DataVersionConverter.getDataFormat(json!!)
            val currentDataFormattedJson = checkDataFormat(oldDataFormat, json)
            val type = object : TypeToken<ArrayList<WebApp>>() {}.type
            val newWebsites: ArrayList<WebApp> = gson.fromJson(currentDataFormattedJson, type) ?: ArrayList()
            checkIfWebAppIdsCollide(_websites, newWebsites)
            _websites = newWebsites
            // Backfill the creation timestamp for web apps created before v1.9.0
            // (resolves #147): Gson leaves it at 0, so use the migration date.
            val migrationDate = System.currentTimeMillis()
            for (webapp in _websites) {
                if (webapp.creationTimestamp == 0L) webapp.creationTimestamp = migrationDate
            }
            if (oldDataFormat != DataVersionConverter.getDataFormat(currentDataFormattedJson)) saveWebAppData()
        }
        DiagnosticLog.i("DataManager", "loadAppData: " + _websites.size + " websites (" + activeWebsitesCount + " active)")

        SandboxManager.getInstance()?.let { it.nextContainer = appdata!!.getInt(shared_pref_next_container, 0) }

        if (appdata!!.getBoolean(shared_pref_global_settings_json, false)) {
            loadGlobalSettingsLegacy()
        }
        // Global settings
        if (appdata!!.contains(shared_pref_globalsettings)) {
            val gsonBuilder = GsonBuilder()
            gsonBuilder.registerTypeAdapter(WebApp::class.java, WebAppDeserializer())
            gsonBuilder.registerTypeAdapter(GlobalSettings::class.java, GlobalSettingsDeserializer())
            val gson = gsonBuilder.create()
            val json = appdata!!.getString(shared_pref_globalsettings, "")
            val oldDataFormat = DataVersionConverter.getDataFormat(json!!)
            val currentDataFormattedJson = checkDataFormat(oldDataFormat, json)
            _settings = gson.fromJson(currentDataFormattedJson, GlobalSettings::class.java)
            assertGlobalWebappData()
            if (oldDataFormat != DataVersionConverter.getDataFormat(currentDataFormattedJson)) saveGlobalSettings()
        }
    }

    fun loadGlobalSettingsLegacy() {
        settings.isClearCache = appdata!!.getBoolean(shared_pref_glob_cache, false)
        settings.setClearCookies(appdata!!.getBoolean(shared_pref_glob_cookie, false))
        settings.isTwoFingerMultitouch = appdata!!.getBoolean(shared_pref_glob_2fmultitouch, true)
        settings.isMultitouchReload = appdata!!.getBoolean(shared_pref_glob_multitouch_reload, true)
        settings.isThreeFingerMultitouch = appdata!!.getBoolean(shared_pref_glob_3fmultitouch, false)
        settings.isShowProgressbar = appdata!!.getBoolean(shared_pref_glob_progressbar, false)
        settings.themeId = appdata!!.getInt(shared_pref_glob_ui_theme, 0)
    }

    fun saveGlobalSettings() {
        Utility.Assert(App.getAppContext() != null, "App.getAppContext() null before saving appdata to sharedpref")

        appdata = App.getAppContext()!!.getSharedPreferences(SHARED_PREF_KEY, Context.MODE_PRIVATE)
        val editor = appdata!!.edit()

        val json = Gson().toJson(settings)
        editor.putString(shared_pref_globalsettings, json)
        editor.putBoolean(shared_pref_global_settings_json, true)
        editor.apply()
    }

    fun addWebsite(newSite: WebApp) {
        _websites.add(newSite)
        DiagnosticLog.i("DataManager", "addWebsite: id=" + newSite.ID + " url=" + newSite.baseUrl + " order=" + newSite.order)
        saveWebAppData()
    }

    val activeWebsites: ArrayList<WebApp>
        get() {
            val activeWebapps = ArrayList<WebApp>()

            for (webapp in _websites) {
                if (webapp.isActiveEntry) activeWebapps.add(webapp)
            }
            activeWebapps.sortWith(compareBy { it.order })
            return activeWebapps
        }

    // The order of the web app list as displayed in the drawer, honouring the
    // global sorting mode (resolves #147).
    val displayedWebsites: ArrayList<WebApp>
        get() {
            val list = activeWebsites
            when (settings.sortingMode) {
                Const.SORTING_NAME_AZ -> list.sortWith { a, b -> Collator.getInstance().compare(a.title, b.title) }
                Const.SORTING_NAME_ZA -> list.sortWith { a, b -> Collator.getInstance().compare(b.title, a.title) }
                Const.SORTING_NEWEST_FIRST -> list.sortWith(compareByDescending { it.creationTimestamp })
                Const.SORTING_OLDEST_FIRST -> list.sortWith(compareBy { it.creationTimestamp })
            }
            return list
        }

    val activeWebsitesCount: Int
        get() {
            var c = 0
            for (webapp in _websites) {
                if (webapp.isActiveEntry) c += 1
            }
            return c
        }

    fun getWebApp(i: Int): WebApp? {
        return getWebAppIgnoringGlobalOverride(i, false)
    }

    fun getWebAppIgnoringGlobalOverride(i: Int, ignoreOverride: Boolean): WebApp? {
        loadAppData()
        try {
            val webApp = _websites[i]
            if (!webApp.isOverrideGlobalSettings && !ignoreOverride) {
                webApp.copySettings(settings.globalWebApp)
                return webApp
            }
            return _websites[i]
        } catch (e: IndexOutOfBoundsException) {
            val context = App.getAppContext()!!
            val toast = Toast.makeText(context, context.getString(R.string.webapp_not_found), Toast.LENGTH_LONG)
            toast.setGravity(Gravity.TOP, 0, 100)
            toast.show()
        }
        return null
    }

    fun replaceWebApp(webapp: WebApp) {
        val index = webapp.ID
        _websites[index] = webapp
        saveWebAppData()
    }

    private fun checkIfWebAppIdsCollide(oldWebApps: ArrayList<WebApp>, newWebApps: ArrayList<WebApp>) {
        val end = minOf(oldWebApps.size, newWebApps.size)
        val shortcutsToBeRemoved = ArrayList<Int>()

        for (i in 0 until end) {
            if (oldWebApps[i].baseUrl != newWebApps[i].baseUrl) {
                shortcutsToBeRemoved.add(newWebApps[i].ID)
            }
        }

        ShortcutIconUtils.deleteShortcuts(shortcutsToBeRemoved, App.getAppContext()!!)
    }

    fun saveSharedPreferencesToFile(uri: Uri?): Boolean {
        var result = false
        try {
            val fos = App.getAppContext()!!.contentResolver.openOutputStream(uri!!) as FileOutputStream
            val b64os = Base64OutputStream(fos, Base64.DEFAULT)
            ObjectOutputStream(b64os).use { oos ->
                appdata = App.getAppContext()!!.getSharedPreferences(SHARED_PREF_KEY, Context.MODE_PRIVATE)
                val sharedPrefMap = TreeMap<String, Any?>(appdata!!.all)

                oos.writeObject(Utility.sha256Hex(sharedPrefMap.toString()))
                oos.writeObject(sharedPrefMap)

                result = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    @Suppress("UNCHECKED_CAST")
    fun loadSharedPreferencesFromFile(uri: Uri?): Boolean {
        var result = false
        try {
            val fis = App.getAppContext()!!.contentResolver.openInputStream(uri!!) as FileInputStream
            val b64is = Base64InputStream(fis, Base64.DEFAULT)
            ObjectInputStream(b64is).use { ois ->
                val prefEdit = App.getAppContext()!!.getSharedPreferences(SHARED_PREF_KEY, Context.MODE_PRIVATE).edit()
                prefEdit.clear()
                val checksum = ois.readObject() as String
                val sharedPrefMap = ois.readObject() as TreeMap<String, Any?>
                val newChecksum = Utility.sha256Hex(sharedPrefMap.toString())

                if (checksum != newChecksum) throw InvalidChecksumException("Checksums between backup and restored settings do not match.")
                for ((key, v) in sharedPrefMap) {
                    when (v) {
                        is Boolean -> prefEdit.putBoolean(key, v)
                        is Float -> prefEdit.putFloat(key, v)
                        is Int -> prefEdit.putInt(key, v)
                        is Long -> prefEdit.putLong(key, v)
                        is String -> prefEdit.putString(key, v)
                    }
                }
                prefEdit.apply()
                result = true
            }
        } catch (e: InvalidChecksumException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
        }

        return result
    }

    private fun checkDataFormat(dataFormat: Int, jsonInput: String): String {
        return when (dataFormat) {
            LEGACY_DATA_FORMAT -> DataVersionConverter.convertToDataFormat(jsonInput, DataVersionConverter.getLegacyTo1300Map())
            else -> jsonInput // 1300: Current data format => corresponding to app release version
        }
    }

    fun getSuccessor(i: Int): WebApp {
        val invalid = _websites.size
        var neighbor = i
        do {
            neighbor += 1
            if (neighbor == invalid) neighbor = 0
        } while (!_websites[neighbor].isActiveEntry)
        return _websites[neighbor]
    }

    fun getPredecessor(i: Int): WebApp {
        val invalid = -1
        var neighbor = i
        do {
            neighbor -= 1
            if (neighbor == invalid) neighbor = _websites.size - 1
        } while (!_websites[neighbor].isActiveEntry)
        return _websites[neighbor]
    }

    private fun assertGlobalWebappData() {
        val override = settings.globalWebApp.isOverrideGlobalSettings
        val container = settings.globalWebApp.containerId
        if (!override || container != Const.NO_CONTAINER) {
            settings.globalWebApp.isOverrideGlobalSettings = true
            settings.globalWebApp.containerId = Const.NO_CONTAINER
            // The global template never runs in a sandbox; without this, web apps that
            // inherit the global settings would enable the sandbox without a valid container id (resolves #18)
            settings.globalWebApp.isUseContainer = false
            saveGlobalSettings()
        }
    }

    companion object {
        // Corresponds to app release version
        private const val LEGACY_DATA_FORMAT = 1000

        private const val SHARED_PREF_KEY = "WEBSITEDATA"
        private const val GENERAL_INFO = "com.sickrager.nativewebapp.GENERAL_INFO"
        const val EULA_ACCEPTED = "eulaAccepted"

        const val ADBLOCK_CRASH = "adblockCrash"
        const val LAST_SHOWN_UPDATE = "lastShownUpdate"
        const val LAST_BACKUP_EXPORT = "lastBackupExportTime"
        const val LAST_BACKUP_REMINDER_SHOWN = "lastBackupReminderShown"
        const val DATA_FORMAT = "dataFormat"

        private const val SHARED_PREF_LEGACY_KEY = "GLOBALSETTINGS"
        private const val shared_pref_next_container = "NEXT_CONTAINER"

        private const val shared_pref_webappdata = "WEBSITEDATA"
        private const val shared_pref_globalsettings = "GLOBALSETTINGS"

        // Legacy strings to be deleted in future
        private const val shared_pref_glob_cache = "Cache"
        private const val shared_pref_glob_cookie = "Cookies"
        private const val shared_pref_glob_2fmultitouch = "TwoFingerMultiTouch"
        private const val shared_pref_glob_multitouch_reload = "ReloadMultiTouch"
        private const val shared_pref_glob_3fmultitouch = "ThreeFingerMultiTouch"
        private const val shared_pref_glob_progressbar = "LoadProgressBarAlwaysShown"
        private const val shared_pref_glob_ui_theme = "UITheme"
        private const val shared_pref_global_settings_json = "globalSettingsStoredAsJson"

        private val instance = DataManager()

        @JvmStatic
        fun getInstance(): DataManager = instance
    }
}
