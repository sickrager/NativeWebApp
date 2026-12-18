package com.sickrager.nativewebapp.util

import android.app.ActivityManager

object ProcessUtils {
    @JvmStatic
    fun closeAllWebAppsAndProcesses(activityManager: ActivityManager) {
        // The sandbox helper processes are gone since the profile migration
        // (refs #246); closing all web app tasks is enough.
        for (task in activityManager.appTasks) {
            val baseIntent = task.taskInfo?.baseIntent ?: continue
            val id = baseIntent.getIntExtra(Const.INTENT_WEBAPPID, -1)
            if (id != -1) task.finishAndRemoveTask()
        }
    }
}