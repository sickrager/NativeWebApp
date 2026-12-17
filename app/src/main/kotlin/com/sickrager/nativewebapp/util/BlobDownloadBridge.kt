package com.sickrager.nativewebapp.util

import java.util.Base64
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * Coordinates blob: downloads that the system DownloadManager cannot handle
 * (blob URLs are browser-internal and not retrievable over HTTP, resolves #265).
 *
 * The page reads the blob via fetch()/FileReader and delivers it as a data URL
 * through a JavaScript bridge; this class owns the one-shot token that pairs a
 * page delivery with the download request that started it, validates the size
 * against the configured cap and decodes the payload.
 *
 * Pure Kotlin on purpose: the one-shot/size/decode logic is hermetically
 * testable without Android (BlobDownloadBridgeTest); the @JavascriptInterface
 * surface lives in the WebViewActivity inner class.
 */
class BlobDownloadBridge(
    private val listener: Listener,
    private val maxSizeBytes: Long = DEFAULT_MAX_BLOB_BYTES
) {

    companion object {
        // 64 MB payload cap: the FileReader result is a base64 data URL held in
        // memory (~1.37x the blob size) plus the decoded copy, so the cap keeps
        // the worst case around 150 MB of transient allocations (refs #265).
        const val DEFAULT_MAX_BLOB_BYTES: Long = 64L * 1024 * 1024

        private const val BASE64_MARKER = "base64,"
    }

    enum class Failure { INVALID_TOKEN, TOO_LARGE, INVALID_DATA }

    interface Listener {
        /** Called with the decoded payload of a successfully delivered blob. */
        fun onBlobReady(fileName: String, mimeType: String, data: ByteArray)

        /** Called for every rejected delivery; the pending request is gone afterwards. */
        fun onBlobFailed(reason: Failure)
    }

    private data class PendingDownload(val token: String, val fileName: String, val mimeType: String)

    private val pending = AtomicReference<PendingDownload?>(null)

    /**
     * Registers a pending blob download and returns the one-shot token the
     * page must present on delivery. A new begin() replaces an older pending
     * request, invalidating its token.
     */
    @Synchronized
    fun begin(fileName: String, mimeType: String): String {
        val p = PendingDownload(UUID.randomUUID().toString(), fileName, mimeType)
        pending.set(p)
        return p.token
    }

    /** Drops any pending request, e.g. when the activity is destroyed. */
    @Synchronized
    fun cancel() {
        pending.set(null)
    }

    /**
     * Consumer for the JavaScript bridge callback. Input is untrusted page
     * data: token, data URL and size must all validate, and the token is
     * consumed on the first delivery regardless of the outcome.
     */
    @Synchronized
    fun deliver(token: String?, dataUrl: String?, size: Long) {
        val p = pending.get()
        if (p == null || token == null || token != p.token) {
            listener.onBlobFailed(Failure.INVALID_TOKEN)
            return
        }
        pending.set(null)
        if (size <= 0 || size > maxSizeBytes) {
            listener.onBlobFailed(Failure.TOO_LARGE)
            return
        }
        val markerIndex = dataUrl?.indexOf(BASE64_MARKER) ?: -1
        if (dataUrl == null || markerIndex < 0) {
            listener.onBlobFailed(Failure.INVALID_DATA)
            return
        }
        val bytes = try {
            Base64.getDecoder().decode(dataUrl.substring(markerIndex + BASE64_MARKER.length))
        } catch (e: IllegalArgumentException) {
            null
        }
        if (bytes == null || bytes.size.toLong() != size) {
            listener.onBlobFailed(Failure.INVALID_DATA)
            return
        }
        listener.onBlobReady(p.fileName, p.mimeType, bytes)
    }
}
