package com.sickrager.nativewebapp.util

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.android.material.color.DynamicColors

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)

        context = applicationContext
        if (!WorkManager.isInitialized()) {
            WorkManager.initialize(this, Configuration.Builder().build())
        }
    }

    companion object {
        // We are using app context which is never deleted during runtime, so this is not a leak per se.
        // https://stackoverflow.com/questions/2002288/static-way-to-get-context-in-android
        @SuppressLint("StaticFieldLeak")
        private var context: Context? = null

        @JvmStatic
        fun getAppContext(): Context? = context
    }
}
