package com.sickrager.nativewebapp.helper

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.net.http.SslError
import android.view.View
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
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.webkit.WebViewAssetLoader
import com.google.android.material.snackbar.Snackbar
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.LocaleUtils
import com.sickrager.nativewebapp.util.NotificationUtils
import io.github.edsuns.adfilter.AdFilter
import java.net.URLEncoder

/**
 * Host contract for the extracted WebView clients (refs #268, step 3 of the
 * WebViewActivity split). The single WebViewActivity implements it after the
 * profile migration removed all generated activity copies (refs #246).
 * Behavior-neutral extraction from the former private inner classes.
 */
interface WebViewClientsHost {
    val hostActivity: Activity
    val webapp: WebApp?
    var webappID: Int
    val wv: WebView?
    val progressBar: ProgressBar?
    var currently_reloading: Boolean
    var mGeoPermissionRequestCallback: GeolocationPermissions.Callback?
    var mGeoPermissionRequestOrigin: String?
    var filePathCallback: ValueCallback<Array<Uri>>?
    var urlOnFirstPageload: String
    val assetLoader: WebViewAssetLoader
    val sslErrorDialogHelper: SslErrorDialogHelper
    fun enablePermissionBoolOnWebApp(successCallback: PermissionGrantedCallback)
    fun handleGeoPermissionCallback(allow: Boolean)
    fun showHttpAuthDialog(handler: HttpAuthHandler, host: String, realm: String)
    fun showSystemBars()
    fun hideSystemBars()
    fun loadURL(view: WebView, url: String, webApp: WebApp)
    fun setDarkModeIfNeeded()
}

/** One-shot callback that flips a per-web-app permission flag. */
fun interface PermissionGrantedCallback {
    fun execute()
}

