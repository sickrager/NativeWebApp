package com.sickrager.nativewebapp

import android.app.Dialog
import android.content.Intent
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.fragment.app.DialogFragment
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.App
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.ShortcutIconUtils
import com.sickrager.nativewebapp.util.WebViewLauncher
import com.google.android.material.snackbar.Snackbar
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.TreeMap
import java.util.regex.Pattern

enum class IconFetchResult(val index: Int) {
    FAVICON(0),
    TITLE(1),
    NEW_BASEURL(2)
}

open class ShortcutDialogFragment : DialogFragment() {

    private var webapp: WebApp? = null
    private var baseUrl: String? = null
    private var bitmap: Bitmap? = null
    private var uiFavicon: ImageView? = null
    private var uiProgressBar: CircularProgressBar? = null
    private var uiTitle: EditText? = null
    private var faviconFetcherThread: Thread? = null

    override fun onDestroy() {
        super.onDestroy()
        if (faviconFetcherThread?.isAlive == true) {
            faviconFetcherThread!!.interrupt()
            Log.d("CLEANUP", "Stopped running faviconfetcher")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Const.CODE_OPEN_FILE && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            try {
                @Suppress("DEPRECATION")
                bitmap = MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, uri)
                if (bitmap != null) applyNewBitmapToDialog()
            } catch (e: IOException) {
                NotificationUtils.showToast(requireActivity(), getString(R.string.icon_not_found), Toast.LENGTH_SHORT)
                e.printStackTrace()
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.shortcut_dialog, null)

        val dialog = AlertDialog.Builder(requireActivity())
            .setView(view)
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                addShortcutToHomeScreen(bitmap)
                dismiss()
            }
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                dismiss()
            }
            .create()

        uiTitle = view.findViewById(R.id.websiteTitle)
        uiFavicon = view.findViewById(R.id.favicon)
        uiProgressBar = view.findViewById(R.id.circularProgressBar)

        val btnCustomIcon = view.findViewById<Button>(R.id.btnCustomIcon)
        btnCustomIcon.setOnClickListener {
            uiProgressBar?.visibility = View.GONE
            uiFavicon?.visibility = View.VISIBLE

            if (uiTitle?.text?.toString() == "") setShortcutTitle(webapp?.title)

            val intent = Intent().setType("image/*").setAction(Intent.ACTION_GET_CONTENT)
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(Intent.createChooser(intent, "Select an icon"), Const.CODE_OPEN_FILE)
            } catch (e: android.content.ActivityNotFoundException) {
                NotificationUtils.showInfoSnackbar(requireActivity(), getString(R.string.no_filemanager), Snackbar.LENGTH_LONG)
                e.printStackTrace()
            }
        }
        dialog.setOnShowListener { startFaviconFetching() }

        return dialog
    }

    private fun loadBitmap(strUrl: String?): Bitmap? {
        var bmp: Bitmap? = null
        try {
            val url = URL(strUrl)
            val con = url.openConnection() as HttpURLConnection
            val inputStream = con.inputStream
            bmp = BitmapFactory.decodeStream(inputStream)
            if (bmp == null || bmp.width < Const.FAVICON_MIN_WIDTH) return null
        } catch (e: Exception) {
            bmp = null
            e.printStackTrace()
        }
        return bmp
    }

    private fun buildIconMap(url: String?): TreeMap<Int, String> {
        val foundIcons = TreeMap<Int, String>()
        if (url == null || url == "") return foundIcons
        val hostPart = url.replace("http://", "").replace("https://", "").replace("www.", "")

        // No suitable icon

        if (hostPart.startsWith("amazon."))
            foundIcons[300] = "https://upload.wikimedia.org/wikipedia/commons/d/de/Amazon_icon.png"

        if (hostPart.startsWith("paypal."))
            foundIcons[196] = "https://www.paypalobjects.com/webstatic/icon/pp196.png"

        if (hostPart.startsWith("google."))
            foundIcons[240] = "https://www.gstatic.com/images/branding/googleg/2x/googleg_standard_color_120dp.png"

        // Size does not fit
        if (hostPart.startsWith("anchor.fm"))
            foundIcons[Int.MAX_VALUE] = "https://d12xoj7p9moygp.cloudfront.net/favicon/apple-touch-icon-wave-152x152.png"

        // OEBB has a typo in its web manifest
        if (hostPart.startsWith("oebb.at"))
            foundIcons[Int.MAX_VALUE] = "https://www.oebb.at/.resources/pv-2017/themes/images/favicons/android-chrome-192x192.png"

        // Path in PWA manifest is HTTP
        if (hostPart.startsWith("oe3.orf.at"))
            foundIcons[Int.MAX_VALUE] = "https://tubestatic.orf.at/mojo/1_3/storyserver//tube/common/images/apple-icons/oe3.png"

        return foundIcons
    }

    // Seam for hermetic tests (refs #163): subclasses replace network access
    // without changing the production behaviour.
    open fun fetchDocument(url: String): Document =
        Jsoup.connect(url).ignoreHttpErrors(true).userAgent(Const.DESKTOP_USER_AGENT).followRedirects(true).get()

    open fun fetchBody(url: String): String =
        Jsoup.connect(url).ignoreContentType(true).execute().body()

    fun fetchWebappData(): Array<String?> = fetchWebappData(baseUrl)

    fun fetchWebappData(startUrl: String?): Array<String?> {
        var currentUrl = startUrl
        val result = arrayOfNulls<String>(3)
        val foundIcons = buildIconMap(startUrl)

        try {
            // Connect to the website
            var doc = fetchDocument(currentUrl!!)

            // Step 1: Check for META Redirect
            val metaTags = doc.select("meta[http-equiv=refresh]")
            if (metaTags.isNotEmpty()) {
                val metaTag = metaTags.first()!!
                val content = metaTag.attr("content")
                val pattern = Pattern.compile(".*URL\\s*=\\s*[\"']?(.*?)[\"']?$", Pattern.CASE_INSENSITIVE)
                val m = pattern.matcher(content)
                val redirectUrl = if (m.matches()) m.group(1) else null
                if (redirectUrl != null) {
                    currentUrl = redirectUrl
                    doc = fetchDocument(currentUrl!!)
                }
            }
            // Step 2: Check PWA manifest
            val manifest = doc.select("link[rel=manifest]")
            if (manifest.isNotEmpty()) {
                val mf = manifest.first()!!
                val data = fetchBody(mf.absUrl("href"))
                val json = JSONObject(data)

                try {
                    result[IconFetchResult.TITLE.index] = json.getString("name")
                    val startUrl = json.getString("start_url")
                    if (startUrl.isNotEmpty()) {
                        val manifestBaseUrl = URL(mf.absUrl("href"))
                        val flUrl = URL(manifestBaseUrl, startUrl)
                        result[IconFetchResult.NEW_BASEURL.index] = flUrl.toString()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
                try {
                    val manifestIcons: JSONArray = json.getJSONArray("icons")

                    for (i in 0 until manifestIcons.length()) {
                        val iconHref = manifestIcons.getJSONObject(i).getString("src")
                        val sizes = manifestIcons.getJSONObject(i).getString("sizes")
                        val width = ShortcutIconUtils.getWidthFromIcon(sizes)
                        val manifestBaseUrl = URL(mf.absUrl("href"))
                        val fullUrl = URL(manifestBaseUrl, iconHref)
                        foundIcons[width] = fullUrl.toString()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
            // Step 3: Fallback to PNG icons
            if (foundIcons.isEmpty()) {

                val htmlTitle = doc.select("title")
                if (htmlTitle.isNotEmpty())
                    result[IconFetchResult.TITLE.index] = htmlTitle.first()?.text()

                val icons = doc.select("link[rel=icon]")
                icons.addAll(doc.select("link[rel=shortcut icon]"))
                // If necessary, use apple icons
                if (icons.size < 3) {
                    icons.addAll(doc.select("link[rel=apple-touch-icon]"))
                    icons.addAll(doc.select("link[rel=apple-touch-icon-precomposed]"))
                }

                for (icon in icons) {
                    val iconHref = icon.absUrl("href")
                    val sizes = icon.attr("sizes")
                    if (sizes != "") {
                        val width = ShortcutIconUtils.getWidthFromIcon(sizes)
                        foundIcons[width] = iconHref
                    } else
                        foundIcons[1] = iconHref
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (foundIcons.isNotEmpty()) {
            val bestFit = foundIcons.lastEntry()
            result[IconFetchResult.FAVICON.index] = bestFit.value
        }

        return result
    }

    private fun startFaviconFetching() {

        faviconFetcherThread = Thread {
            val webappdata = fetchWebappData()
            bitmap = loadBitmap(webappdata[IconFetchResult.FAVICON.index])
            if (isAdded) {
                requireActivity().runOnUiThread {
                    applyNewBitmapToDialog()
                    setShortcutTitle(webappdata[IconFetchResult.TITLE.index])
                    applyNewBaseUrl(webappdata[IconFetchResult.NEW_BASEURL.index])
                }
            }
        }
        faviconFetcherThread!!.start()

        object : CountDownTimer(5000, 5000) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                faviconFetcherThread?.interrupt()
            }
        }.start()
    }

    private fun addShortcutToHomeScreen(bitmap: Bitmap?) {
        val intent = WebViewLauncher.createWebViewIntent(webapp!!, requireActivity())

        val icon = if (bitmap != null)
            IconCompat.createWithBitmap(bitmap)
        else
            IconCompat.createWithResource(requireActivity(), R.mipmap.nativewebapp_shortcut)

        var finalTitle = uiTitle!!.text.toString()
        if (finalTitle == "")
            finalTitle = webapp?.title ?: ""
        if ((webapp?.title ?: "") == "") {
            finalTitle = "Unknown"
        }

        if (ShortcutManagerCompat.isRequestPinShortcutSupported(requireActivity())) {

            val pinShortcutInfo = ShortcutInfoCompat.Builder(requireActivity(), finalTitle)
                .setIcon(icon)
                .setShortLabel(finalTitle)
                .setLongLabel(finalTitle)
                .setIntent(intent!!)
                .build()
            val newScId = pinShortcutInfo.id
            val scManager = App.getAppContext()!!.getSystemService(ShortcutManager::class.java)
            if (scManager.pinnedShortcuts.none { it.id == newScId }) {
                ShortcutManagerCompat.requestPinShortcut(requireActivity(), pinShortcutInfo, null)
            } else {
                NotificationUtils.showToast(requireActivity(), getString(R.string.shortcut_already_exists))
            }
        }
    }

    private fun prepareFailedUI() {
        showFailedMessage()
        if (webapp?.title != null && webapp?.title != "") {
            uiTitle?.setText(webapp?.title)
        }

        uiTitle?.requestFocus()

        uiProgressBar?.visibility = View.GONE
        uiFavicon?.visibility = View.VISIBLE
    }

    private fun showFailedMessage() {
        val title = if (webapp != null && webapp?.title != null) webapp?.title else ""
        NotificationUtils.showToast(
            requireActivity(),
            getString(R.string.icon_fetch_failed_line1, title) +
                getString(R.string.icon_fetch_failed_line2) +
                getString(R.string.icon_fetch_failed_line3)
        )
    }

    private fun setShortcutTitle(shortcutTitle: String?) {
        if (shortcutTitle != null) {
            if (shortcutTitle != "")
                uiTitle?.setText(shortcutTitle)
        } else {
            uiTitle?.setText(webapp?.title)
        }
        uiTitle?.requestFocus()
    }

    private fun applyNewBaseUrl(url: String?) {
        if (url != null) {
            webapp?.baseUrl = url
            DataManager.getInstance().saveWebAppData()
        }
    }

    private fun applyNewBitmapToDialog() {
        if (bitmap == null) {
            prepareFailedUI()
            return
        }
        uiFavicon?.setImageBitmap(bitmap)
        uiProgressBar?.visibility = View.GONE
        uiFavicon?.visibility = View.VISIBLE
    }

    companion object {
        @JvmStatic
        fun newInstance(webapp: WebApp): ShortcutDialogFragment {
            val frag = ShortcutDialogFragment()
            frag.webapp = webapp
            frag.baseUrl = webapp.baseUrl
            frag.bitmap = null
            return frag
        }
    }
}
