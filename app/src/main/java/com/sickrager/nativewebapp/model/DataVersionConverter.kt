package com.sickrager.nativewebapp.model

object DataVersionConverter {

    @JvmStatic
    fun convertToDataFormat(input: String, map: Map<String, String>): String {
        var result = input
        for (entry in map.entries) {
            result = result.replace(formatAsJsonKey(entry.key), formatAsJsonKey(entry.value))
        }
        return result
    }

    @JvmStatic
    fun getDataFormat(input: String): Int {
        if (input.contains(formatAsJsonKey("allow_js"))) return 1000
        if (input.contains(formatAsJsonKey("isAllowJs"))) return 1300

        return 0
    }

    private fun formatAsJsonKey(key: String): String {
        return "\"" + key + "\":"
    }

    @JvmStatic
    fun getLegacyTo1300Map(): Map<String, String> {
        val map = HashMap<String, String>()
        map["base_url"] = "baseUrl"
        map["override_global_settings"] = "isOverrideGlobalSettings"
        map["open_url_external"] = "isOpenUrlExternal"
        map["allow_cookies"] = "isAllowCookies"
        map["allow_third_p_cookies"] = "isAllowThirdPartyCookies"
        map["restore_page"] = "isRestorePage"
        map["allow_js"] = "isAllowJs"
        map["active_entry"] = "isActiveEntry"
        map["request_desktop"] = "isRequestDesktop"
        map["clear_cache"] = "isClearCache"
        map["use_adblock"] = "isUseAdblock"
        map["send_savedata_request"] = "isSendSavedataRequest"
        map["block_images"] = "isBlockImages"
        map["allow_http"] = "isAllowHttp"
        map["allow_location_access"] = "isAllowLocationAccess"
        map["user_agent"] = "userAgent"
        map["use_custom_user_agent"] = "isUseCustomUserAgent"
        map["autoreload"] = "isAutoreload"
        map["time_autoreload"] = "timeAutoreload"
        map["force_dark_mode"] = "isForceDarkMode"
        map["use_timespan_dark_mode"] = "isUseTimespanDarkMode"
        map["timespan_dark_mode_begin"] = "timespanDarkModeBegin"
        map["timespan_dark_mode_end"] = "timespanDarkModeEnd"
        map["ignore_ssl_errors"] = "isIgnoreSslErrors"
        map["show_expert_settings"] = "isShowExpertSettings"
        map["safe_browsing"] = "isSafeBrowsing"
        map["block_third_party_requests"] = "isBlockThirdPartyRequests"
        map["container_id"] = "containerId"
        map["use_container"] = "isUseContainer"
        map["drm_allowed"] = "isDrmAllowed"
        map["show_fullscreen"] = "isShowFullscreen"
        map["keep_awake"] = "isKeepAwake"
        map["camera_permission"] = "isCameraPermission"
        map["microphone_permission"] = "isMicrophonePermission"
        return map
    }
}