class CustomWebChromeClient(
    private val host: WebViewClientsHost,
    private val refreshController: WebViewRefreshController? = null
) : WebChromeClient() {
    private var mCustomView: View? = null
    private var mCustomViewCallback: WebChromeClient.CustomViewCallback? = null
    private var mOriginalOrientation = 0

    private fun hasPermissions(permissions: Array<String>): Boolean {
        return permissions.all {
            ContextCompat.checkSelfPermission(host.hostActivity, it) == PackageManager.PERMISSION_GRANTED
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
            ActivityCompat.requestPermissions(host.hostActivity, androidPermissions, requestCode)
            return
        }
        if (currentState && !androidPermissionsMissing) {
            permissionsToGrant.addAll(webkitPermission)
            host.handleGeoPermissionCallback(true)
            return
        }

        AlertDialog.Builder(host.hostActivity)
            .setTitle(getPermissionRequestStringResource("dialog_permission_", resId, "_title"))
            .setMessage(getPermissionRequestStringResource("dialog_permission_", resId, "_txt"))
            .setPositiveButton(android.R.string.yes) { _, _ ->
                host.enablePermissionBoolOnWebApp(successCallback)
                host.handleGeoPermissionCallback(true)
                permissionsToGrant.addAll(webkitPermission)
                if (androidPermissionsMissing) {
                    ActivityCompat.requestPermissions(host.hostActivity, androidPermissions, requestCode)
                }
            }
            .setNegativeButton(android.R.string.no) { _, _ -> host.handleGeoPermissionCallback(false) }
            .create().show()
    }

    private fun getPermissionRequestStringResource(prefix: String, variable: String, suffix: String): String {
        return host.hostActivity.getString(host.hostActivity.resources.getIdentifier(prefix + variable + suffix, "string", host.hostActivity.packageName))
    }

    override fun onShowFileChooser(
        webView: WebView,
        pFilePathCallback: ValueCallback<Array<Uri>>,
        fileChooserParams: WebChromeClient.FileChooserParams
    ): Boolean {
        host.filePathCallback = pFilePathCallback
        try {
            val intent = fileChooserParams.createIntent()
            host.hostActivity.startActivityForResult(intent, Const.CODE_OPEN_FILE)
        } catch (e: Exception) {
            NotificationUtils.showInfoSnackbar(host.hostActivity, host.hostActivity.getString(R.string.no_filemanager), Snackbar.LENGTH_LONG)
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
        (host.hostActivity.window.decorView as FrameLayout).removeView(this.mCustomView)
        this.mCustomView = null
        host.hostActivity.requestedOrientation = this.mOriginalOrientation
        this.mCustomViewCallback!!.onCustomViewHidden()
        this.mCustomViewCallback = null
        host.showSystemBars()
    }

    override fun onShowCustomView(pView: View, pViewCallback: WebChromeClient.CustomViewCallback) {
        if (this.mCustomView != null) {
            onHideCustomView()
            return
        }
        this.mCustomView = pView
        this.mOriginalOrientation = host.hostActivity.requestedOrientation
        this.mCustomViewCallback = pViewCallback
        (host.hostActivity.window.decorView as FrameLayout).addView(this.mCustomView, FrameLayout.LayoutParams(-1, -1))
        host.hideSystemBars()
    }

    override fun onPermissionRequest(request: PermissionRequest) {
        val permissionsToGrant = ArrayList<String>()

        val containsDrmRequest = request.resources.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)
        val containsCameraRequest = request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
        val containsMicrophoneRequest = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)

        if (containsDrmRequest) {
            this.handlePermissionRequest("drm", host.webapp!!.isDrmAllowed, arrayOf(), -1, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) { host.webapp!!.isDrmAllowed = true }
        }
        if (containsCameraRequest) {
            this.handlePermissionRequest("camera", host.webapp!!.isCameraPermission, arrayOf(Manifest.permission.CAMERA), Const.PERMISSION_CAMERA, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_VIDEO_CAPTURE)) { host.webapp!!.isCameraPermission = true }
        }

        if (containsMicrophoneRequest) {
            this.handlePermissionRequest("microphone", host.webapp!!.isMicrophonePermission, arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS), Const.PERMISSION_AUDIO, permissionsToGrant, arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) { host.webapp!!.isMicrophonePermission = true }
        }

        request.grant(permissionsToGrant.toTypedArray())
    }

    override fun onProgressChanged(view: WebView, progress: Int) {
        if (progress == 100) refreshController?.stopRefreshing()
        if (DataManager.getInstance().settings.isShowProgressbar || host.currently_reloading) {
            if (host.progressBar!!.visibility == ProgressBar.GONE && progress < 100) {
                host.progressBar!!.visibility = ProgressBar.VISIBLE
            }

            host.progressBar!!.progress = progress

            if (progress == 100) {
                host.progressBar!!.visibility = ProgressBar.GONE
                host.currently_reloading = false
            }
        }
    }

    override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
        host.mGeoPermissionRequestCallback = callback
        host.mGeoPermissionRequestOrigin = origin
        this.handlePermissionRequest("location", host.webapp!!.isAllowLocationAccess, arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION), Const.PERMISSION_RC_LOCATION, ArrayList(), arrayOf()) { host.webapp!!.isAllowLocationAccess = true }
    }
}

