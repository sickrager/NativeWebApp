package com.sickrager.nativewebapp.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.text.TextPaint
import android.widget.ImageView
import com.sickrager.nativewebapp.model.WebApp
import org.jsoup.Jsoup
import java.io.File
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Loads favicons for the web app list. Icons are fetched directly from the website
 * (HTML link[rel~=icon] via jsoup, falling back to /favicon.ico) and cached on
 * disk per web app ID. Until an icon is available a colored letter avatar is shown.
 */
object FaviconUtils {

    private const val CONNECT_TIMEOUT_MS = 10000
    private const val ICON_PX = 64
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    private val letterColors = listOf("#8E24AA", "#5E35B1", "#AB47BC", "#6A1B9A", "#7E57C2", "#4A148C")

    private val executor = Executors.newSingleThreadExecutor()
    private val pending: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    private val failed: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    fun cacheFile(context: Context, id: Int): File =
        File(File(context.filesDir, "favicons"), "webapp_${id}.png")

    /**
     * A cached favicon older than this TTL is re-fetched in the background
     * while the stale image keeps being shown (resolves #250).
     */
    internal const val CACHE_TTL_MS: Long = 7L * 24 * 60 * 60 * 1000

    /** True when the cached file is older than the TTL (resolves #250). */
    internal fun isStale(cache: File): Boolean =
        System.currentTimeMillis() - cache.lastModified() > CACHE_TTL_MS

    /** Removes the cached favicon of a deleted web app (resolves #250). */
    fun deleteCache(context: Context, id: Int) {
        val cache = cacheFile(context, id)
        if (cache.exists()) cache.delete()
    }

    /** Binds the favicon to the view, showing a letter avatar until one is cached. */
    fun load(webApp: WebApp, view: ImageView) {
        val context = view.context
        val cache = cacheFile(context, webApp.ID)
        val id = webApp.ID
        val cached = if (cache.exists()) BitmapFactory.decodeFile(cache.absolutePath) else null
        if (cached != null) {
            view.setImageDrawable(normalize(context, cached))
            // Stale-while-revalidate: a cached icon older than the TTL is
            // refreshed in the background; the stale image stays visible and
            // is only replaced (or kept, on failure) by the fetch result
            // (resolves #250).
            if (isStale(cache) && id !in failed && pending.add(id)) {
                executor.execute {
                    val ok = fetch(webApp, cache)
                    pending.remove(id)
                    if (!ok) {
                        failed.add(id)
                    } else {
                        view.post {
                            val bmp = BitmapFactory.decodeFile(cache.absolutePath)
                            if (bmp != null) view.setImageDrawable(normalize(view.context, bmp))
                        }
                    }
                }
            }
            return
        }
        if (cache.exists()) cache.delete()
        view.setImageDrawable(letterAvatar(context, webApp.title))
        if (id in failed || !pending.add(id)) return
        executor.execute {
            val ok = fetch(webApp, cache)
            pending.remove(id)
            if (ok) {
                view.post {
                    val bmp = BitmapFactory.decodeFile(cache.absolutePath)
                    if (bmp != null) view.setImageDrawable(normalize(view.context, bmp)) else {
                        DiagnosticLog.i("Favicon", "decode failed for id=" + id + " after successful download")
                        failed.add(id)
                    }
                }
            } else {
                failed.add(id)
            }
        }
    }

    /**
     * Re-fetches the favicon: clears any failed marker and fetches again
     * (resolves #250). The previous image stays visible and stays on disk as a
     * fallback when the fetch fails; the disk cache is only ever replaced by a
     * successful fetch.
     */
    fun refresh(webApp: WebApp, view: ImageView) {
        val id = webApp.ID
        failed.remove(id)
        if (!pending.add(id)) return
        val cache = cacheFile(view.context, id)
        executor.execute {
            val ok = fetch(webApp, cache)
            pending.remove(id)
            if (ok) {
                view.post {
                    val bmp = BitmapFactory.decodeFile(cache.absolutePath)
                    if (bmp != null) view.setImageDrawable(normalize(view.context, bmp)) else {
                        DiagnosticLog.i("Favicon", "decode failed for id=" + id + " after successful download")
                        failed.add(id)
                    }
                }
            } else {
                failed.add(id)
            }
        }
    }

