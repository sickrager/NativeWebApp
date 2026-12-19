


package com.sickrager.nativewebapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.HttpAuthHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebSettings
import android.widget.EditText
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import android.content.pm.PackageManager
import androidx.core.app.ShareCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewFeature
import com.sickrager.nativewebapp.databinding.DialogHttpAuthBinding
import com.sickrager.nativewebapp.helper.AdblockLifecycleHelper
import com.sickrager.nativewebapp.helper.AdblockProviderApiHelper
import com.sickrager.nativewebapp.helper.BiometricPromptHelper
import com.sickrager.nativewebapp.helper.CustomBrowser
import com.sickrager.nativewebapp.helper.CustomWebChromeClient
import com.sickrager.nativewebapp.helper.IconPopupMenuHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.TouchDiagnostics
import com.sickrager.nativewebapp.helper.WindowInsetsPaddingHelper
import com.sickrager.nativewebapp.helper.PermissionGrantedCallback
import com.sickrager.nativewebapp.helper.SslErrorDialogHelper
import com.sickrager.nativewebapp.helper.WebViewClientsHost
import com.sickrager.nativewebapp.helper.WebViewDownloadHelper
import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.SandboxManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DateUtils
import com.sickrager.nativewebapp.util.EntryPointUtils
import com.sickrager.nativewebapp.util.LocaleUtils
import com.sickrager.nativewebapp.util.SessionRestore
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.WebViewLauncher
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import io.github.edsuns.adfilter.AdFilter
import io.github.edsuns.adfilter.Filter
import java.io.UnsupportedEncodingException
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Calendar
import java.util.Collections

class WebViewActivity : AppCompatActivity(), WebViewClientsHost {

    // Host contract for the extracted WebView clients (refs #268, step 3):
    // these members are the shared state the clients read and write.
    override val hostActivity: Activity
        get() = this
    override var webappID = -1
    override var wv: WebView? = null
    override var progressBar: ProgressBar? = null
    override var currently_reloading = true
    override var mGeoPermissionRequestCallback: GeolocationPermissions.Callback? = null
    override var mGeoPermissionRequestOrigin: String? = null
    private var CUSTOM_HEADERS: Map<String, String>? = null
    override var filePathCallback: ValueCallback<Array<Uri>>? = null

    private var quitOnNextBackpress = false
    private var reload_handler: Handler? = null
    override var webapp: WebApp? = null
    override var urlOnFirstPageload = ""
    private var fallbackToDefaultLongClickBehaviour = false
    private var lastInstanceState: Bundle? = null
    private var mPopupMenu: PopupMenu? = null

    // All download logic lives in WebViewDownloadHelper (refs #268, step 1):
    // DownloadManager requests, PDF viewer intents, MediaStore persistence of
    // blob: downloads and the NativeWebAppBlob JS bridge. The JS check is a
    // lambda so the helper reads the live web app state at download time.
    private val downloadHelper = WebViewDownloadHelper(
        this,
        { wv },
        { webapp?.isAllowJs == true }
    )

    // The SSL error warning dialog lives in SslErrorDialogHelper (refs #268,
    // step 2); behavior-neutral extraction from the former browser callbacks.
    override val sslErrorDialogHelper = SslErrorDialogHelper(this)

    private var adFilter: AdFilter? = null

    private lateinit var adblockProviderApiHelper: AdblockProviderApiHelper
    private lateinit var adblockLifecycleHelper: AdblockLifecycleHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Der Instance-State ueberlebt den Prozesstod der in den Hintergrund
        // gedraengten Web-App und wird beim Neustart wieder zugestellt
        // (resolves #247).
        lastInstanceState = savedInstanceState

        adblockLifecycleHelper = AdblockLifecycleHelper(this)
        try {
            adblockLifecycleHelper.trySyncOperation { adFilter = AdFilter.Companion.get(applicationContext) }
        } catch (tr: Throwable) {
            // A failing adblock engine must never crash the app; fall back to the plain WebView.
            adFilter = null
            tr.printStackTrace()
        }

