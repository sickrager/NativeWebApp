package com.sickrager.nativewebapp.util

import android.content.Context
import android.content.Intent
import com.sickrager.nativewebapp.WebViewActivity
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.model.WebApp
import java.lang.NullPointerException

object WebViewLauncher {
    @JvmStatic
    fun startWebView(webapp: WebApp, c: Context) {
        try {
            c.startActivity(createWebViewIntent(webapp, c))
        } catch (e: NullPointerException) {
            NotificationUtils.showInfoSnackbar(
                c as AppCompatActivity,
                c.getString(R.string.webview_activity_launch_failed),
                Snackbar.LENGTH_LONG
            )
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun createWebViewIntent(webapp: WebApp, c: Context?): Intent? {
        // Since the profile migration every web app runs in the single
        // WebViewActivity (refs #246); the former per-container sandbox
        // activities and their process rebirth are gone.
        val intent = Intent(c, WebViewActivity::class.java)
        if (webapp.isBiometricProtection) intent.flags = Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
        intent.putExtra(Const.INTENT_WEBAPPID, webapp.ID)
        intent.data = Uri.parse(webapp.baseUrl + webapp.ID)
        intent.action = Intent.ACTION_VIEW
        return intent
    }
}