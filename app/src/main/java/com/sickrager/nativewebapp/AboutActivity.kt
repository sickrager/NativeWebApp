package com.sickrager.nativewebapp

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import com.sickrager.nativewebapp.databinding.ActivityToolbarBaseBinding
import android.widget.Toast
import com.sickrager.nativewebapp.activities.ChangelogActivity
import com.sickrager.nativewebapp.util.App
import com.sickrager.nativewebapp.util.DiagnosticLog
import com.sickrager.nativewebapp.util.LocaleUtils
import com.sickrager.nativewebapp.util.UpdateCheckUtils
import com.sickrager.nativewebapp.util.ColorUtils.getColorResFromThemeAttr
import java.io.File
import com.sickrager.nativewebapp.activities.LibsComposeActivity
import mehdi.sakout.aboutpage.AboutPage
import mehdi.sakout.aboutpage.Element
import java.time.Year

class AboutActivity : AppCompatActivity() {

    /** Latest release detected by the update check (refs #248); shown on the About page. */
    private var newerVersion: String? = null
    private lateinit var baseBinding: ActivityToolbarBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        baseBinding = ActivityToolbarBaseBinding.inflate(layoutInflater)
        setContentView(baseBinding.root)

        baseBinding.activityContent.addView(generateAboutPageView())
        maybeCheckForUpdate()

