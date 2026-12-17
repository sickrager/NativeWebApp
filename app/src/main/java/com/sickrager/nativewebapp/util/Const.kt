package com.sickrager.nativewebapp.util

import com.sickrager.nativewebapp.model.AdblockConfig

object Const {
    const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:137.0) Gecko/20100101 Firefox/137.0"

    const val INTENT_WEBAPPID = "webappID"
    const val INTENT_BACKUP_RESTORED = "backup_restored"
    const val INTENT_WEBAPP_CHANGED = "webapp_changed"
    const val INTENT_REFRESH_NEW_THEME = "theme_changed"

    const val NO_CONTAINER = -1

    const val PERMISSION_RC_LOCATION = 123
    const val PERMISSION_CAMERA = 100
    const val PERMISSION_AUDIO = 101

    const val CODE_OPEN_FILE = 512
    const val CODE_WRITE_FILE = 4096
    const val CODE_OPEN_BACKUP = 8192
    const val CODE_WRITE_BACKUP = 16384

    const val FAVICON_MIN_WIDTH = 96

    // Sorting modes for the web app list (issue #147)
    const val SORTING_MANUAL = 0
    const val SORTING_NAME_AZ = 1
    const val SORTING_NAME_ZA = 2
    const val SORTING_NEWEST_FIRST = 3
    const val SORTING_OLDEST_FIRST = 4

    @JvmStatic
    fun getDefaultAdBlockConfig(): ArrayList<AdblockConfig> {
        val list = ArrayList<AdblockConfig>()
        list.add(AdblockConfig("Fanboy Ultimate List", "https://fanboy.co.nz/r/fanboy-ultimate.txt"))
        return list
    }
}
