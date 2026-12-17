package com.sickrager.nativewebapp.activities;

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import com.sickrager.nativewebapp.BuildConfig
import com.sickrager.nativewebapp.databinding.NewsActivityBinding
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.util.LocaleUtils


class NewsActivity : AppCompatActivity(), View.OnTouchListener {

    private lateinit var binding: NewsActivityBinding

    inner class WebAppInterface {
        @JavascriptInterface
        fun onOkButtonPressed() {
            DataManager.getInstance().eulaData = true
            DataManager.getInstance().lastShownUpdate = BuildConfig.VERSION_CODE
            finish()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = NewsActivityBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.newsContent.settings.javaScriptEnabled = true
        binding.newsContent.isLongClickable = false
        binding.newsContent.webChromeClient = WebChromeClient()

        onBackPressedDispatcher.addCallback(this) {}
        setText()
    }

    private fun setText() {
        val fileId = intent.extras?.getString("text") ?: "latestUpdate"

        binding.newsContent.loadUrl("file:///android_asset/news/" + fileId + "_" + LocaleUtils.fileEnding + ".html")
        binding.newsContent.addJavascriptInterface(WebAppInterface(), "NAlpha")
        val hideEula = DataManager.getInstance().eulaData;

        // The published variant is the former extendedGithub flavour, so the
        // LiberaPay section stays visible (refs #142).
        binding.newsContent.webViewClient = NewsWebViewClient(
            hideEula = hideEula,
            showForkNotice = true
        )
    }

    override fun onTouch(p0: View?, p1: MotionEvent?): Boolean {
        return false
    }

}

private class NewsWebViewClient(val hideEula: Boolean, val showForkNotice: Boolean) :
    WebViewClient() {
    override fun onPageFinished(view: WebView, url: String) {
        if (showForkNotice) {
            view.evaluateJavascript("showById('nonGp')", null)
        }
        if (hideEula) {
            // The EULA is already accepted: the OK button moves up and sits
            // directly below the news list instead of below the fork notice
            // (#301). On the first run the button stays below the EULA so the
            // consent flow is unchanged.
            view.evaluateJavascript(
                "(function(){var u=document.querySelector('#update');" +
                    "var b=document.querySelector('.button-wrapper');" +
                    "if(u&&b){u.after(b);}})();", null)
            view.evaluateJavascript("hideById('eula')", null)
        }
    }

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
        return true
    }

}