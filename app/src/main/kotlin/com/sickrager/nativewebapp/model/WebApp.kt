package com.sickrager.nativewebapp.model

import android.app.Activity
import android.view.View
import android.widget.*
import androidx.appcompat.widget.SwitchCompat
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.helper.WebViewProfileHelper
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.ShortcutIconUtils
import com.sickrager.nativewebapp.util.Utility
import java.util.*

data class AdblockConfig(val label: String, val value: String)

data class WebApp(var baseUrl: String, val ID: Int) {
    var title: String
    var isActiveEntry = true
    var isOverrideGlobalSettings = true
    // Per-app profile isolation; deliberately independent of the global template (refs #360/#372).
    var isUseIsolatedProfile = true

    var isOpenUrlExternal = false
    var isAllowCookies = true
    var isAllowThirdPartyCookies = false
    var isRestorePage = false
    var isAllowJs = true
    var isRequestDesktop = false
    var isClearCache = false
    var isUseAdblock = false
    var isSendSavedataRequest = false
    var isBlockImages = false
    var isAllowHttp = false
    var isAllowLocationAccess = false
    var userAgent: String? = null
    var isUseCustomUserAgent = false
    var isAutoreload = false
    var timeAutoreload = 0
    var isForceDarkMode = false
    var isUseTimespanDarkMode = false
    var timespanDarkModeBegin: String? = "22:00"
    var timespanDarkModeEnd: String? = "06:00"
    var isIgnoreSslErrors = false
    var isShowExpertSettings = false
    var isSafeBrowsing = true
    var isBlockThirdPartyRequests = false
    var isDrmAllowed = false
    var isShowFullscreen = false
    var isKeepAwake = false
    var isCameraPermission = false
    var isMicrophonePermission = false
    var isEnableZooming = false
    var isBiometricProtection = false
    var isAllowMediaPlaybackInBackground = false
    var order = 0
    var creationTimestamp: Long = System.currentTimeMillis()
    var alwaysUseFallbackContextMenu = false
    var adBlockSettings = mutableListOf<AdblockConfig>()

    init {
        title = baseUrl.replace("http://", "").replace("https://", "").replace("www.", "")
        initDefaultSettings()
    }

    constructor(baseUrl: String, ID: Int, order: Int): this(baseUrl, ID) {
        this.order = order
    }

    constructor(baseUrl: String, ID: Int, adBlockSettings: MutableList<AdblockConfig>): this(baseUrl, ID) {
        this.adBlockSettings = adBlockSettings
    }

    constructor(other: WebApp) : this(other.baseUrl, other.ID) {
        title = other.title
        isOverrideGlobalSettings = other.isOverrideGlobalSettings
        copySettings(other)
        isUseIsolatedProfile = other.isUseIsolatedProfile
    }



    //This part of the copy ctor should be callable independently from actual object construction to copy values of the global web app template
    fun copySettings(other: WebApp) {
        // Isolation is security-relevant and per app, so the global template must not overwrite it.
        isOpenUrlExternal = other.isOpenUrlExternal
        isAllowCookies = other.isAllowCookies
        isAllowThirdPartyCookies = other.isAllowThirdPartyCookies
        isRestorePage = other.isRestorePage
        isAllowJs = other.isAllowJs
        isActiveEntry = other.isActiveEntry
        isRequestDesktop = other.isRequestDesktop
        isClearCache = other.isClearCache
        isUseAdblock = other.isUseAdblock
        isSendSavedataRequest = other.isSendSavedataRequest
        isBlockImages = other.isBlockImages
        isAllowHttp = other.isAllowHttp
        isAllowLocationAccess = other.isAllowLocationAccess
        userAgent = other.userAgent
        isUseCustomUserAgent = other.isUseCustomUserAgent
        isAutoreload = other.isAutoreload
        timeAutoreload = other.timeAutoreload
        isForceDarkMode = other.isForceDarkMode
        isUseTimespanDarkMode = other.isUseTimespanDarkMode
        timespanDarkModeBegin = other.timespanDarkModeBegin
        timespanDarkModeEnd = other.timespanDarkModeEnd
        isIgnoreSslErrors = other.isIgnoreSslErrors
        isShowExpertSettings = other.isShowExpertSettings
        isSafeBrowsing = other.isSafeBrowsing
        isBlockThirdPartyRequests = other.isBlockThirdPartyRequests
        isDrmAllowed = other.isDrmAllowed
        isShowFullscreen = other.isShowFullscreen
        isKeepAwake = other.isKeepAwake
        isCameraPermission = other.isCameraPermission
        isMicrophonePermission = other.isMicrophonePermission
        isEnableZooming = other.isEnableZooming
        isBiometricProtection = other.isBiometricProtection
        isAllowMediaPlaybackInBackground = other.isAllowMediaPlaybackInBackground
        order = other.order
        creationTimestamp = other.creationTimestamp
        alwaysUseFallbackContextMenu = other.alwaysUseFallbackContextMenu
        adBlockSettings = other.adBlockSettings
    }