        val toolbar = baseBinding.toolbar.topAppBar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.app_info)

        onBackPressedDispatcher.addCallback(this) {
            finish()
        }

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

    }

    private fun generateAboutPageView(): View {
        val page = AboutPage(this).apply {
            setDescription(getString(R.string.about_description, Year.now().value.toString()))
            setImage(R.drawable.nativewebapp_foreground)
            addItem(Element().setTitle(getString(R.string.about_version, BuildConfig.VERSION_NAME)))
            addItem(showChangelog())
            addItem(addGitHubCustom("sickrager", "GitHub"))
            addItem(addReleasesElement())
            if (newerVersion != null) addItem(addUpdateAvailableElement())
            // Link to the privacy policy in the app language (refs #237);
            // the base file covers English.
            val privacySuffix = if (LocaleUtils.fileEnding == "en") "" else "." + LocaleUtils.fileEnding
            addWebsite(
                "https://github.com/sickrager/NativeWebApp/blob/dev/privacy_policy" + privacySuffix + ".md",
                getString(
                    R.string.privacy_policy
                )
            )
            addGroup(getString(R.string.eula_title))
            addItem(showEULA())
            addGroup(getString(R.string.license))
            addItem(showLicense())
            addItem(showOpenSourcelibs())
            addItem(showCrashLog())
            addItem(showDiagnosticLogToggle())
            addItem(showSendDiagnosticLog())
        }

        return page.create()

    }

    private fun addGitHubCustom(id: String, title: String): Element {
        val gitHubElement = Element()
        gitHubElement.setTitle(title)
        gitHubElement.setIconDrawable(R.drawable.about_icon_github)
        gitHubElement.setIconTint(
            getColorResFromThemeAttr(
                this, com.google.android.material.R.attr.colorOnSurface, R.color.about_github_color
            )
        )
        gitHubElement.setIconNightTint(R.color.about_item_dark_text_color)
        gitHubElement.setValue(id)

        val intent = Intent()
        intent.setAction(Intent.ACTION_VIEW)
        intent.addCategory(Intent.CATEGORY_BROWSABLE)
        intent.setData(Uri.parse(String.format("https://github.com/%s", id)))

        gitHubElement.setIntent(intent)

        return gitHubElement
    }

    private fun addReleasesElement(): Element {
        val element = Element()
        element.setTitle(getString(R.string.about_apk_download))
        element.setOnClickListener {
            val i = Intent(Intent.ACTION_VIEW)
            i.setData(Uri.parse("https://github.com/sickrager/NativeWebApp/releases"))
            startActivity(i)
        }
        return element
    }

    fun showEULA(): Element {
        val license = Element()
        license.setTitle(getString(R.string.eula_content))
        return license
    }

    fun showLicense(): Element {
        val license = Element()

        license.setTitle(getString(R.string.gnu_license))
        license.setOnClickListener {
            val url = "https://www.gnu.org/licenses/gpl-3.0.txt"
            val i = Intent(Intent.ACTION_VIEW)
            i.setData(Uri.parse(url))
            startActivity(i)
        }
        return license
    }

    fun showCrashLog(): Element {
        val crashLog = Element()
        crashLog.setTitle(getString(R.string.send_crash_log))
        crashLog.setOnClickListener {
            val logFile = File(filesDir, App.CRASH_LOG_FILE)
            val log = if (logFile.exists()) logFile.readText().trim() else ""
            if (log.isEmpty()) {
                Toast.makeText(this, getString(R.string.crash_log_empty), Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(Intent.EXTRA_SUBJECT, "NativeWebApp crash log")
                intent.putExtra(Intent.EXTRA_TEXT, log)
                startActivity(Intent.createChooser(intent, getString(R.string.send_crash_log)))
            }
        }
        return crashLog
    }

    /** Toggles the optional diagnostic log on the About page (refs #196). */
    private fun showDiagnosticLogToggle(): Element {
        val element = Element()
        element.setTitle(diagnosticLogToggleTitle())
        element.setOnClickListener {
            DiagnosticLog.setEnabled(this, !DiagnosticLog.isEnabled(this))
            val title = diagnosticLogToggleTitle()
            element.setTitle(title)
            Toast.makeText(this, title, Toast.LENGTH_SHORT).show()
        }
        return element
    }

    private fun diagnosticLogToggleTitle(): String =
        getString(if (DiagnosticLog.isEnabled(this)) R.string.diagnostic_log_on else R.string.diagnostic_log_off)

    /** Shares the diagnostic log like the crash log (refs #196). */
    private fun showSendDiagnosticLog(): Element {
        val element = Element()
        element.setTitle(getString(R.string.send_diagnostic_log))
        element.setOnClickListener {
            val logFile = DiagnosticLog.logFile(this)
            val log = if (logFile.exists()) logFile.readText().trim() else ""
            if (log.isEmpty()) {
                Toast.makeText(this, getString(R.string.diagnostic_log_empty), Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(Intent.EXTRA_SUBJECT, "NativeWebApp diagnostic log")
                intent.putExtra(Intent.EXTRA_TEXT, log)
                startActivity(Intent.createChooser(intent, getString(R.string.send_diagnostic_log)))
            }
        }
        return element
    }

    /**
     * Discreet update check (refs #248): at most once per day, a single GET
     * request to the public GitHub releases endpoint. If a newer version
     * exists, the About page is rebuilt with a hint entry; all failure and
     * offline cases stay silent.
     */
    private fun maybeCheckForUpdate() {
        if (!UpdateCheckUtils.shouldCheck(this)) return
        UpdateCheckUtils.checkForUpdateAsync(this) { latestTag ->
            if (latestTag != null) {
                newerVersion = latestTag
                baseBinding.activityContent.removeAllViews()
                baseBinding.activityContent.addView(generateAboutPageView())
            }
        }
    }

    /** Element linking to the releases page when a newer version exists (refs #248). */
    private fun addUpdateAvailableElement(): Element {
        val element = Element()
        element.setTitle(getString(R.string.update_available, newerVersion ?: ""))
        element.setOnClickListener {
            val i = Intent(Intent.ACTION_VIEW)
            i.setData(Uri.parse("https://github.com/sickrager/NativeWebApp/releases"))
            startActivity(i)
        }
        return element
    }

    fun showChangelog(): Element {
        val cl = Element()
        cl.setTitle(getString(R.string.changelog))
        cl.setOnClickListener {
            startActivity(Intent(this, ChangelogActivity::class.java))
        }
        return cl
    }

    fun showOpenSourcelibs(): Element {
        val os = Element()
        os.setTitle(getString(R.string.open_source_libs))
        os.setOnClickListener {
            Log.i("NativeWebApp", "Opening the AboutLibraries screen (aboutlibraries 15.3.0, Compose)")
            try {
                startActivity(Intent(this, LibsComposeActivity::class.java))
            } catch (e: Exception) {
                Log.e("NativeWebApp", "Failed to open the AboutLibraries screen", e)
                throw e
            }
        }
        return os
    }
}
