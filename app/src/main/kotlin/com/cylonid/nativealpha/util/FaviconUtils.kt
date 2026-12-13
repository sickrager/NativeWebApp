package com.cylonid.nativealpha.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.text.TextPaint
import android.widget.ImageView
import com.cylonid.nativealpha.model.WebApp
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

    /** Binds the favicon to the view, showing a letter avatar until one is cached. */
    fun load(webApp: WebApp, view: ImageView) {
        val context = view.context
        val cache = cacheFile(context, webApp.ID)
        val id = webApp.ID
        val cached = if (cache.exists()) BitmapFactory.decodeFile(cache.absolutePath) else null
        if (cached != null) {
            view.setImageBitmap(cached)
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
                    if (bmp != null) view.setImageBitmap(bmp) else failed.add(id)
                }
            } else {
                failed.add(id)
            }
        }
    }

    /** Re-fetches the favicon: clears the disk cache and any failed marker, then loads again. */
    fun refresh(webApp: WebApp, view: ImageView) {
        val id = webApp.ID
        val cache = cacheFile(view.context, id)
        if (cache.exists()) cache.delete()
        failed.remove(id)
        load(webApp, view)
    }

    private fun fetch(webApp: WebApp, cache: File): Boolean {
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
            val bytes = Jsoup.connect(bestHref)
                .userAgent(USER_AGENT)
                .ignoreContentType(true)
                .timeout(CONNECT_TIMEOUT_MS)
                .execute()
                .bodyAsBytes()
            if (bytes.isEmpty()) return false
            cache.parentFile?.mkdirs()
            cache.writeBytes(bytes)
            true
        } catch (e: Exception) {
            false
        }
    }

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
