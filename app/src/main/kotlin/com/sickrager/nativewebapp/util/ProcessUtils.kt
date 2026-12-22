package com.sickrager.nativewebapp.util

import android.app.ActivityManager

object ProcessUtils {
    @JvmStatic
    fun closeAllWebAppsAndProcesses(activityManager: ActivityManager) {
        // Closing all web app tasks is enough with profile-based isolation
        // (refs #246).
        for (task in activityManager.appTasks) {
            val baseIntent = task.taskInfo?.baseIntent ?: continue
            val id = baseIntent.getIntExtra(Const.INTENT_WEBAPPID, -1)
            if (id != -1) task.finishAndRemoveTask()
        }
    }
}