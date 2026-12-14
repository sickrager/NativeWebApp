package com.sickrager.nativewebapp.util

import android.app.Activity
import com.sickrager.nativewebapp.model.DataManager
import android.content.Intent
import com.sickrager.nativewebapp.BuildConfig
import com.sickrager.nativewebapp.activities.NewsActivity

object EntryPointUtils {
    @JvmStatic
    fun entryPointReached(a: Activity) {
        if (kotlin.math.abs(DataManager.getInstance().lastShownUpdate - BuildConfig.VERSION_CODE) > 50 ) {
            a.startActivity(Intent(a, NewsActivity::class.java))
        }
        DataManager.getInstance().loadAppData()
    }
}