    private fun initDefaultSettings() {
        if (baseUrl.contains("facebook.com")) {
            userAgent = Const.DESKTOP_USER_AGENT
            isUseCustomUserAgent = true
        }
    }

    /*
        This function is used for settings where the ctor needs to have a different setting because
        we want different behaviour for already existing and newly created Web Apps.
            */
    fun applySettingsForNewWebApp(useIsolatedProfileByDefault: Boolean) {
        isOverrideGlobalSettings = false
        // Apply the global default once at creation, never retroactively via copySettings.
        isUseIsolatedProfile = useIsolatedProfileByDefault
    }

    fun markInactive(activity: Activity) {
        isActiveEntry = false
        ShortcutIconUtils.deleteShortcuts(
            listOf(ID),
            activity
        )
        // The web app is gone, so its profile data (cookies, web storage,
        // cache) is deleted with it (refs #246). ProfileStore is @UiThread;
        // runOnUiThread keeps this call valid for both current UI callers and
        // any worker-thread caller without suppressing ThreadConstraint.
        activity.runOnUiThread {
            WebViewProfileHelper.deleteProfile(this)
        }
    }

    fun onSwitchCookiesChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val switchThirdPCookies = mSwitch.rootView.findViewById<SwitchCompat>(R.id.switch3PCookies)
        if (isChecked) switchThirdPCookies.isEnabled = true else {
            switchThirdPCookies.isEnabled = false
            switchThirdPCookies.isChecked = false
        }
    }

    fun onSwitchJsChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val switchDesktopVersion = mSwitch.rootView.findViewById<SwitchCompat>(R.id.switchDesktopSite)
        val switchAdblock = mSwitch.rootView.findViewById<SwitchCompat>(R.id.switchAdblock)
        if (isChecked) {
            switchDesktopVersion.isEnabled = true
            switchAdblock.isEnabled = true
        } else {
            switchDesktopVersion.isChecked = false
            switchDesktopVersion.isEnabled = false
            switchAdblock.isChecked = false
            switchAdblock.isEnabled = false
        }
    }

    fun onSwitchForceDarkChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val switchLimit = mSwitch.rootView.findViewById<SwitchCompat>(R.id.switchTimeSpanDarkMode)
        val txtBegin = mSwitch.rootView.findViewById<EditText>(R.id.textDarkModeBegin)
        val txtEnd = mSwitch.rootView.findViewById<EditText>(R.id.textDarkModeEnd)
        if (isChecked) {
            switchLimit.isEnabled = true
            txtBegin.isEnabled = true
            txtEnd.isEnabled = true
        } else {
            switchLimit.isChecked = false
            switchLimit.isEnabled = false
            txtBegin.isEnabled = false
            txtEnd.isEnabled = false
        }
    }

    fun onSwitchTimeSpanDarkChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val lblBegin = mSwitch.rootView.findViewById<TextView>(R.id.lblDarkModeBegin)
        val lblEnd = mSwitch.rootView.findViewById<TextView>(R.id.lblDarkModeEnd)
        val txtBegin = mSwitch.rootView.findViewById<EditText>(R.id.textDarkModeBegin)
        val txtEnd = mSwitch.rootView.findViewById<EditText>(R.id.textDarkModeEnd)
        if (isChecked) {
            lblBegin.isEnabled = true
            lblEnd.isEnabled = true
            txtBegin.isEnabled = true
            txtEnd.isEnabled = true
        } else {
            lblBegin.isEnabled = false
            lblEnd.isEnabled = false
            txtBegin.isEnabled = false
            txtEnd.isEnabled = false
        }
    }

    fun onSwitchUserAgentChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val txt = mSwitch.rootView.findViewById<EditText>(R.id.textUserAgent)
        val switchDesktopVersion = mSwitch.rootView.findViewById<SwitchCompat>(R.id.switchDesktopSite)
        if (isChecked) {
            switchDesktopVersion.isChecked = false
            switchDesktopVersion.isEnabled = false
            txt.isEnabled = true
        } else {
            txt.isEnabled = false
            switchDesktopVersion.isEnabled = true
        }
    }

    fun onSwitchAutoreloadChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val text = mSwitch.rootView.findViewById<EditText>(R.id.textReloadInterval)
        val label = mSwitch.rootView.findViewById<TextView>(R.id.labelReloadInterval)
        text.isEnabled = isChecked
        label.isEnabled = isChecked
    }

    fun onSwitchExpertSettingsChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val expertSettings = mSwitch.rootView.findViewById<LinearLayout>(R.id.sectionExpertSettings)
        if (isChecked) expertSettings.visibility = View.VISIBLE else expertSettings.visibility = View.GONE
    }

    fun onSwitchOverrideGlobalSettingsChanged(mSwitch: CompoundButton, isChecked: Boolean) {
        val sectionDetailedWebAppSettings = mSwitch.rootView.findViewById<LinearLayout>(R.id.sectionWebAppDetailSettings)
        Utility.setViewAndChildrenEnabled(sectionDetailedWebAppSettings, isChecked)
    }
}