        adblockProviderApiHelper = AdblockProviderApiHelper(adFilter!!)
        webappID = intent.getIntExtra(Const.INTENT_WEBAPPID, -1)
        EntryPointUtils.entryPointReached(this)
        webapp = DataManager.getInstance().getWebApp(webappID)
        if (webapp == null) {
            // Toast is shown in getWebApp method
            finish()
        } else {
            if (webapp!!.isBiometricProtection) {
                BiometricPromptHelper(this).showPrompt({ setupWebView() }, { finish() }, getString(R.string.bioprompt_restricted_webapp))
            }
            setupWebView()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPress()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Aktuelle Position der Sitzung persistieren, damit sie den Prozesstod
        // einer hintergrundten Web-App ueberlebt (resolves #247).
        wv?.let { SessionRestore.save(outState, webappID, it.url) }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupWebView() {
        val webapp = this.webapp!!

        val processName = Application.getProcessName()
        val packageName = packageName

        val hasSandboxing = SandboxManager.getInstance() != null
        val hasValidContainer = webapp.containerId != Const.NO_CONTAINER
        // Sandboxed Web App is openend in main process using an old shortcut
        if (packageName == processName && webapp.isUseContainer && hasSandboxing) {
            if (hasValidContainer) {
                WebViewLauncher.startWebViewInNewProcess(webapp, this)
            } else {
                // Sandbox enabled without a valid container id (e.g. inherited from the global
                // web app template): run in the main process instead of restarting endlessly (resolves #18)
                Log.e("SBX", "Web app " + webapp.ID + " has sandbox enabled but no valid container id; running without sandbox")
            }
        }

        if (packageName != processName && hasSandboxing) {
            if (!hasValidContainer) {
                // Corrupted sandbox state: continue in this process without sandbox registration
                // instead of crashing on an invalid container id (resolves #18)
                Log.e("SBX", "Web app " + webapp.ID + " started in a sandbox process without a valid container id; skipping sandbox registration")
            } else {
                val sandboxManager = SandboxManager.getInstance()
                if (sandboxManager != null) {
                    if (sandboxManager.isSandboxUsedByAnotherApp(webapp)) {
                        sandboxManager.unregisterWebAppFromSandbox(webapp.containerId)
                        WebViewLauncher.startWebViewInNewProcess(webapp, this)
                    }
                    try {
                        sandboxManager.registerWebAppToSandbox(webapp)
                        WebView.setDataDirectorySuffix(webapp.containerId.toString() + webapp.alphanumericBaseUrl + "_" + webapp.ID)
                    } catch (e: IllegalStateException) {
                        e.printStackTrace()
                    }
                }
            }
        }

        setContentView(R.layout.full_webview)

        // Enable passkeys (WebAuthn) through the native WebView Credential Manager
        // integration when the installed WebView supports it (resolves #8, upstream #204)
        enableWebAuthn(findViewById(R.id.webview))
        enableWebAuthn(findViewById(R.id.adblockwebview))

        if (webapp.isKeepAwake) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        // Nach einem Prozesstod wird die gespeicherte Sitzungs-URL
        // wiederhergestellt; ein Kaltstart ohne Instance-State laedt
        // unverändert die Basisadresse (resolves #247).
        val url = SessionRestore.restoreUrl(lastInstanceState, webapp.ID) ?: webapp.baseUrl

        wv = findViewById(R.id.webview)
        progressBar = findViewById(R.id.progressBar)
        setupFindInPage()

        val adblockConfigs: List<AdblockConfig> = DataManager.getInstance().settings.globalWebApp.adBlockSettings
        if (webapp.isUseAdblock && adblockConfigs.isNotEmpty() && adFilter != null) {
            wv!!.visibility = View.GONE
            wv = findViewById(R.id.adblockwebview)
            wv!!.visibility = View.VISIBLE

            adFilter!!.setupWebView(wv!!)
            adblockLifecycleHelper.beforeAdblockOperation { adblockProviderApiHelper.synchronizeAdblockProviderWithSettings(adblockConfigs) }

            adFilter!!.viewModel.onDirty.observe(this) { wv!!.clearCache(false) }

            adFilter!!.viewModel.enabledFilterCount.observe(this) { count ->
                if (count == adblockConfigs.size) {
                    adblockLifecycleHelper.afterAdblockOperation()
                }
            }
        }

        val fieldName = WebViewActivity::class.java.declaredFields.first { it.type == WebView::class.java }.name
        val uaString = wv!!.settings.userAgentString.replace("; " + fieldName, "")
        wv!!.settings.userAgentString = uaString
        if (webapp.isUseCustomUserAgent) {
            if (webapp.userAgent != null && webapp.userAgent != "") {
                wv!!.settings.userAgentString = webapp.userAgent!!.replace("\u0000", "").replace("\n", "").replace("\r", "")
            }
        }

        if (webapp.isShowFullscreen) {
            this.applyWindowInsets(false)
            this.hideSystemBars()
        } else {
            // Under enforced edge-to-edge (Android 15+) the bars must be shown
            // and the insets applied as padding, otherwise the WebView draws
            // behind the system bars (fixes #127, resolves #129)
            this.applyWindowInsets(true)
            this.showSystemBars()
        }
        wv!!.setWebViewClient(CustomBrowser(this))
        // Safe Browsing is enabled by default and can be disabled per web app (resolves #5)
        wv!!.settings.setSafeBrowsingEnabled(webapp.isSafeBrowsing)
        wv!!.settings.setDomStorageEnabled(true)
        wv!!.settings.setDatabaseEnabled(true)
        // File access stays disabled unless the web app itself is a file:// target;
        // bundled error pages are served via WebViewAssetLoader instead (audit finding #113/2).
        wv!!.settings.setAllowFileAccess(webapp.baseUrl.startsWith("file:"))
        wv!!.settings.setBlockNetworkLoads(false)
        // Mixed content is blocked by default; it is only relaxed for web apps whose
        // user explicitly consented to HTTP (isAllowHttp), hardening HTTPS targets
        // against passive network attackers (audit finding #113/1).
        wv!!.settings.mixedContentMode =
            if (webapp.isAllowHttp) WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            else WebSettings.MIXED_CONTENT_NEVER_ALLOW
        this.setDarkModeIfNeeded()

        wv!!.settings.setJavaScriptEnabled(webapp.isAllowJs)

        CookieManager.getInstance().setAcceptCookie(webapp.isAllowCookies)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, webapp.isAllowThirdPartyCookies)

        if (webapp.isBlockImages)
            wv!!.settings.setBlockNetworkImage(true)

        if (webapp.isRequestDesktop) {
            wv!!.settings.userAgentString = Const.DESKTOP_USER_AGENT
            wv!!.settings.setUseWideViewPort(true)
            wv!!.settings.setLoadWithOverviewMode(true)

            wv!!.settings.setSupportZoom(true)
            wv!!.settings.setBuiltInZoomControls(true)
            wv!!.settings.setDisplayZoomControls(false)

            wv!!.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY)
            wv!!.isScrollbarFadingEnabled = false
        }
        if (webapp.isEnableZooming) {
            wv!!.settings.setSupportZoom(true)
            wv!!.settings.setBuiltInZoomControls(true)
        }