class CustomBrowser(
    private val host: WebViewClientsHost,
    private val refreshController: WebViewRefreshController? = null
) : WebViewClient() {

    private var adblockClient: AdFilter? = null

    private fun getAdFilter(): AdFilter? {
        if (adblockClient == null) {
            adblockClient = AdFilter.Companion.get()
        }
        return adblockClient
    }

    override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, authHost: String, realm: String) {
        host.showHttpAuthDialog(handler, authHost, realm)
    }

    override fun onPageFinished(view: WebView, url: String) {
        refreshController?.stopRefreshing()
        TouchDiagnostics.logPageLoad("Page.finished", view, url)
        WebViewViewportDiagnostics.logLifecycle("pageFinished", host.hostActivity, view)
        if (url == "about:blank") {
            val langExtension = LocaleUtils.fileEnding
            host.wv!!.loadUrl("https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/errorSite/error_" + langExtension + ".html")
        }
        host.wv!!.evaluateJavascript("document.addEventListener(\"visibilitychange\",function (event) {event.stopImmediatePropagation();},true);", null)
        super.onPageFinished(view, url)
    }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        TouchDiagnostics.logPageLoad("Page.started", view, url)
        val scriptFilter = getAdFilter()
        if (scriptFilter != null) scriptFilter.performScript(view, url)
        super.onPageStarted(view, url, favicon)
    }

    override fun onScaleChanged(view: WebView, oldScale: Float, newScale: Float) {
        WebViewViewportDiagnostics.logScale(view, oldScale, newScale)
        super.onScaleChanged(view, oldScale, newScale)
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
        refreshController?.stopRefreshing()
        val langExtension = LocaleUtils.fileEnding
        val retryTarget = URLEncoder.encode(host.webapp!!.baseUrl, "UTF-8")
        view.loadUrl("https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/errorSite/error_" + langExtension + ".html?retry=" + retryTarget)
    }

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        if (host.urlOnFirstPageload == "") host.urlOnFirstPageload = request.url.toString()

        if (request.url.host == WebViewAssetLoader.DEFAULT_DOMAIN) {
            return host.assetLoader.shouldInterceptRequest(request.url)
        }

        if (host.webapp!!.isUseAdblock) {
            val interceptFilter = getAdFilter()
            if (interceptFilter != null) {
                return interceptFilter.shouldIntercept(view, request).resourceResponse
            }
            return super.shouldInterceptRequest(view, request)
        }
        if (host.webapp!!.isBlockThirdPartyRequests) {
            val uri = request.url
            val webapp_uri = Uri.parse(host.webapp!!.baseUrl)

            val requestHost = uri.host
            if (requestHost != null) {
                if (!requestHost.endsWith(webapp_uri.host!!)) {
                    return WebResourceResponse("text/plain", "utf-8", null)
                }
            }
        }
        return super.shouldInterceptRequest(view, request)
    }

    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
        // The warning dialog lives in SslErrorDialogHelper (refs #268,
        // step 2); the expert setting still short-circuits it there.
        host.sslErrorDialogHelper.showSslErrorDialog(view, handler, error, host.webapp!!.isIgnoreSslErrors)
    }

    override fun onLoadResource(view: WebView, url: String) {
        super.onLoadResource(view, url)

        if (DataManager.getInstance().getWebApp(host.webappID)!!.isRequestDesktop)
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
        host.hostActivity.runOnUiThread { host.setDarkModeIfNeeded() }
        val url = request.url.toString()
        val webapp = DataManager.getInstance().getWebApp(host.webappID)!!

        if (url.startsWith("tel:")) {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse(url))
            host.hostActivity.startActivity(intent)
            return true
        }
        if (url.startsWith("mailto:")) {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(url))
            host.hostActivity.startActivity(intent)
            return true
        }

        if (webapp.isOpenUrlExternal) {
            // Exact host comparison (equal or subdomain) instead of a substring check,
            // so e.g. "https://example.com.attacker.tld/" opens externally (audit finding #113/4).
            if (!staysOnBaseHost(Uri.parse(url).host, Uri.parse(webapp.baseUrl).host)) {
                view.context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                return true
            }
        }
        host.hostActivity.runOnUiThread { host.loadURL(view, url, webapp) }
        return true
    }

    companion object {
        /**
         * Exact host comparison (equal or subdomain); pure helper for
         * hermetic tests (refs #268, step 3).
         */
        internal fun staysOnBaseHost(targetHost: String?, baseHost: String?): Boolean =
            baseHost != null && targetHost != null &&
                (targetHost == baseHost || targetHost.endsWith("." + baseHost))
    }
}
