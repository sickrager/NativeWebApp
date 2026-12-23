package com.sickrager.nativewebapp

import android.app.ActivityManager
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.view.Menu
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.MenuItem
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AlertDialog
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar
import androidx.activity.addCallback
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.sickrager.nativewebapp.backup.BackupReminder
import com.sickrager.nativewebapp.databinding.AddWebsiteDialogueBinding
import com.sickrager.nativewebapp.fragments.webapplist.WebAppListFragment
import com.sickrager.nativewebapp.fragments.webappsettings.WebAppSettingsFragment
import com.sickrager.nativewebapp.helper.AdblockLifecycleHelper
import com.sickrager.nativewebapp.helper.GlobalSandboxToggle
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DiagnosticLog
import com.sickrager.nativewebapp.util.EntryPointUtils.entryPointReached
import com.sickrager.nativewebapp.util.ProcessUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton
import io.github.edsuns.adfilter.AdFilter


class MainActivity : AppCompatActivity(), WebAppListFragment.SettingsOpenListener, WebAppSettingsFragment.Host {
    private lateinit var webAppListFragment: WebAppListFragment
    private var globalSandboxSwitch: SwitchCompat? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Enforced edge-to-edge (Android 16+): apply the system bar insets as padding
        // so the toolbar sits below the status bar and the FAB above the navigation
        // bar; the IME inset is honoured so the keyboard never covers inputs
        // (resolves #135)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            insets
        }
        webAppListFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_container_view) as WebAppListFragment
        entryPointReached(this)
        setUpPanes()

        if (DataManager.getInstance().websites.size == 0) {
            buildAddWebsiteDialog(getString(R.string.welcome_msg))
        } else {
            handleSharedText(intent)
        }

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener { buildAddWebsiteDialog(getString(R.string.add_webapp)) }
        personalizeToolbar()

        // Defensive adblock initialization: a failing adblock engine must never
        // prevent the app from launching (issue #2).
        try {
            AdblockLifecycleHelper(this).trySyncOperation({ AdFilter.create(applicationContext) })
        } catch (t: Throwable) {
            t.printStackTrace()
        }

        maybeShowBackupReminder()
        maybeShowProfileMigrationNotice()
    }

    override fun onResume() {
        super.onResume()
        DataManager.getInstance().loadAppData();
        updateWebAppList()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(Const.INTENT_BACKUP_RESTORED, false)) {
            updateWebAppList()

            buildImportSuccessDialog()
            intent.putExtra(Const.INTENT_BACKUP_RESTORED, false)
            intent.putExtra(Const.INTENT_REFRESH_NEW_THEME, false)
        }
        if (intent.getBooleanExtra(Const.INTENT_WEBAPP_CHANGED, false)) {
            updateWebAppList()
            intent.putExtra(Const.INTENT_WEBAPP_CHANGED, false)
        }
        handleSharedText(intent)
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    fun updateWebAppList() {
        webAppListFragment.updateWebAppList()
        // UI-only sync must not change this method's existing thread inference.
        runOnUiThread { syncGlobalSandboxSwitch() }
    }

    private fun personalizeToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        @StringRes val appName = R.string.app_name
        toolbar.setTitle(appName)
        setSupportActionBar(toolbar)
    }

    /**
     * Dezent reminder to create an encrypted full backup (refs #262). Shows
     * only when web apps exist, the last export is overdue and the user has
     * not been reminded within the minimum pause; no automatic upload.
     */
    private fun maybeShowBackupReminder() {
        if (!DataManager.getInstance().settings.isBackupReminderEnabled) return
        val data = DataManager.getInstance()
        if (!BackupReminder.shouldShow(
                activeWebApps = data.activeWebsitesCount,
                lastBackupExportTime = data.lastBackupExportTime,
                lastReminderShownTime = data.lastBackupReminderShown,
                now = System.currentTimeMillis()
        )) return
        data.lastBackupReminderShown = System.currentTimeMillis()
        AlertDialog.Builder(this)
            .setTitle(R.string.backup_reminder_title)
            .setMessage(R.string.backup_reminder_text)
            .setPositiveButton(R.string.backup_reminder_now) { _, _ ->
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }
            .setNegativeButton(R.string.backup_reminder_disable) { _, _ ->
                val settings = DataManager.getInstance().settings
                settings.isBackupReminderEnabled = false
                DataManager.getInstance().settings = settings
            }
            .show()
    }

    /**
     * Einmaliger Hinweis für Bestandsinstallationen zur Profil-Migration
     * (refs #246): Jede Web-App startet ab dieser Version in einem frischen
     * WebView-Profil, Cookies und Websitedaten werden daher einmal neu
     * aufgebaut, eine Neuanmeldung kann erforderlich sein. Erscheint nur,
     * wenn bereits Web-Apps vorhanden sind, und nur genau einmal.
     */
    private fun maybeShowProfileMigrationNotice() {
        val data = DataManager.getInstance()
        val alreadyShown = data.profileMigrationNoticeShown
        val webAppCount = data.websites.size
        if (shouldMarkProfileMigrationNoticeShown(alreadyShown, webAppCount)) {
            // A fresh installation must never receive the migration notice after
            // its first web app is created. Mark it as handled on the first start.
            data.profileMigrationNoticeShown = true
        }
        if (!shouldShowProfileMigrationNotice(alreadyShown, webAppCount)) return
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.profile_migration_title)
            .setMessage(R.string.profile_migration_message)
            .setPositiveButton(R.string.ok, null)
            .create()
        dialog.setOnDismissListener { DataManager.getInstance().profileMigrationNoticeShown = true }
        dialog.show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        menu.findItem(sortingModeToMenuId(DataManager.getInstance().settings.sortingMode))?.isChecked = true
        setUpGlobalSandboxSwitch(menu)
        return true
    }

    private fun sortingModeToMenuId(mode: Int): Int = when (mode) {
        Const.SORTING_NAME_AZ -> R.id.action_sort_name_az
        Const.SORTING_NAME_ZA -> R.id.action_sort_name_za
        Const.SORTING_NEWEST_FIRST -> R.id.action_sort_newest
        Const.SORTING_OLDEST_FIRST -> R.id.action_sort_oldest
        else -> R.id.action_sort_manual
    }

    private fun menuIdToSortingMode(id: Int): Int = when (id) {
        R.id.action_sort_name_az -> Const.SORTING_NAME_AZ
        R.id.action_sort_name_za -> Const.SORTING_NAME_ZA
        R.id.action_sort_newest -> Const.SORTING_NEWEST_FIRST
        R.id.action_sort_oldest -> Const.SORTING_OLDEST_FIRST
        else -> Const.SORTING_MANUAL
    }

    /**
     * Global sandbox switch in the toolbar (refs #360/#372). The displayed state
     * is derived from all active web apps and refreshed by updateWebAppList().
     */
    private fun setUpGlobalSandboxSwitch(menu: Menu) {
        val switch = menu.findItem(R.id.action_sandbox_all)?.actionView as? SwitchCompat ?: return
        globalSandboxSwitch = switch
        switch.contentDescription = getString(R.string.sandbox_all)
        syncGlobalSandboxSwitch()
    }

    private fun confirmGlobalSandbox(isChecked: Boolean) {
        // Restore the actual state while the confirmation is visible.
        syncGlobalSandboxSwitch()
        val message = if (isChecked) {
            R.string.sandbox_all_confirm_enable
        } else {
            R.string.sandbox_all_confirm_disable
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.sandbox_all)
            .setMessage(message)
            .setPositiveButton(R.string.ok) { _, _ -> applyGlobalSandbox(isChecked) }
            .setNegativeButton(R.string.cancel) { _, _ -> syncGlobalSandboxSwitch() }
            .setOnCancelListener { syncGlobalSandboxSwitch() }
            .show()
    }

    private fun applyGlobalSandbox(enabled: Boolean) {
        val data = DataManager.getInstance()
        GlobalSandboxToggle.applyIsolationToAll(data.websites, enabled)
        data.saveWebAppData()
        DiagnosticLog.i("Sandbox", "Global sandbox switch: enabled=" + enabled)
        val activityManager = getSystemService(ActivityManager::class.java)
        ProcessUtils.closeAllWebAppsAndProcesses(activityManager)
        updateWebAppList()
    }

    private fun syncGlobalSandboxSwitch() {
        val switch = globalSandboxSwitch ?: return
        val isolated = GlobalSandboxToggle.allActiveWebAppsIsolated(DataManager.getInstance().websites)
        switch.setOnCheckedChangeListener(null)
        switch.isChecked = isolated
        switch.setOnCheckedChangeListener { _, isChecked -> confirmGlobalSandbox(isChecked) }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        val id = item.itemId

        if (id == R.id.action_settings) {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
            return true
        }
        if (id == R.id.action_about) {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
            return true
        }
        if (id == R.id.action_sort_manual || id == R.id.action_sort_name_az || id == R.id.action_sort_name_za
            || id == R.id.action_sort_newest || id == R.id.action_sort_oldest
        ) {
            DataManager.getInstance().settings.sortingMode = menuIdToSortingMode(id)
            DataManager.getInstance().saveGlobalSettings()
            item.isChecked = true
            webAppListFragment.updateWebAppList()
            return true
        }

        return super.onOptionsItemSelected(item)
    }

    // ------------------------------------------------------------------
    // Two-pane support on expanded screens (refs #260)
    // ------------------------------------------------------------------

    private val closeDetailPaneCallback = onBackPressedDispatcher.addCallback(this, false) {
        closeDetailPane()
    }

    /**
     * Switches the content layout between the single-pane phone form (list
     * full width, detail pane hidden) and the two-pane form on expanded
     * screens (list at a fixed width, detail pane taking the remaining
     * space). Runs before the first layout pass in onCreate; the activity
     * recreates on configuration changes, so the panes re-evaluate on every
     * rotation or fold.
     */
    private fun setUpPanes() {
        val listPane = findViewById<View>(R.id.list_pane) ?: return
        val detailPane = findViewById<View>(R.id.detail_pane_container) ?: return
        val windowWidthPx = windowManager.currentWindowMetrics.bounds.width()
        if (isExpandedWidth(windowWidthPx.toFloat(), resources.displayMetrics.density)) {
            // The master pane takes a relative share of the window instead of
            // a fixed 340dp, so it grows with the screen and the tiles get
            // more room on large tablets (refs #302). Bounded so the detail
            // pane never collapses or dominates.
            val listWidth = computeTwoPaneListWidthPx(windowWidthPx, resources.displayMetrics.density)
            listPane.layoutParams = LinearLayout.LayoutParams(listWidth, ViewGroup.LayoutParams.MATCH_PARENT)
            detailPane.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            detailPane.visibility = View.VISIBLE
            // Keep the FAB over the list pane so it never covers the detail
            // pane's save/cancel buttons
            val fab = findViewById<FloatingActionButton>(R.id.fab)
            (fab.layoutParams as? CoordinatorLayout.LayoutParams)?.gravity = Gravity.BOTTOM or Gravity.START
        } else {
            listPane.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            detailPane.visibility = View.GONE
        }
    }

    /**
     * Called by WebAppListFragment when a tile is swiped to the right.
     * On expanded screens the settings screen opens in the detail pane;
     * on compact screens this returns false and the fragment launches the
     * WebAppSettingsActivity exactly as before (refs #260).
     */
    override fun openWebAppSettings(webappID: Int): Boolean {
        val detailPane = findViewById<View>(R.id.detail_pane_container) ?: return false
        if (detailPane.visibility != View.VISIBLE) return false
        findViewById<View>(R.id.detail_pane_hint)?.visibility = View.GONE
        supportFragmentManager.beginTransaction()
            .replace(R.id.detail_pane_container, WebAppSettingsFragment.newInstance(webappID))
            .commit()
        closeDetailPaneCallback.isEnabled = true
        return true
    }

    private fun closeDetailPane() {
        val detailPane = findViewById<View>(R.id.detail_pane_container) ?: return
        supportFragmentManager.findFragmentById(R.id.detail_pane_container)?.let {
            supportFragmentManager.beginTransaction().remove(it).commit()
        }
        findViewById<View>(R.id.detail_pane_hint)?.visibility = View.VISIBLE
        findViewById<Toolbar>(R.id.toolbar).setTitle(R.string.app_name)
        closeDetailPaneCallback.isEnabled = false
    }

    // WebAppSettingsFragment.Host

    override fun updateToolbarTitle(title: String) {
        findViewById<Toolbar>(R.id.toolbar).title = title
    }

    override fun finishAndRelaunchMain() {
        // Saving from the detail pane: refresh the tiles and close the pane.
        // No activity relaunch is needed because we are already on the main
        // screen (compact-screen flow still relaunches via the activity host).
        closeDetailPane()
        updateWebAppList()
    }

    override fun finishHost() {
        closeDetailPane()
    }

    private fun buildImportSuccessDialog() {
        val message = """
            ${getString(R.string.import_success_dialog_txt2)}
            
            ${getString(R.string.import_success_dialog_txt3)}
            """.trimIndent()

        AlertDialog.Builder(this).setMessage(message)
            .setCancelable(false)
            .setTitle(
                getString(
                    R.string.import_success,
                    DataManager.getInstance().activeWebsitesCount
                )
            )
            .setPositiveButton(getString(R.string.ok)) { _: DialogInterface?, _: Int ->
                val webapps = DataManager.getInstance().activeWebsites
                for (i in webapps.indices.reversed()) {
                    val webapp = webapps[i]
                    val msg = Html.fromHtml(
                        getString(R.string.restore_shortcut, webapp.title),
                        Html.FROM_HTML_MODE_COMPACT
                    )
                    AlertDialog.Builder(this)
                        .setMessage(msg)
                        .setPositiveButton(R.string.ok) { _: DialogInterface?, _: Int ->
                            val frag = ShortcutDialogFragment.newInstance(webapp)
                            frag.show(supportFragmentManager, "SCFetcher-" + webapp.ID)
                        }
                        .setNegativeButton(R.string.cancel) { _: DialogInterface?, _: Int -> }
                        .create()
                        .show()

                }
            }
            .setNegativeButton(getString(R.string.cancel)) { _: DialogInterface?, _: Int -> }
            .create().show()
    }

    /**
     * Pre-fills the add dialog with a URL received via ACTION_SEND (resolves
     * #266). Uses the first URL contained in the shared text; non-URL shares
     * are ignored silently.
     */
    private fun handleSharedText(intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_SEND) return
        if (intent.type != null && intent.type != "text/plain") return
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val url = extractFirstUrl(sharedText) ?: return
        intent.putExtra(Intent.EXTRA_TEXT, (null as String?))
        buildAddWebsiteDialog(getString(R.string.add_webapp), url)
    }

    private fun buildAddWebsiteDialog(title: String, prefillUrl: String? = null) {
        val localBinding = AddWebsiteDialogueBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this@MainActivity)
            .setView(localBinding.root)
            .setTitle(title)
            .setPositiveButton(R.string.ok) { _: DialogInterface, _: Int ->
                val url = localBinding.websiteUrl.text.toString().trim()
                val urlWithProtocol =
                    if (url.startsWith("https://") || url.startsWith("http://")) url else "https://$url"
                val newSite = WebApp(
                    urlWithProtocol,
                    DataManager.getInstance().incrementedID,
                    DataManager.getInstance().incrementedOrder
                )
                DiagnosticLog.i("AddDialog", "OK: url=" + urlWithProtocol + " id=" + newSite.ID + " order=" + newSite.order)
                newSite.applySettingsForNewWebApp(
                    DataManager.getInstance().settings.globalWebApp.isUseIsolatedProfile
                )
                DataManager.getInstance().addWebsite(newSite)

                updateWebAppList()
                if (localBinding.switchCreateShortcut.isChecked) {
                    val frag = ShortcutDialogFragment.newInstance(newSite)
                    frag.show(supportFragmentManager, "SCFetcher-" + newSite.ID)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.show()
        val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        if (prefillUrl != null) {
            localBinding.websiteUrl.setText(prefillUrl)
        }
        okButton.isEnabled = !localBinding.websiteUrl.text.isNullOrBlank()
        localBinding.websiteUrl.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                okButton.isEnabled = !s.isNullOrBlank()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

    }

    companion object {
        /** Material 3 WindowWidthSizeClass threshold: Expanded at >= 840dp. */
        internal const val EXPANDED_WIDTH_DP = 840f

        /** Master pane share of the window width in two-pane mode (refs #302). */
        internal const val TWO_PANE_LIST_WIDTH_FRACTION = 0.35f

        /** Bounds of the master pane width in two-pane mode (refs #302). */
        internal const val TWO_PANE_LIST_MIN_DP = 340f
        internal const val TWO_PANE_LIST_MAX_DP = 560f

        /**
         * Width of the master pane in pixels: 35% of the window width,
         * bounded to [340dp, 560dp]. The lower bound preserves the former
         * fixed 340dp behaviour, the upper bound keeps the detail pane usable
         * on very wide screens. Pure helper for hermetic tests (refs #302).
         */
        @VisibleForTesting
        internal fun computeTwoPaneListWidthPx(windowWidthPx: Int, density: Float): Int {
            if (density <= 0f) return 0
            val minPx = (TWO_PANE_LIST_MIN_DP * density).toInt()
            val maxPx = (TWO_PANE_LIST_MAX_DP * density).toInt()
            if (windowWidthPx <= 0) return minPx
            val relative = (windowWidthPx * TWO_PANE_LIST_WIDTH_FRACTION).toInt()
            return relative.coerceIn(minPx, maxPx)
        }

        /**
         * Pure helper of the two-pane switch so the threshold is hermetically
         * testable (MainActivityTwoPaneTest); density guarded against
         * division by zero (refs #260).
         */
        @VisibleForTesting
        internal fun isExpandedWidth(widthPx: Float, density: Float): Boolean {
            if (density <= 0f) return false
            return widthPx / density >= EXPANDED_WIDTH_DP
        }

        /** True only for an existing installation that has not seen the notice. */
        @VisibleForTesting
        internal fun shouldShowProfileMigrationNotice(alreadyShown: Boolean, webAppCount: Int): Boolean =
            !alreadyShown && webAppCount > 0

        /** Marks a fresh installation as handled so later web apps trigger no notice. */
        @VisibleForTesting
        internal fun shouldMarkProfileMigrationNoticeShown(alreadyShown: Boolean, webAppCount: Int): Boolean =
            !alreadyShown && webAppCount == 0

        private val URL_PATTERN = Regex("""\bhttps?://\S+""")

        /**
         * Returns the first URL contained in shared text, trimmed of common
         * trailing punctuation (resolves #266). Returns null when the text
         * contains no URL.
         */
        @JvmStatic
        fun extractFirstUrl(text: String): String? =
            URL_PATTERN.find(text)?.value?.trimEnd('.', ',', ';', ')', ']', '>')
    }
}
