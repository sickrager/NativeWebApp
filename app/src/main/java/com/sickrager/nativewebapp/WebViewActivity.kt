package com.sickrager.nativewebapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.ContentValues
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.net.http.SslError
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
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
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import android.webkit.JavascriptInterface
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager
import androidx.core.app.ShareCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewFeature
import com.sickrager.nativewebapp.databinding.DialogHttpAuthBinding
import com.sickrager.nativewebapp.helper.AdblockLifecycleHelper
import com.sickrager.nativewebapp.helper.AdblockProviderApiHelper
import com.sickrager.nativewebapp.helper.BiometricPromptHelper
import com.sickrager.nativewebapp.helper.IconPopupMenuHelper
import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.SandboxManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DateUtils
import com.sickrager.nativewebapp.util.BlobDownloadBridge
import com.sickrager.nativewebapp.util.EntryPointUtils
import com.sickrager.nativewebapp.util.LocaleUtils
import com.sickrager.nativewebapp.util.SessionRestore
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.Utility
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
import org.json.JSONObject

class WebViewActivity : AppCompatActivity() {

    companion object {
        // Constants for touchlistener
        private const val NONE = 0
        private const val SWIPE = 1
        private const val TRESHOLD = 100

        // Reads a blob: URL inside the page and delivers the payload as a base64
        // data URL through the NativeWebAppBlob JS bridge (resolves #265). The
        // placeholders are filled by downloadBlob(); replace() with function
        // replacements is used on purpose (rule 42).
        private const val BLOB_FETCH_SCRIPT = """(function() {
  var t = '__TOKEN__', m = __MAX_BYTES__, u = __URL__;
  var fail = function() { NativeWebAppBlob.deliver(t, '', -1); };
  try {
    fetch(u, { credentials: 'include' }).then(function(r) { return r.blob(); }).then(function(b) {
      if (b.size > m) { NativeWebAppBlob.deliver(t, '', b.size); return; }
      var fr = new FileReader();
      fr.onload = function() { NativeWebAppBlob.deliver(t, fr.result, b.size); };
      fr.onerror = fail;
      fr.readAsDataURL(b);
    }).catch(fail);
  } catch (e) { fail(); }
})();"""
    }

    var webappID = -1
    private var wv: WebView? = null
    private var progressBar: ProgressBar? = null
    private var currently_reloading = true
    private var mGeoPermissionRequestCallback: GeolocationPermissions.Callback? = null
    private var mGeoPermissionRequestOrigin: String? = null
    private var CUSTOM_HEADERS: Map<String, String>? = null
    protected var filePathCallback: ValueCallback<Array<Uri>>? = null

    private var quitOnNextBackpress = false
    private var reload_handler: Handler? = null
    private var webapp: WebApp? = null
    private var urlOnFirstPageload = ""
    private var fallbackToDefaultLongClickBehaviour = false
    private var lastInstanceState: Bundle? = null
    private var mPopupMenu: PopupMenu? = null

    // Coordinates blob: downloads that the DownloadManager cannot fetch
    // (resolves #265); the page delivers the payload via BlobDownloadJavascriptInterface.
    private val blobDownloadBridge = BlobDownloadBridge(
        object : BlobDownloadBridge.Listener {
            override fun onBlobReady(fileName: String, mimeType: String, data: ByteArray) {
                runOnUiThread { if (!isFinishing) saveBlobToDownloads(fileName, mimeType, data) }
            }

            override fun onBlobFailed(reason: BlobDownloadBridge.Failure) {
                runOnUiThread {
                    if (!isFinishing) NotificationUtils.showInfoSnackbar(
                        this@WebViewActivity, getString(R.string.file_download_failed), Snackbar.LENGTH_SHORT
                    )
                }
            }
        }
    )

