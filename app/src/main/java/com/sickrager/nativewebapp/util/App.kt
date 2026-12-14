package com.sickrager.nativewebapp.util

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.work.Configuration
import androidx.work.WorkManager
import android.util.Log
import com.google.android.material.color.DynamicColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)

        context = applicationContext
        if (!WorkManager.isInitialized()) {
            WorkManager.initialize(this, Configuration.Builder().build())
        }
        installCrashLogHandler()
    }

    /**
     * Persists every uncaught exception to "crash_log.txt" in the app's private
     * files directory so it can be shared from the About screen without adb
     * (diagnostics for #155). The previous default handler still runs afterwards,
     * so the system crash dialog remains unchanged.
     */
    private fun installCrashLogHandler() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val file = File(filesDir, CRASH_LOG_FILE)
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                file.appendText("$timestamp FATAL EXCEPTION in thread ${thread.name}\n")
                file.appendText(Log.getStackTraceString(throwable))
                file.appendText("\n\n")
                // Keep the log bounded to roughly the last crashes.
                if (file.length() > MAX_CRASH_LOG_BYTES) {
                    val content = file.readText()
                    file.writeText(content.takeLast(MAX_CRASH_LOG_BYTES.toInt()))
                }
            } catch (ignored: Exception) {
                // Logging must never break the crash handling itself.
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        const val CRASH_LOG_FILE = "crash_log.txt"
        const val MAX_CRASH_LOG_BYTES = 64 * 1024L

        // We are using app context which is never deleted during runtime, so this is not a leak per se.
        // https://stackoverflow.com/questions/2002288/static-way-to-get-context-in-android
        @SuppressLint("StaticFieldLeak")
        private var context: Context? = null

        @JvmStatic
        fun getAppContext(): Context? = context
    }
}