    /**
     * Scales favicons that are smaller than the target display size up to that size, so
     * tiny icons (e.g. 16x16 or 32x32 pixel) fill the view like larger ones. The aspect
     * ratio is preserved; the result is center-cropped to a square of the target size.
     */
    /**
     * Normalizes a favicon to a square target without distorting it: the
     * bitmap is scaled preserving its aspect ratio and PADDED to the square
     * (contain), so wide logos keep their edges instead of being center
     * cropped (refs #302, "favicons wirken verzerrt").
     */
    internal fun normalize(context: Context, bmp: Bitmap): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val target = (ICON_PX * density).toInt().coerceAtLeast(1)
        if (bmp.width >= target && bmp.height >= target && bmp.width == bmp.height) {
            return BitmapDrawable(context.resources, bmp)
        }
        val scale = target.toFloat() / maxOf(bmp.width, bmp.height)
        val w = (bmp.width * scale).toInt().coerceAtLeast(1)
        val h = (bmp.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bmp, w, h, true)
        val out = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawBitmap(scaled, (target - w) / 2f, (target - h) / 2f, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        return BitmapDrawable(context.resources, out)
    }

    private fun fetch(webApp: WebApp, cache: File): Boolean {
        // Fetch into a temporary file and only replace the cache on success, so
        // a failing refresh keeps the previously cached icon as fallback
        // (resolves #250).
        val temp = File(cache.parentFile, cache.nameWithoutExtension + ".tmp")
        temp.delete()
        val ok = fetchAllPaths(webApp, temp)
        if (ok) {
            cache.parentFile?.mkdirs()
            if (cache.exists()) cache.delete()
            if (!temp.renameTo(cache)) {
                temp.copyTo(cache, overwrite = true)
                temp.delete()
            }
        } else {
            temp.delete()
        }
        return ok
    }

    private fun fetchAllPaths(webApp: WebApp, cache: File): Boolean {
        // Each fallback path is logged while the diagnostic log is enabled so
        // failing icon fetches can be diagnosed in the field (refs #196).
        val fromPage = fetchFromPage(webApp, cache)
        DiagnosticLog.i("Favicon", "fetchFromPage " + webApp.baseUrl + ": ok=" + fromPage)
        if (fromPage) return true
        val direct = fetchDirect(webApp, cache)
        DiagnosticLog.i("Favicon", "fetchDirect " + webApp.baseUrl + ": ok=" + direct)
        if (direct) return true
        val viaService = fetchViaIconService(webApp, cache)
        DiagnosticLog.i("Favicon", "fetchViaIconService " + webApp.baseUrl + ": ok=" + viaService)
        if (viaService) return true
        val viaGoogle = fetchViaGoogleIconService(webApp, cache)
        DiagnosticLog.i("Favicon", "fetchViaGoogleIconService " + webApp.baseUrl + ": ok=" + viaGoogle)
        return viaGoogle
    }

    /** Primary strategy: parse the site HTML for link[rel~=icon], falling back to /favicon.ico relative to the page. */
    private fun fetchFromPage(webApp: WebApp, cache: File): Boolean {
        return try {
            val doc = Jsoup.connect(webApp.baseUrl)
                .userAgent(USER_AGENT)
                .timeout(CONNECT_TIMEOUT_MS)
                .followRedirects(true)
                .get()
            var bestHref: String? = null
            var bestSize = 0
            for (link in doc.select("link[rel~=(?i)icon]")) {
                val size = link.attr("sizes").substringBefore("x").trim().toIntOrNull() ?: 0
                if (size > bestSize) {
                    bestSize = size
                    bestHref = link.attr("abs:href")
                }
            }
            if (bestHref.isNullOrBlank()) {
                bestHref = URL(URL(doc.baseUri()), "/favicon.ico").toExternalForm()
            }
            downloadImage(bestHref, cache)
        } catch (e: Exception) {
            logFetchError("fromPage " + webApp.baseUrl, e)
            false
        }
    }

    /** Fallback 1: downloads /favicon.ico directly, without fetching the HTML page. */
    private fun fetchDirect(webApp: WebApp, cache: File): Boolean {
        return try {
            downloadImage("https://" + URL(webApp.baseUrl).host + "/favicon.ico", cache)
        } catch (e: Exception) {
            logFetchError("direct " + webApp.baseUrl, e)
            false
        }
    }

    /**
     * Fallback 2: queries the DuckDuckGo icon service (icons.duckduckgo.com) as a last
     * resort for sites that block direct fetches (bot protection, no reachable icon).
     */
    private fun fetchViaIconService(webApp: WebApp, cache: File): Boolean {
        return try {
            downloadImage("https://icons.duckduckgo.com/ip3/" + URL(webApp.baseUrl).host + ".ico", cache)
        } catch (e: Exception) {
            logFetchError("iconService " + webApp.baseUrl, e)
            false
        }
    }

    /**
     * Fallback 3: queries the Google favicon service, which serves favicons as PNG
     * even for hosts where the DuckDuckGo icon service has no entry and /favicon.ico
     * is unreachable (404) or blocked (#195, e.g. kunert.de).
     */
    private fun fetchViaGoogleIconService(webApp: WebApp, cache: File): Boolean {
        return try {
            downloadImage("https://www.google.com/s2/favicons?sz=64&domain=" + URL(webApp.baseUrl).host, cache)
        } catch (e: Exception) {
            logFetchError("googleIconService " + webApp.baseUrl, e)
            false
        }
    }

