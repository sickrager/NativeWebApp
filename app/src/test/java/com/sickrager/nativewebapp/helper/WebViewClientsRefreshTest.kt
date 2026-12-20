package com.sickrager.nativewebapp.helper

import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.isNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner

/** Robolectric-Tests für das Beenden des Refresh-Indikators (refs #351). */
@RunWith(RobolectricTestRunner::class)
class WebViewClientsRefreshTest {

    private lateinit var host: WebViewClientsHost
    private lateinit var view: WebView
    private lateinit var refreshController: WebViewRefreshController

    @Before
    fun setUp() {
        host = mock()
        view = mock()
        refreshController = mock()
        DataManager.getInstance().settings.isShowProgressbar = false
        whenever(host.wv).thenReturn(view)
        whenever(host.currently_reloading).thenReturn(false)
    }

    @Test
    fun pageFinishedStopsRefreshing() {
        val browser = CustomBrowser(host, refreshController)

        browser.onPageFinished(view, "https://example.com")

        verify(refreshController).stopRefreshing()
    }

    @Test
    fun progressHundredStopsRefreshing() {
        val client = CustomWebChromeClient(host, refreshController)

        client.onProgressChanged(view, 100)

        verify(refreshController).stopRefreshing()
    }

    @Test
    fun intermediateProgressKeepsRefreshing() {
        val client = CustomWebChromeClient(host, refreshController)

        client.onProgressChanged(view, 50)

        verifyNoInteractions(refreshController)
    }

    @Test
    fun mainFrameErrorStopsRefreshing() {
        val webapp = mock<WebApp>()
        whenever(webapp.baseUrl).thenReturn("https://example.com")
        whenever(host.webapp).thenReturn(webapp)
        val request = mock<WebResourceRequest>()
        whenever(request.isForMainFrame).thenReturn(true)
        whenever(request.url).thenReturn(Uri.parse("https://example.com"))
        val error = mock<WebResourceError>()
        whenever(error.errorCode).thenReturn(WebViewClient.ERROR_HOST_LOOKUP)
        whenever(error.description).thenReturn("Main frame error")
        val browser = CustomBrowser(host, refreshController)

        browser.onReceivedError(view, request, error)

        verify(refreshController).stopRefreshing()
        verify(view).loadUrl(any())
    }

    @Test
    fun subFrameErrorDoesNotStopRefreshingOrReplacePage() {
        val request = mock<WebResourceRequest>()
        whenever(request.isForMainFrame).thenReturn(false)
        val browser = CustomBrowser(host, refreshController)

        browser.onReceivedError(view, request, mock<WebResourceError>())

        verifyNoInteractions(refreshController)
        verify(view, never()).loadUrl(any())
    }

    @Test
    fun defaultClientsRemainCompatibleWithoutRefreshController() {
        val browser = CustomBrowser(host)
        val chromeClient = CustomWebChromeClient(host)

        browser.onPageFinished(view, "https://example.com")
        chromeClient.onProgressChanged(view, 100)

        verify(view).evaluateJavascript(any(), isNull())
    }
}