    private class BlobDownloadJavascriptInterface(private val bridge: BlobDownloadBridge) {
        // Exposed to page JS under the name NativeWebAppBlob; only this method
        // is visible (targetSdk >= 17 restricts interfaces to @JavascriptInterface).
        @JavascriptInterface
        fun deliver(token: String?, dataUrl: String?, size: Long) {
            bridge.deliver(token, dataUrl, size)
        }
    }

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
        wv!!.setWebViewClient(CustomBrowser())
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
        wv!!.setWebChromeClient(CustomWebChromeClient())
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
            startDownload(dl_url, userAgent, contentDisposition, mimeType)
        }
        // JS bridge for blob: downloads (resolves #265)
        wv!!.addJavascriptInterface(BlobDownloadJavascriptInterface(blobDownloadBridge), "NativeWebAppBlob")
        wv!!.setOnTouchListener(object : View.OnTouchListener {
            private var mode = NONE
            private var startX = 0f
            private var stopX = 0f
            private var startY = 0f
            private var stopY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val webapp = DataManager.getInstance().getWebApp(webappID)!!
                if (webapp.isRequestDesktop)
                    return false

                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        // This happens when you touch the screen with two fingers
                        mode = SWIPE
                        // You can also use event.getY(1) or the average of the two
                        startX = event.getX(0)
                        startY = event.getY(0)
                        return true
                    }

                    MotionEvent.ACTION_POINTER_UP -> {
                        // This happens when you release the second finger
                        mode = NONE
                        if (Math.abs(startX - stopX) > TRESHOLD) {
                            if (startX > stopX) {
                                if (event.pointerCount == 3 && DataManager.getInstance().settings.isThreeFingerMultitouch) {
                                    WebViewLauncher.startWebView(DataManager.getInstance().getPredecessor(webappID), this@WebViewActivity)
                                    finish()
                                } else if (DataManager.getInstance().settings.isTwoFingerMultitouch) {
                                    if (wv!!.canGoForward())
                                        wv!!.goForward()
                                }
                            } else {
                                if (event.pointerCount == 3 && DataManager.getInstance().settings.isThreeFingerMultitouch) {
                                    WebViewLauncher.startWebView(DataManager.getInstance().getSuccessor(webappID), this@WebViewActivity)
                                    finish()
                                } else if (DataManager.getInstance().settings.isTwoFingerMultitouch)
                                    handleBackPress()
                            }
                            return true
                        }
                        if (DataManager.getInstance().settings.isMultitouchReload && Math.abs(startY - stopY) > TRESHOLD) {
                            if (stopY > startY) {
                                currently_reloading = true
                                wv!!.reload()
                            }
                            return true
                        }
                        // Fall-through of the Java switch: replicate the ACTION_MOVE handling
                        if (mode == SWIPE) {
                            stopX = event.getX(0)
                            stopY = event.getY(0)
                        }
                        return false
                    }

                    MotionEvent.ACTION_MOVE -> {
                        if (mode == SWIPE) {
                            stopX = event.getX(0)
                            stopY = event.getY(0)
                        }
                        return false
                    }
                }
                return false
            }
        })
    }

    @SuppressLint("RequiresFeature")
    private fun setDarkModeIfNeeded() {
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

    private fun startDownload(dl_url: String?, userAgent: String?, contentDisposition: String?, mimeType: String?) {
        // Extracted from the DownloadListener so that the context menu can reuse it (resolves #19)
        if ("application/pdf" == mimeType) {
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(dl_url)
            // Without an installed PDF viewer the intent throws an
            // ActivityNotFoundException and crashes the app (resolves #267).
            try {
                startActivity(i)
            } catch (e: ActivityNotFoundException) {
                NotificationUtils.showInfoSnackbar(this, getString(R.string.no_pdf_viewer), Snackbar.LENGTH_SHORT)
            }
        } else {
            if (dl_url != null && dl_url != "") {
                var dl_url = dl_url
                if (dl_url.startsWith("blob:")) {
                    // blob: URLs are browser-internal and cannot be fetched over
                    // HTTP; the old prefix-stripping produced silent dead-end
                    // downloads (resolves #265). The blob is read inside the page
                    // via fetch()/FileReader and saved through MediaStore.
                    if (!webapp!!.isAllowJs) {
                        NotificationUtils.showInfoSnackbar(this, getString(R.string.blob_download_requires_js), Snackbar.LENGTH_SHORT)
                        return
                    }
                    downloadBlob(dl_url, contentDisposition, mimeType)
                    return
                }
                var request: DownloadManager.Request? = null
                try {
                    request = DownloadManager.Request(Uri.parse(dl_url))
                } catch (ex: Exception) {
                    NotificationUtils.showInfoSnackbar(this, getString(R.string.file_download), Snackbar.LENGTH_SHORT)
                }
                // Uri.parse failed (malformed or unsupported scheme); abort instead of crashing (resolves #3)
                if (request == null) {
                    return
                }
                val file_name = Utility.getFileNameFromDownload(dl_url, contentDisposition, mimeType)
                request.setMimeType(mimeType)
                val cookie = CookieManager.getInstance().getCookie(dl_url)
                if (cookie != null) {
                    request.addRequestHeader("cookie", cookie)
                }
                request.addRequestHeader("User-Agent", userAgent)
                request.setTitle(file_name)
                request.allowScanningByMediaScanner()
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, file_name)
                val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager?
                // No storage permission needed since Android 10 (minSdk 37, resolves #30)
                if (dm != null) {
                    dm.enqueue(request)
                    NotificationUtils.showInfoSnackbar(this, getString(R.string.file_download), Snackbar.LENGTH_SHORT)
                }
            }
        }
    }

    private fun downloadBlob(blobUrl: String, contentDisposition: String?, mimeType: String?) {
        val fileName = Utility.getFileNameFromDownload(blobUrl, contentDisposition, mimeType) ?: "download"
        val mime = if (mimeType.isNullOrEmpty()) "application/octet-stream" else mimeType
        val token = blobDownloadBridge.begin(fileName, mime)
        val script = BLOB_FETCH_SCRIPT
            .replace("__TOKEN__") { _ -> token }
            .replace("__MAX_BYTES__") { _ -> BlobDownloadBridge.DEFAULT_MAX_BLOB_BYTES.toString() }
            .replace("__URL__") { _ -> JSONObject.quote(blobUrl) }
        wv?.evaluateJavascript(script, null)
    }

    private fun saveBlobToDownloads(fileName: String, mimeType: String, data: ByteArray) {
        try {
            val resolver = contentResolver
            val pending = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, pending)
                ?: throw IllegalStateException("MediaStore insert returned null")
            resolver.openOutputStream(uri)?.use { it.write(data) }
                ?: throw IllegalStateException("openOutputStream returned null")
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            NotificationUtils.showInfoSnackbar(this, getString(R.string.download_saved), Snackbar.LENGTH_SHORT)
        } catch (e: Exception) {
            Log.e("DOWNLOAD", "blob download failed", e)
            NotificationUtils.showInfoSnackbar(this, getString(R.string.file_download_failed), Snackbar.LENGTH_SHORT)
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
                    startDownload(imageUrl, wv!!.settings.userAgentString, null, null)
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

    private fun loadURL(view: WebView, url: String) {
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
            if (showBars) {
                v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            } else {
                v.setPadding(0, 0, 0, ime.bottom)
            }
            insets
        }
    }

    private fun hideSystemBars() {
        window.setDecorFitsSystemWindows(false)
        val controller = window.insetsController
        if (controller != null) {
            controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE)
        }
    }

    private fun showSystemBars() {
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

    fun interface PermissionGrantedCallback {
        fun execute()
    }

    private fun enablePermissionBoolOnWebApp(successCallback: PermissionGrantedCallback) {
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

    private fun handleGeoPermissionCallback(allow: Boolean) {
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

    private inner class CustomWebChromeClient : WebChromeClient() {
        private var mCustomView: View? = null
        private var mCustomViewCallback: WebChromeClient.CustomViewCallback? = null
        private var mOriginalOrientation = 0

        private fun hasPermissions(permissions: Array<String>): Boolean {
            return permissions.all {
                ContextCompat.checkSelfPermission(this@WebViewActivity, it) == PackageManager.PERMISSION_GRANTED
            }
        }

        private fun handlePermissionRequest(
            resId: String,
            currentState: Boolean,
            androidPermissions: Array<String>,
            requestCode: Int,
            permissionsToGrant: MutableList<String>,
            webkitPermission: Array<String>,
            successCallback: PermissionGrantedCallback
        ) {
            val androidPermissionsMissing = !hasPermissions(androidPermissions)
            if (currentState && androidPermissionsMissing) {
                ActivityCompat.requestPermissions(this@WebViewActivity, androidPermissions, requestCode)
                return
            }
            if (currentState && !androidPermissionsMissing) {
                permissionsToGrant.addAll(webkitPermission)
                handleGeoPermissionCallback(true)
                return
            }

            AlertDialog.Builder(this@WebViewActivity)
                .setTitle(getPermissionRequestStringResource("dialog_permission_", resId, "_title"))
                .setMessage(getPermissionRequestStringResource("dialog_permission_", resId, "_txt"))
                .setPositiveButton(android.R.string.yes) { _, _ ->
                    enablePermissionBoolOnWebApp(successCallback)
                    handleGeoPermissionCallback(true)
                    permissionsToGrant.addAll(webkitPermission)
                    if (androidPermissionsMissing) {
                        ActivityCompat.requestPermissions(this@WebViewActivity, androidPermissions, requestCode)
                    }
                }
                .setNegativeButton(android.R.string.no) { _, _ -> handleGeoPermissionCallback(false) }
                .create().show()
        }

        private fun getPermissionRequestStringResource(prefix: String, variable: String, suffix: String): String {
            return getString(this@WebViewActivity.resources.getIdentifier(prefix + variable + suffix, "string", this@WebViewActivity.packageName))
        }

        override fun onShowFileChooser(
            webView: WebView,
            pFilePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: WebChromeClient.FileChooserParams
        ): Boolean {
            filePathCallback = pFilePathCallback
            try {
                val intent = fileChooserParams.createIntent()
                startActivityForResult(intent, Const.CODE_OPEN_FILE)
            } catch (e: Exception) {
                NotificationUtils.showInfoSnackbar(this@WebViewActivity, getString(R.string.no_filemanager), Snackbar.LENGTH_LONG)
                e.printStackTrace()
            }
            return true
        }

        override fun getDefaultVideoPoster(): Bitmap {
            val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawARGB(0, 0, 0, 0)
            return bitmap
        }

        override fun onHideCustomView() {
            (window.decorView as FrameLayout).removeView(this.mCustomView)
            this.mCustomView = null
            this@WebViewActivity.requestedOrientation = this.mOriginalOrientation
            this.mCustomViewCallback!!.onCustomViewHidden()
            this.mCustomViewCallback = null
            showSystemBars()
        }

        override fun onShowCustomView(pView: View, pViewCallback: WebChromeClient.CustomViewCallback) {
            if (this.mCustomView != null) {
                onHideCustomView()
                return
            }
            this.mCustomView = pView
            this.mOriginalOrientation = this@WebViewActivity.requestedOrientation
            this.mCustomViewCallback = pViewCallback
            (window.decorView as FrameLayout).addView(this.mCustomView, FrameLayout.LayoutParams(-1, -1))
            hideSystemBars()
        }

        override fun onPermissionRequest(request: PermissionRequest) {
            val permissionsToGrant = ArrayList<String>()

            val containsDrmRequest = request.resources.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)
            val containsCameraRequest = request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
            val containsMicrophoneRequest = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)

            if (containsDrmRequest) {
                this.handlePermissionRequest("drm", webapp!!.isDrmAllowed, arrayOf(), -1, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) { webapp!!.isDrmAllowed = true }
            }
            if (containsCameraRequest) {
                this.handlePermissionRequest("camera", webapp!!.isCameraPermission, arrayOf(Manifest.permission.CAMERA), Const.PERMISSION_CAMERA, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_VIDEO_CAPTURE)) { webapp!!.isCameraPermission = true }
            }

            if (containsMicrophoneRequest) {
                this.handlePermissionRequest("microphone", webapp!!.isMicrophonePermission, arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS), Const.PERMISSION_AUDIO, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) { webapp!!.isMicrophonePermission = true }
            }

            request.grant(permissionsToGrant.toTypedArray())
        }

        override fun onProgressChanged(view: WebView, progress: Int) {
            if (DataManager.getInstance().settings.isShowProgressbar || currently_reloading) {
                if (progressBar!!.visibility == ProgressBar.GONE && progress < 100) {
                    progressBar!!.visibility = ProgressBar.VISIBLE
                }

                progressBar!!.progress = progress

                if (progress == 100) {
                    progressBar!!.visibility = ProgressBar.GONE
                    currently_reloading = false
                }
            }
        }

        override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
            mGeoPermissionRequestCallback = callback
            mGeoPermissionRequestOrigin = origin
            this.handlePermissionRequest("location", webapp!!.isAllowLocationAccess, arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION), Const.PERMISSION_RC_LOCATION, ArrayList(), arrayOf()) { webapp!!.isAllowLocationAccess = true }
        }
    }

    private fun showHttpAuthDialog(handler: HttpAuthHandler, host: String, realm: String) {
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
    private val assetLoader by lazy {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
    }

    private inner class CustomBrowser : WebViewClient() {

        private var adblockClient: AdFilter? = null

        private fun getAdFilter(): AdFilter? {
            if (adblockClient == null) {
                adblockClient = AdFilter.Companion.get()
            }
            return adblockClient
        }

        override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, host: String, realm: String) {
            showHttpAuthDialog(handler, host, realm)
        }

        override fun onPageFinished(view: WebView, url: String) {
            if (url == "about:blank") {
                val langExtension = LocaleUtils.fileEnding
                wv!!.loadUrl("https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/errorSite/error_" + langExtension + ".html")
            }
            wv!!.evaluateJavascript("document.addEventListener(\"visibilitychange\",function (event) {event.stopImmediatePropagation();},true);", null)
            super.onPageFinished(view, url)
        }

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            val scriptFilter = getAdFilter()
            if (scriptFilter != null) scriptFilter.performScript(view, url)
            super.onPageStarted(view, url, favicon)
        }

        /**
         * Loads the localized in-app error page for main frame failures (resolves
         * #264). Failures of sub resources must not replace the page, so they are
         * ignored. The error page shows a "try again" button that reloads the
         * web app URL passed via the retry query parameter; on a successful reload
         * the regular page replaces the error view automatically.
         */
        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            super.onReceivedError(view, request, error)
            if (!request.isForMainFrame) return
            val langExtension = LocaleUtils.fileEnding
            val retryTarget = URLEncoder.encode(webapp!!.baseUrl, "UTF-8")
            view.loadUrl("https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/errorSite/error_" + langExtension + ".html?retry=" + retryTarget)
        }

        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            if (urlOnFirstPageload == "") urlOnFirstPageload = request.url.toString()

            if (request.url.host == WebViewAssetLoader.DEFAULT_DOMAIN) {
                return assetLoader.shouldInterceptRequest(request.url)
            }

            if (webapp!!.isUseAdblock) {
                val interceptFilter = getAdFilter()
                if (interceptFilter != null) {
                    return interceptFilter.shouldIntercept(view, request).resourceResponse
                }
                return super.shouldInterceptRequest(view, request)
            }
            if (webapp!!.isBlockThirdPartyRequests) {
                val uri = request.url
                val webapp_uri = Uri.parse(webapp!!.baseUrl)

                val host = uri.host
                if (host != null) {
                    if (!host.endsWith(webapp_uri.host!!)) {
                        return WebResourceResponse("text/plain", "utf-8", null)
                    }
                }
            }
            return super.shouldInterceptRequest(view, request)
        }

        override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
            // This option is hidden in "expert settings"
            if (webapp!!.isIgnoreSslErrors) {
                handler.proceed()
                return
            }

            val builder = AlertDialog.Builder(this@WebViewActivity)

            var message = getString(R.string.ssl_error_msg_line1) + " "
            when (error.primaryError) {
                SslError.SSL_UNTRUSTED -> message += getString(R.string.ssl_error_unknown_authority) + "\n"
                SslError.SSL_EXPIRED -> message += getString(R.string.ssl_error_expired) + "\n"
                SslError.SSL_IDMISMATCH -> message += getString(R.string.ssl_error_id_mismatch) + "\n"
                SslError.SSL_NOTYETVALID -> message += getString(R.string.ssl_error_notyetvalid) + "\n"
            }
            // Name the affected page explicitly; users repeatedly mistook this warning for a
            // certificate problem of the app itself (resolves #5, upstream #37/#43)
            message += getString(R.string.ssl_error_affected_page) + " " + (view.url ?: "") + "\n"
            message += getString(R.string.ssl_error_msg_line2) + "\n"

            builder.setTitle(getString(R.string.ssl_error_title))
            builder.setMessage(message)
            builder.setIcon(android.R.drawable.ic_dialog_alert)
            builder.setPositiveButton(getString(android.R.string.cancel)) { _, _ -> handler.cancel() }
            builder.setNegativeButton(getString(R.string.load_anyway)) { _, _ -> handler.proceed() }
            val dialog = builder.create()
            dialog.show()
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(this@WebViewActivity, android.R.color.holo_red_dark))
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(this@WebViewActivity, android.R.color.holo_green_dark))
        }

        override fun onLoadResource(view: WebView, url: String) {
            super.onLoadResource(view, url)

            if (DataManager.getInstance().getWebApp(webappID)!!.isRequestDesktop)
                view.evaluateJavascript(
                    """
                        var needsForcedWidth = document.documentElement.clientWidth < 1200;
                        if(needsForcedWidth) {
                          document.querySelector('meta[name=\"viewport\"]').setAttribute('content', 'width=1200px, initial-scale=' + (document.documentElement.clientWidth / 1200));
                        }
                    """, null)
            view.evaluateJavascript("document.addEventListener(    \"visibilitychange\"    , (event) => {         event.stopImmediatePropagation();    }  );", null)
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            runOnUiThread { setDarkModeIfNeeded() }
            val url = request.url.toString()
            val webapp = DataManager.getInstance().getWebApp(webappID)!!

            if (url.startsWith("tel:")) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse(url))
                startActivity(intent)
                return true
            }
            if (url.startsWith("mailto:")) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(url))
                startActivity(intent)
                return true
            }

            if (webapp.isOpenUrlExternal) {
                // Exact host comparison (equal or subdomain) instead of a substring check,
                // so e.g. "https://example.com.attacker.tld/" opens externally (audit finding #113/4).
                val baseHost = Uri.parse(webapp.baseUrl).host
                val targetHost = Uri.parse(url).host
                val staysInternal = baseHost != null && targetHost != null &&
                    (targetHost == baseHost || targetHost.endsWith("." + baseHost))
                if (!staysInternal) {
                    view.context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    return true
                }
            }
            loadURL(view, url)
            return true
        }
    }
}