    private fun downloadImage(url: String, cache: File): Boolean {
        return try {
            val bytes = Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .ignoreContentType(true)
                .timeout(CONNECT_TIMEOUT_MS)
                .execute()
                .bodyAsBytes()
            if (bytes.isEmpty()) return false
            // A 200 response is not enough: bot-protection pages return HTML and
            // BitmapFactory cannot decode .ico containers, so a fetch that cannot
            // produce a bitmap must count as a failure and let the fallback chain
            // continue (resolves #195). ICO containers with an embedded PNG are
            // unwrapped instead, because the DuckDuckGo icon service and many
            // sites deliver exactly that format.
            val storable = if (BitmapFactory.decodeByteArray(bytes, 0, bytes.size) != null) {
                bytes
            } else {
                extractPngFromIco(bytes)?.also {
                    DiagnosticLog.i("Favicon", "ICO container: extracted embedded PNG (" + it.size + " bytes) from " + url)
                }
            }
            if (storable == null) {
                DiagnosticLog.i("Favicon", "downloaded bytes are not a decodable image: " + url)
                return false
            }
            cache.parentFile?.mkdirs()
            cache.writeBytes(storable)
            true
        } catch (e: Exception) {
            logFetchError("download " + url, e)
            false
        }
    }

    /** Logs the cause of a failed fetch path so field diagnosis can distinguish HTTP errors from decode errors (refs #195/#196). */
    private fun logFetchError(path: String, e: Exception) {
        DiagnosticLog.i("Favicon", path + " failed: " + e.javaClass.simpleName + ": " + e.message)
    }

    /**
     * Extracts the largest embedded PNG from a Windows ICO container, or null
     * if the bytes are not an ICO or contain no PNG entry. Android's
     * BitmapFactory cannot decode ICO files, but modern ICOs embed the image
     * as a PNG, which is extracted here so the fetch can still succeed (#195).
     */
    internal fun extractPngFromIco(bytes: ByteArray): ByteArray? {
        // ICO header: 2 bytes reserved (0), 2 bytes type (1 = icon), 2 bytes entry count.
        if (bytes.size < 6) return null
        if (bytes[0] != 0.toByte() || bytes[1] != 0.toByte()) return null
        if (bytes[2] != 0.toByte() || bytes[3] != 1.toByte()) return null
        val count = ((bytes[5].toInt() and 0xFF) shl 8) or (bytes[4].toInt() and 0xFF)
        if (count <= 0) return null
        var best: ByteArray? = null
        var cursor = 6
        repeat(count) {
            if (cursor + 16 > bytes.size) return@repeat
            val bytesInRes = readIntLE(bytes, cursor + 8)
            val imageOffset = readIntLE(bytes, cursor + 12)
            if (imageOffset >= 0 && bytesInRes > 0 && imageOffset + bytesInRes <= bytes.size) {
                val candidate = bytes.copyOfRange(imageOffset, imageOffset + bytesInRes)
                if (candidate.size > 4 && isPngSignature(candidate)) {
                    if (best == null || candidate.size > best.size) best = candidate
                }
            }
            cursor += 16
        }
        return best
    }

    private fun isPngSignature(b: ByteArray): Boolean =
        (b[0].toInt() and 0xFF) == 0x89 && (b[1].toInt() and 0xFF) == 0x50 &&
            (b[2].toInt() and 0xFF) == 0x4E && (b[3].toInt() and 0xFF) == 0x47

    private fun readIntLE(b: ByteArray, offset: Int): Int =
        (b[offset].toInt() and 0xFF) or
            ((b[offset + 1].toInt() and 0xFF) shl 8) or
            ((b[offset + 2].toInt() and 0xFF) shl 16) or
            ((b[offset + 3].toInt() and 0xFF) shl 24)

    private fun letterAvatar(context: Context, title: String): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val size = (ICON_PX * density).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val circle = Paint(Paint.ANTI_ALIAS_FLAG)
        circle.color = Color.parseColor(letterColors[Math.abs(title.hashCode()) % letterColors.size])
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, circle)
        val letter = if (title.isNotEmpty()) title[0].uppercaseChar().toString() else "?"
        val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = size * 0.45f
            textAlign = Paint.Align.CENTER
        }
        val baseline = size / 2f - (text.descent() + text.ascent()) / 2f
        canvas.drawText(letter, size / 2f, baseline, text)
        return BitmapDrawable(context.resources, bmp)
    }
}
