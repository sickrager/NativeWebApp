package com.sickrager.nativewebapp.helper

import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.google.android.material.snackbar.Snackbar
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.util.BlobDownloadBridge
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.Utility
import org.json.JSONObject

/**
 * Owns the complete download logic of the WebView screen (refs #268, step 1
 * of the WebViewActivity split; extracted verhaltenneutral from the former
 * monolith): DownloadManager requests, the PDF viewer intent, MediaStore
 * persistence of blob: downloads and the NativeWebAppBlob JS bridge
 * (resolves #265). Used by the single WebViewActivity after the profile
 * migration removed all generated activity copies (refs #246).
 */
class WebViewDownloadHelper(
    private val activity: Activity,
    private val getWebView: () -> WebView?,
    private val isJsAllowed: () -> Boolean
) {

    // Coordinates blob: downloads that the DownloadManager cannot fetch
    // (resolves #265); the page delivers the payload via BlobDownloadJavascriptInterface.
    val bridge = BlobDownloadBridge(
        object : BlobDownloadBridge.Listener {
            override fun onBlobReady(fileName: String, mimeType: String, data: ByteArray) {
                activity.runOnUiThread { if (!activity.isFinishing) saveBlobToDownloads(fileName, mimeType, data) }
            }

            override fun onBlobFailed(reason: BlobDownloadBridge.Failure) {
                activity.runOnUiThread {
                    if (!activity.isFinishing) NotificationUtils.showInfoSnackbar(
                        activity, activity.getString(R.string.file_download_failed), Snackbar.LENGTH_SHORT
                    )
                }
            }
        }
    )

    /**
     * Exposed to page JS under the name NativeWebAppBlob; only this method
     * is visible (targetSdk >= 17 restricts interfaces to @JavascriptInterface).
     */
    private class BlobDownloadJavascriptInterface(private val bridge: BlobDownloadBridge) {
        @JavascriptInterface
        fun deliver(token: String?, dataUrl: String?, size: Long) {
            bridge.deliver(token, dataUrl, size)
        }
    }

    /** JS bridge object to register via WebView.addJavascriptInterface. */
    fun createJavascriptInterface(): Any = BlobDownloadJavascriptInterface(bridge)

    fun startDownload(dl_url: String?, userAgent: String?, contentDisposition: String?, mimeType: String?) {
        // Extracted from the DownloadListener so that the context menu can reuse it (resolves #19)
        if ("application/pdf" == mimeType) {
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(dl_url)
            // Without an installed PDF viewer the intent throws an
            // ActivityNotFoundException and crashes the app (resolves #267).
            try {
                activity.startActivity(i)
            } catch (e: ActivityNotFoundException) {
                NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.no_pdf_viewer), Snackbar.LENGTH_SHORT)
            }
        } else {
            if (dl_url != null && dl_url != "") {
                if (dl_url.startsWith("blob:")) {
                    // blob: URLs are browser-internal and cannot be fetched over
                    // HTTP; the old prefix-stripping produced silent dead-end
                    // downloads (resolves #265). The blob is read inside the page
                    // via fetch()/FileReader and saved through MediaStore.
                    if (!isJsAllowed()) {
                        NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.blob_download_requires_js), Snackbar.LENGTH_SHORT)
                        return
                    }
                    downloadBlob(dl_url, contentDisposition, mimeType)
                    return
                }
                var request: DownloadManager.Request? = null
                try {
                    request = DownloadManager.Request(Uri.parse(dl_url))
                } catch (ex: Exception) {
                    NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.file_download), Snackbar.LENGTH_SHORT)
                }
                // Uri.parse failed (malformed or unsupported scheme); abort instead of crashing (resolves #3)
                if (request == null) {
                    return
                }
                val file_name = Utility.getFileNameFromDownload(dl_url, contentDisposition, mimeType)
                request.setMimeType(mimeType)
                // Authenticated downloads need the cookies of the profile assigned
                // to this WebView, not those of the default profile (refs #246).
                val cookie = WebViewProfileHelper.cookieManagerFor(getWebView()).getCookie(dl_url)
                if (cookie != null) {
                    request.addRequestHeader("cookie", cookie)
                }
                request.addRequestHeader("User-Agent", userAgent)
                request.setTitle(file_name)
                request.allowScanningByMediaScanner()
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, file_name)
                val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager?
                // No storage permission needed since Android 10 (minSdk 37, resolves #30)
                if (dm != null) {
                    dm.enqueue(request)
                    NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.file_download), Snackbar.LENGTH_SHORT)
                }
            }
        }
    }

    fun downloadBlob(blobUrl: String, contentDisposition: String?, mimeType: String?) {
        val fileName = Utility.getFileNameFromDownload(blobUrl, contentDisposition, mimeType) ?: "download"
        val mime = if (mimeType.isNullOrEmpty()) "application/octet-stream" else mimeType
        val token = bridge.begin(fileName, mime)
        val script = buildBlobFetchScript(token, BlobDownloadBridge.DEFAULT_MAX_BLOB_BYTES, blobUrl)
        getWebView()?.evaluateJavascript(script, null)
    }

    fun saveBlobToDownloads(fileName: String, mimeType: String, data: ByteArray) {
        try {
            val resolver = activity.contentResolver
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
            NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.download_saved), Snackbar.LENGTH_SHORT)
        } catch (e: Exception) {
            Log.e("DOWNLOAD", "blob download failed", e)
            NotificationUtils.showInfoSnackbar(activity, activity.getString(R.string.file_download_failed), Snackbar.LENGTH_SHORT)
        }
    }

    companion object {
        // Reads a blob: URL inside the page and delivers the payload as a base64
        // data URL through the NativeWebAppBlob JS bridge (resolves #265). The
        // placeholders are filled by buildBlobFetchScript().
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
})();
"""

        /**
         * Fills the fetch script placeholders; pure helper for hermetic tests
         * (refs #268). The URL is JSON-quoted; Kotlin replace does not
         * evaluate $ patterns in the replacement (rule 42 concerns JS replace).
         */
        internal fun buildBlobFetchScript(token: String, maxBytes: Long, url: String): String =
            BLOB_FETCH_SCRIPT
                .replace("__TOKEN__", token)
                .replace("__MAX_BYTES__", maxBytes.toString())
                .replace("__URL__", JSONObject.quote(url))
    }
}
