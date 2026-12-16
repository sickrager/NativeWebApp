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
import com.sickrager.nativewebapp.util.ColorUtils.getColorResFromThemeAttr
import java.io.File
import com.mikepenz.aboutlibraries.LibsBuilder
import mehdi.sakout.aboutpage.AboutPage
import mehdi.sakout.aboutpage.Element
import java.time.Year

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val baseBinding = ActivityToolbarBaseBinding.inflate(layoutInflater)
        setContentView(baseBinding.root)

        baseBinding.activityContent.addView(generateAboutPageView())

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
            setDescription(
                """
                NativeWebApp
                by sickrager ©
                based on Native Alpha by cylonid ${Year.now().value}

                NativeWebApp turns any website into a borderless, full-screen web app using the Android System WebView. Every web app keeps its own settings (JavaScript, cookies, adblock, sandbox, user agent, dark mode and more) and can be launched from a home screen shortcut.

                There is only one version of NativeWebApp; every feature is included. Prebuilt APKs are published on the GitHub Releases page.
                """.trimIndent()
            )
            setImage(R.drawable.nativewebapp_foreground)
            addItem(Element().setTitle("Version " + BuildConfig.VERSION_NAME))
            addItem(showChangelog())
            addItem(addGitHubCustom("sickrager", "GitHub"))
            addItem(addReleasesElement())
            addWebsite(
                "https://github.com/sickrager/NativeWebApp/blob/dev/privacy_policy.md",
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
        element.setTitle("APK download (GitHub Releases)")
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
            Log.i("NativeWebApp", "Opening the AboutLibraries screen (aboutlibraries 12.2.4)")
            try {
                startActivity(
                    LibsBuilder()
                        .withEdgeToEdge(true)
                        .withSearchEnabled(true)
                        .intent(this)
                )
            } catch (e: Exception) {
                Log.e("NativeWebApp", "Failed to open the AboutLibraries screen", e)
                throw e
            }
        }
        return os
    }
}
