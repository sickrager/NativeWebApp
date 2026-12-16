package com.sickrager.nativewebapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import com.sickrager.nativewebapp.activities.ToolbarBaseActivity
import com.sickrager.nativewebapp.databinding.ActivityWebappSettingsHostBinding
import com.sickrager.nativewebapp.fragments.webappsettings.WebAppSettingsFragment
import com.sickrager.nativewebapp.util.Const

/**
 * Thin host for WebAppSettingsFragment (two-pane stage 1, refs #260).
 * All screen logic lives in the fragment; this activity keeps the historical
 * intent contract (INTENT_WEBAPPID extra) so every existing launch site
 * (WebAppListFragment swipe, SettingsActivity global web app) works
 * unchanged. The fragment is later reused as the detail pane of the
 * two-pane main screen on large screens.
 */
class WebAppSettingsActivity :
    ToolbarBaseActivity<ActivityWebappSettingsHostBinding>(),
    WebAppSettingsFragment.Host {

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityWebappSettingsHostBinding {
        return ActivityWebappSettingsHostBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webappID = intent.getIntExtra(Const.INTENT_WEBAPPID, -1)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.webapp_settings_container, WebAppSettingsFragment.newInstance(webappID))
                .commit()
        }
    }

    override fun updateToolbarTitle(title: String) {
        setToolbarTitle(title)
    }

    override fun finishAndRelaunchMain() {
        val i = Intent(this, MainActivity::class.java)
        i.putExtra(Const.INTENT_WEBAPP_CHANGED, true)
        finish()
        startActivity(i)
    }

    override fun finishHost() {
        finish()
    }
}
