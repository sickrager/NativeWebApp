package com.sickrager.nativewebapp.util

import android.app.ActivityManager
import android.os.Process

object ProcessUtils {
    @JvmStatic
    fun closeAllWebAppsAndProcesses(activityManager: ActivityManager) {
        for (task in activityManager.appTasks) {
            val baseIntent = task.taskInfo?.baseIntent ?: continue
            val id = baseIntent.getIntExtra(Const.INTENT_WEBAPPID, -1)
            if (id != -1) task.finishAndRemoveTask()
        }
        activityManager.runningAppProcesses?.forEach { processInfo ->
            if (processInfo.processName.contains("web_sandbox")) {
                Process.killProcess(processInfo.pid)
            }
        }
    }


    fun killWebSandbox(id: Int, activityManager: ActivityManager) {
        activityManager.runningAppProcesses?.forEach { processInfo ->
            if (processInfo.processName.contains("web_sandbox_$id")) {
                Process.killProcess(processInfo.pid)
            }
        }
    }
}