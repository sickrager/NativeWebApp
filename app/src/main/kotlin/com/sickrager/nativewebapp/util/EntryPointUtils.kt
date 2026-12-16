package com.sickrager.nativewebapp.util

import android.app.Activity
import com.sickrager.nativewebapp.model.DataManager
import android.content.Intent
import com.sickrager.nativewebapp.BuildConfig
import com.sickrager.nativewebapp.activities.NewsActivity

object EntryPointUtils {
    @JvmStatic
    fun entryPointReached(a: Activity) {
        // Show the news dialog once per version: sequential versionCodes differ by
        // 1 per release, so the historical abs(...) > 50 threshold never fired (refs #235).
        if (DataManager.getInstance().lastShownUpdate != BuildConfig.VERSION_CODE) {
            a.startActivity(Intent(a, NewsActivity::class.java))
        }
        DataManager.getInstance().loadAppData()
    }
}