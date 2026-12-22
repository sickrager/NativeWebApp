package com.sickrager.nativewebapp.helper

import android.app.Activity
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.sickrager.nativewebapp.R

/**
 * Owns the SSL error warning dialog of the WebView screen (refs #268, step 2
 * of the WebViewActivity split; extracted behavior-neutrally from the former
 * onReceivedSslError callback): the warning lists the concrete certificate
 * problem and the affected page (resolves #5, upstream #37/#43) and lets the
 * user cancel or load anyway. The expert setting to ignore SSL errors is
 * passed by the caller and still short-circuits the dialog here. Used by the
 * single WebViewActivity after the profile migration (refs #246).
 */
class SslErrorDialogHelper(private val activity: Activity) {

    fun showSslErrorDialog(view: WebView, handler: SslErrorHandler, error: SslError, ignoreSslErrors: Boolean) {
        // This option is hidden in "expert settings"
        if (ignoreSslErrors) {
            handler.proceed()
            return
        }

        val builder = AlertDialog.Builder(activity)

        var message = activity.getString(R.string.ssl_error_msg_line1) + " "
        for (detailResId in errorDetailResIds(error.primaryError)) {
            message += activity.getString(detailResId) + "\n"
        }
        // Name the affected page explicitly; users repeatedly mistook this warning for a
        // certificate problem of the app itself (resolves #5, upstream #37/#43)
        message += activity.getString(R.string.ssl_error_affected_page) + " " + (view.url ?: "") + "\n"
        message += activity.getString(R.string.ssl_error_msg_line2) + "\n"

        builder.setTitle(activity.getString(R.string.ssl_error_title))
        builder.setMessage(message)
        builder.setIcon(android.R.drawable.ic_dialog_alert)
        builder.setPositiveButton(activity.getString(android.R.string.cancel)) { _, _ -> handler.cancel() }
        builder.setNegativeButton(activity.getString(R.string.load_anyway)) { _, _ -> handler.proceed() }
        val dialog = builder.create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(activity, android.R.color.holo_red_dark))
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(activity, android.R.color.holo_green_dark))
    }

    companion object {
        /**
         * Maps the primary SSL error code to its detail message string; pure
         * helper for hermetic tests (refs #268, step 2). Unknown codes produce
         * no detail line, exactly like the former when-branch.
         */
        internal fun errorDetailResIds(primaryError: Int): List<Int> = when (primaryError) {
            SslError.SSL_UNTRUSTED -> listOf(R.string.ssl_error_unknown_authority)
            SslError.SSL_EXPIRED -> listOf(R.string.ssl_error_expired)
            SslError.SSL_IDMISMATCH -> listOf(R.string.ssl_error_id_mismatch)
            SslError.SSL_NOTYETVALID -> listOf(R.string.ssl_error_notyetvalid)
            else -> emptyList()
        }
    }
}