        CUSTOM_HEADERS = initCustomHeaders(webapp.isSendSavedataRequest)
        loadURL(wv!!, url)
        wv!!.setWebChromeClient(CustomWebChromeClient(this))
        wv!!.setOnLongClickListener {
            if (webapp.alwaysUseFallbackContextMenu) return@setOnLongClickListener false
            if (fallbackToDefaultLongClickBehaviour) {
                fallbackToDefaultLongClickBehaviour = false
                return@setOnLongClickListener false
            }
            showWebViewPopupMenu()
            true
        }

        wv!!.setDownloadListener { dl_url, userAgent, contentDisposition, mimeType, _ ->
            downloadHelper.startDownload(dl_url, userAgent, contentDisposition, mimeType)
        }
        // JS bridge for blob: downloads (resolves #265)
        wv!!.addJavascriptInterface(downloadHelper.createJavascriptInterface(), "NativeWebAppBlob")
        wv!!.setOnTouchListener(object : View.OnTouchListener {
            private val gestureHelper = MultitouchGestureHelper()

            init {
                TouchDiagnostics.logListenerRegistration(
                    TouchDiagnostics.ListenerRegistration(
                        view = wv!!,
                        viewName = resources.getResourceEntryName(wv!!.id),
                        desktop = webapp!!.isRequestDesktop,
                        settings = DataManager.getInstance().settings,
                        zoom = TouchDiagnostics.ZoomState(
                            enabled = webapp!!.isEnableZooming,
                            support = wv!!.settings.supportZoom(),
                            builtInControls = wv!!.settings.builtInZoomControls,
                            displayControls = wv!!.settings.displayZoomControls
                        )
                    )
                )
            }

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                TouchDiagnostics.logEvent("Listener", event, v)
                val webapp = DataManager.getInstance().getWebApp(webappID)!!
                val action = event.action and MotionEvent.ACTION_MASK
                if (webapp.isRequestDesktop) {
                    if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
                        TouchDiagnostics.logEvent("Listener.desktop", event, v, "verworfen=true")
                    }
                    TouchDiagnostics.logEvent("Listener.result", event, v, "handled=false")
                    return false
                }

                var consumed = false
                when (action) {
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        // This happens when you touch the screen with two fingers
                        consumed = gestureHelper.onPointerDown(event.getX(0), event.getY(0)).consumed
                        TouchDiagnostics.logEvent("Helper.pointerDown", event, v, "consumed=$consumed")
                    }
                    MotionEvent.ACTION_POINTER_UP -> {
                        // This happens when you release the second finger
                        val settings = DataManager.getInstance().settings
                        val result = gestureHelper.onPointerUp(
                            event.pointerCount,
                            MultitouchGestureHelper.Settings(
                                isTwoFingerMultitouch = settings.isTwoFingerMultitouch,
                                isThreeFingerMultitouch = settings.isThreeFingerMultitouch,
                                isMultitouchReload = settings.isMultitouchReload
                            )
                        )
                        TouchDiagnostics.logEvent(
                            "Helper.pointerUp",
                            event,
                            v,
                            "action=${result.action} consumed=${result.consumed} " +
                                "twoFinger=${settings.isTwoFingerMultitouch} " +
                                "threeFinger=${settings.isThreeFingerMultitouch} " +
                                "reload=${settings.isMultitouchReload}"
                        )
                        executeGestureAction(result.action)
                        consumed = result.consumed
                    }
                    MotionEvent.ACTION_MOVE -> {
                        consumed = gestureHelper.onMove(event.getX(0), event.getY(0)).consumed
                        TouchDiagnostics.logEvent("Helper.move", event, v, "consumed=$consumed")
                    }
                }
                TouchDiagnostics.logEvent("Listener.result", event, v, "handled=$consumed")
                return consumed
            }
        })
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.beforeActivityDispatch(event, this, "focus=${hasWindowFocus()}")
        return TouchDiagnostics.afterActivityDispatch(event, this, super.dispatchTouchEvent(event))
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        TouchDiagnostics.logWindowFocus(hasFocus, this)
    }

    @SuppressLint("RequiresFeature")
    override fun setDarkModeIfNeeded() {
        val webapp = this.webapp!!

        val needsForcedDarkMode = webapp.isUseTimespanDarkMode &&
                DateUtils.isInInterval(DateUtils.convertStringToCalendar(webapp.timespanDarkModeBegin)!!, Calendar.getInstance(), DateUtils.convertStringToCalendar(webapp.timespanDarkModeEnd)!!)
                || (!webapp.isUseTimespanDarkMode && webapp.isForceDarkMode)

        val isForceDarkSupported = WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)
        val isForceDarkStrategySupported = WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK_STRATEGY)
        val isAlgorithmicDarkeningSupported = WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)

        if (needsForcedDarkMode) {
            wv!!.setBackgroundColor(Color.BLACK)
            wv!!.setForceDarkAllowed(true)
            delegate.setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            if (isForceDarkSupported) {
                WebSettingsCompat.setForceDark(wv!!.settings, WebSettingsCompat.FORCE_DARK_ON)
            }
            if (isForceDarkStrategySupported) {
                WebSettingsCompat.setForceDarkStrategy(wv!!.settings, WebSettingsCompat.DARK_STRATEGY_PREFER_WEB_THEME_OVER_USER_AGENT_DARKENING)
            }
            if (isAlgorithmicDarkeningSupported) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv!!.settings, true)
            }
        } else {
            delegate.setLocalNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            wv!!.setBackgroundColor(Color.WHITE)

            if (isForceDarkSupported) {
                WebSettingsCompat.setForceDark(wv!!.settings, WebSettingsCompat.FORCE_DARK_OFF)
            }
            if (isForceDarkStrategySupported) {
                WebSettingsCompat.setForceDarkStrategy(wv!!.settings, WebSettingsCompat.DARK_STRATEGY_WEB_THEME_DARKENING_ONLY)
            }
            if (isAlgorithmicDarkeningSupported) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv!!.settings, false)
            }
        }
    }

    @SuppressLint("NonConstantResourceId")
    // Find in page (resolves #7, upstream cylonid/NativeAlphaForAndroid#155)
    private fun setupFindInPage() {
        val findInPageInput = findViewById<EditText>(R.id.findInPageInput)
        val findInPageStatus = findViewById<TextView>(R.id.findInPageStatus)
        val findInPagePrev = findViewById<ImageButton>(R.id.findInPagePrev)
        val findInPageNext = findViewById<ImageButton>(R.id.findInPageNext)
        val findInPageClose = findViewById<ImageButton>(R.id.findInPageClose)

        findInPageInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable) {
                if (s.length > 0) {
                    wv!!.findAllAsync(s.toString())
                } else {
                    wv!!.clearMatches()
                    findInPageStatus.text = ""
                }
            }
        })
        findInPageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                wv!!.findNext(true)
                true
            } else {
                false
            }
        }
        wv!!.setFindListener { activeMatchOrdinal, numberOfMatches, isDoneCounting ->
            if (isDoneCounting) {
                findInPageStatus.text = if (numberOfMatches == 0)
                    "0/0"
                else
                    (activeMatchOrdinal + 1).toString() + "/" + numberOfMatches
            }
        }
        findInPagePrev.setOnClickListener { wv!!.findNext(false) }
        findInPageNext.setOnClickListener { wv!!.findNext(true) }
        findInPageClose.setOnClickListener { hideFindInPage() }
    }

    private fun showFindInPage() {
        val findInPageInput = findViewById<EditText>(R.id.findInPageInput)
        findViewById<View>(R.id.findInPageBar).visibility = View.VISIBLE
        findInPageInput.requestFocus()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager?
        if (imm != null) {
            imm.showSoftInput(findInPageInput, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun hideFindInPage() {
        val findInPageInput = findViewById<EditText>(R.id.findInPageInput)
        findViewById<View>(R.id.findInPageBar).visibility = View.GONE
        wv!!.clearMatches()
        findInPageInput.setText("")
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager?
        if (imm != null) {
            imm.hideSoftInputFromWindow(findInPageInput.windowToken, 0)
        }
    }

    private fun enableWebAuthn(webView: WebView?) {
        if (webView == null) {
            return
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_AUTHENTICATION)) {
            try {
                // Browser mode: WebAuthn calls are made for the websites loaded in the
                // WebView, which is the correct semantics for a browser shell
                WebSettingsCompat.setWebAuthenticationSupport(
                    webView.settings,
                    WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_BROWSER
                )
            } catch (e: RuntimeException) {
                Log.e("WEBAUTHN", "Could not enable WebAuthn support", e)
            }
        } else {
            Log.w("WEBAUTHN", "WebView does not support WebAuthn; passkeys are unavailable")
        }
    }

    private fun showWebViewPopupMenu() {
        val center = findViewById<View>(R.id.anchorCenterScreen)
        if (center == null) return
        mPopupMenu = IconPopupMenuHelper.getMenu(center, R.menu.wv_context_menu, this)

        // Offer image saving when the long press hit an image (resolves #19)
        val hitResult = wv!!.hitTestResult
        val imageUrl = if (hitResult != null
            && (hitResult.type == WebView.HitTestResult.IMAGE_TYPE
                || hitResult.type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE))
            hitResult.extra
        else
            null
        val saveImageItem = mPopupMenu!!.menu.findItem(R.id.cmItemSaveImage)
        if (saveImageItem != null) saveImageItem.isVisible = imageUrl != null

        val currentUrl = wv!!.url
        var title = ""
        if (currentUrl != null) {
            title = if (currentUrl.length < 32) currentUrl else currentUrl.substring(0, 32) + "\u2026"
        }
        val spanStringWebAppTitle = SpannableString(title)

        // The item is disabled because it has no click action, but we want to override the disabled style (text color)
        val colorOnSurface = MaterialColors.getColor(center, com.google.android.material.R.attr.colorOnSurface, Color.BLACK)
        val foregroundColorSpan = ForegroundColorSpan(colorOnSurface)
        spanStringWebAppTitle.setSpan(foregroundColorSpan, 0, spanStringWebAppTitle.length, 0)

        spanStringWebAppTitle.setSpan(StyleSpan(android.graphics.Typeface.BOLD), 0, spanStringWebAppTitle.length, 0)
        val titleItem = mPopupMenu!!.menu.findItem(R.id.cmUrl)
        if (titleItem != null) titleItem.title = spanStringWebAppTitle

        for (i in 0 until mPopupMenu!!.menu.size()) {
            val item = mPopupMenu!!.menu.getItem(i)
            val spanString = SpannableString(item.title ?: "")
            spanString.setSpan(foregroundColorSpan, 0, spanString.length, 0)
            item.title = spanString
        }
        val forwardItem = mPopupMenu!!.menu.findItem(R.id.cmItemForward)
        if (wv!!.canGoForward() && forwardItem != null) forwardItem.isVisible = true
        if (BuildConfig.DEBUG) {
            val adblockItem = mPopupMenu!!.menu.findItem(R.id.cmShowAdblockProviders)
            if (adblockItem != null) adblockItem.isVisible = true
        }
        mPopupMenu!!.setOnMenuItemClickListener { menuItem ->
            val itemId = menuItem.itemId
            if (itemId == R.id.cmItemForward) {
                wv!!.goForward()
                true
            } else if (itemId == R.id.cmItemBack) {
                handleBackPress()
                true
            } else if (itemId == R.id.cmItemReload) {
                wv!!.reload()
                true
            } else if (itemId == R.id.cmItemCopyUrl) {
                val clipboard = getSystemService(ClipboardManager::class.java)
                val clip = ClipData.newPlainText("URL", wv!!.url)
                clipboard.setPrimaryClip(clip)
                true
            } else if (itemId == R.id.cmItemShareUrl) {
                ShareCompat.IntentBuilder(this)
                    .setType("text/plain")
                    .setChooserTitle("Share URL")
                    .setText(wv!!.url)
                    .startChooser()
                true
            } else if (itemId == R.id.cmItemCloseWebApp) {
                finishAndRemoveTask()
                true
            } else if (itemId == R.id.cmItemSaveImage) {
                if (imageUrl != null) {
                    downloadHelper.startDownload(imageUrl, wv!!.settings.userAgentString, null, null)
                }
                true
            } else if (itemId == R.id.cmItemFindInPage) {
                showFindInPage()
                true
            } else if (itemId == R.id.cmFallbackContextmenuTemp) {
                fallbackToDefaultLongClickBehaviour = true
                true
            } else if (itemId == R.id.cmMainMenu) {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                true
            } else if (itemId == R.id.cmShowAdblockProviders) {
                val providersFilter = AdFilter.Companion.get()
                val message = StringBuilder()
                if (providersFilter != null && providersFilter.viewModel.filters.value != null) {
                    for (entry in providersFilter.viewModel.filters.value!!.entries) {
                        val filter = entry.value
                        message.append(filter.url)
                            .append(" - Letzte Aktualisierung: ")
                            .append(if (filter.updateTime > 0) DateUtils.getDayHourMinuteSecondsFormat().format(java.util.Date(filter.updateTime)) else "-")
                            .append("\n\n")
                    }
                }
                NotificationUtils.showToast(this, message.toString())
                true
            } else {
                false
            }
        }

        mPopupMenu!!.setOnDismissListener { mPopupMenu = null }
        mPopupMenu!!.show()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        this.setDarkModeIfNeeded()
    }

    /** Führt die vom MultitouchGestureHelper entschiedene Geste aus (refs #249, Teil 2). */
    private fun executeGestureAction(action: MultitouchGestureHelper.Action) {
        if (action != MultitouchGestureHelper.Action.NONE) {
            TouchDiagnostics.logAction(this, action, "start")
        }
        when (action) {
            MultitouchGestureHelper.Action.OPEN_PREDECESSOR -> {
                WebViewLauncher.startWebView(
                    DataManager.getInstance().getPredecessor(webappID),
                    this@WebViewActivity
                )
                finish()
            }
            MultitouchGestureHelper.Action.OPEN_SUCCESSOR -> {
                WebViewLauncher.startWebView(
                    DataManager.getInstance().getSuccessor(webappID),
                    this@WebViewActivity
                )
                finish()
            }
            MultitouchGestureHelper.Action.GO_FORWARD -> {
                val canGoForward = wv!!.canGoForward()
                TouchDiagnostics.logAction(this, action, "prerequisite", "canGoForward=$canGoForward")
                if (canGoForward) wv!!.goForward()
            }
            MultitouchGestureHelper.Action.BACK -> {
                TouchDiagnostics.logAction(this, action, "prerequisite", "canGoBack=${wv!!.canGoBack()}")
                handleBackPress()
            }
            MultitouchGestureHelper.Action.RELOAD -> {
                currently_reloading = true
                wv!!.reload()
                TouchDiagnostics.logAction(this, action, "called", "reloadCalled=true")
            }
            MultitouchGestureHelper.Action.NONE -> Unit
        }
    }

    /**
     * Central back handling for the system back gesture, the context menu entry
     * and the two-finger multitouch gesture. The deprecated Activity.onBackPressed
     * is no longer invoked because the OnBackInvoked API is enabled by default
     * on Android 16+ (targetSdk 36+), so the back navigation is registered on the
     * OnBackPressedDispatcher instead (resolves #131).
     */
    private fun handleBackPress() {
        val webapp = DataManager.getInstance().getWebApp(webappID)!!

        if (wv!!.canGoBack()) {
            wv!!.goBack()
            return
        }

        if (quitOnNextBackpress) {
            quitOnNextBackpress = false
            moveTaskToBack(true)
            return
        }

        loadURL(wv!!, webapp.baseUrl)
        quitOnNextBackpress = true
    }

    override fun onResume() {
        super.onResume()
        val new_id = intent.getIntExtra(Const.INTENT_WEBAPPID, -1)

        if (new_id != webappID) {
            val new_webapp = DataManager.getInstance().getWebApp(new_id)
            WebViewLauncher.startWebViewInNewProcess(new_webapp!!, this)
        }

        wv!!.onResume()
        wv!!.resumeTimers()
        this.setDarkModeIfNeeded()

        if (webapp!!.isBiometricProtection) {
            val fullActivityView = findViewById<View>(R.id.webviewActivity)
            fullActivityView.visibility = View.GONE
            BiometricPromptHelper(this).showPrompt({ fullActivityView.visibility = View.VISIBLE }, { finish() }, getString(R.string.bioprompt_restricted_webapp))
        }
        if (webapp!!.isAutoreload) {
            reload_handler = Handler()
            reload()
        }
    }

    override fun onPause() {
        super.onPause()

        wv!!.evaluateJavascript("document.querySelectorAll('audio').forEach(x => x.pause());document.querySelectorAll('video').forEach(x => x.pause());", null)
        wv!!.onPause()
        wv!!.pauseTimers()
        if (mPopupMenu != null) mPopupMenu!!.dismiss()

        if (webapp!!.isClearCache || DataManager.getInstance().settings.isClearCache)
            wv!!.clearCache(true)

        if (reload_handler != null) {
            reload_handler!!.removeCallbacksAndMessages(null)
            Log.d("CLEANUP", "Stopped reload handler")
        }
    }

    private fun reload() {
        reload_handler!!.postDelayed({
            currently_reloading = true
            wv!!.reload()
            reload()
        }, webapp!!.timeAutoreload * 1000L)
    }

    fun getWebView(): WebView? {
        return wv
    }

    private fun initCustomHeaders(save_data: Boolean): Map<String, String> {
        val extraHeaders = HashMap<String, String>()
        extraHeaders["DNT"] = "1"
        extraHeaders["X-REQUESTED-WITH"] = ""
        if (save_data)
            extraHeaders["Save-Data"] = "on"
        return Collections.unmodifiableMap(extraHeaders)
    }

    override fun loadURL(view: WebView, url: String) {
        val webApp = DataManager.getInstance().getWebApp(webappID)!!
        if (url.contains("http://") && !webApp.isAllowHttp) {
            val builder = AlertDialog.Builder(this)

            builder.setTitle(getString(R.string.no_https_dialog_title))
            builder.setMessage(getString(R.string.no_https_dialog_msg))
            builder.setIcon(android.R.drawable.ic_dialog_alert)
            builder.setPositiveButton(getString(R.string.no_https_dialog_accept)) { _, _ ->
                webApp.isAllowHttp = true
                webApp.isOverrideGlobalSettings = true
                DataManager.getInstance().saveWebAppData()
                view.loadUrl(url, CUSTOM_HEADERS!!)
            }
            builder.setNegativeButton(getString(android.R.string.cancel)) { _, _ -> finish() }
            val dialog = builder.create()
            dialog.show()
        } else
            view.loadUrl(url, CUSTOM_HEADERS!!)
    }

    /**
     * Under enforced edge-to-edge (Android 15+) Window.setDecorFitsSystemWindows has no
     * effect, so the system bar insets must be applied as padding on the content view.
     * The IME inset is always honoured so the keyboard never covers page inputs
     * (resolves #129).
     */
    private fun applyWindowInsets(showBars: Boolean) {
        val content = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val padding = WindowInsetsPaddingHelper.resolve(
                showBars,
                WindowInsetsPaddingHelper.Insets(bars.left, bars.top, bars.right, bars.bottom),
                WindowInsetsPaddingHelper.Insets(ime.left, ime.top, ime.right, ime.bottom)
            )
            v.setPadding(padding.left, padding.top, padding.right, padding.bottom)
            insets
        }
    }

    override fun hideSystemBars() {
        window.setDecorFitsSystemWindows(false)
        val controller = window.insetsController
        if (controller != null) {
            controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE)
        }
    }

    override fun showSystemBars() {
        if (webapp!!.isShowFullscreen) return

        window.setDecorFitsSystemWindows(true)
        val controller = window.insetsController
        if (controller != null) {
            controller.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        // Dispatch the result to our own handlers (replaces the unmaintained
        // EasyPermissions library; refs #153)
        val allGranted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
        if (allGranted) {
            onPermissionsGranted(requestCode)
        } else {
            onPermissionsDenied(requestCode)
        }
    }

    override fun enablePermissionBoolOnWebApp(successCallback: PermissionGrantedCallback) {
        webapp!!.isOverrideGlobalSettings = true
        successCallback.execute()
        DataManager.getInstance().replaceWebApp(webapp!!)
        wv!!.reload()
    }

    fun onPermissionsGranted(requestCode: Int) {
        if (requestCode == Const.PERMISSION_RC_LOCATION) {
            enablePermissionBoolOnWebApp { webapp!!.isAllowLocationAccess = true }
            this.handleGeoPermissionCallback(true)
        }
        if (requestCode == Const.PERMISSION_CAMERA) {
            enablePermissionBoolOnWebApp { webapp!!.isCameraPermission = true }
        }
    }

    fun onPermissionsDenied(requestCode: Int) {
        if (requestCode == Const.PERMISSION_RC_LOCATION) {
            this.handleGeoPermissionCallback(false)
        }
    }

    override fun handleGeoPermissionCallback(allow: Boolean) {
        if (mGeoPermissionRequestCallback != null) {
            mGeoPermissionRequestCallback!!.invoke(mGeoPermissionRequestOrigin, allow, false)
            mGeoPermissionRequestCallback = null
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (resultCode == RESULT_CANCELED && requestCode == Const.CODE_OPEN_FILE) {
            this.filePathCallback!!.onReceiveValue(null)
        } else if (resultCode == RESULT_OK && requestCode == Const.CODE_OPEN_FILE) {
            filePathCallback!!.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, intent))
            filePathCallback = null
        }
    }

    override fun showHttpAuthDialog(handler: HttpAuthHandler, host: String, realm: String) {
        val localBinding = DialogHttpAuthBinding.inflate(LayoutInflater.from(this))
        AlertDialog.Builder(this)
            .setView(localBinding.root)
            .setTitle(getString(R.string.http_auth_title))
            .setMessage(getString(R.string.enter_http_auth_credentials, realm, host))
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                val username = localBinding.username.text.toString()
                val password = localBinding.password.text.toString()

                handler.proceed(username, password)
            }
            .setNegativeButton(getString(R.string.cancel)) { _, _ -> handler.cancel() }
            .show()
    }

    // Serves bundled error pages over an https-style origin instead of file:// URLs, so
    // file access in the WebView can remain disabled (audit finding #113/2).
    override val assetLoader by lazy {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
    }

}
