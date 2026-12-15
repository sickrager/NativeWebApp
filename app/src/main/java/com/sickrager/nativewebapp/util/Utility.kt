package com.sickrager.nativewebapp.util

import android.view.View
import android.view.ViewGroup
import android.webkit.URLUtil
import java.security.MessageDigest
import java.util.regex.Pattern

object Utility {

    @JvmStatic
    fun setViewAndChildrenEnabled(view: View, enabled: Boolean) {
        view.isClickable = enabled
        view.alpha = if (enabled) 1.0f else 0.75f

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val child = view.getChildAt(i)
                setViewAndChildrenEnabled(child, enabled)
            }
        }
    }

    @JvmStatic
    fun Assert(condition: Boolean, message: String?) {
        if (!condition) {
            throw AssertionError(message)
        }
    }

    // SHA-256 as lowercase hex. Replaces the unmaintained Hasher JitPack library;
    // the output format is identical so existing backups remain restorable (refs #153).
    @JvmStatic
    fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(value.toByteArray()).joinToString("") {
            String.format("%02x", it.toInt() and 0xFF)
        }
    }

    @JvmStatic
    fun getFileNameFromDownload(url: String?, content_disposition: String?, mime_type: String?): String? {
        var file_name: String? = null
        if (!content_disposition.isNullOrEmpty()) {
            val pattern = Pattern.compile(
                "attachment; filename=\"(.*)\"; filename\\*=UTF-8''(.*)",
                Pattern.CASE_INSENSITIVE
            )
            val m = pattern.matcher(content_disposition)
            // The ext-value is RFC 5987 encoded; decode it before using it as a file name
            // and reject anything that could escape the download directory (audit finding #113/6).
            file_name = if (m.matches()) {
                try {
                    java.net.URLDecoder.decode(m.group(2) ?: "", "UTF-8")
                } catch (ex: Exception) {
                    null
                }
            } else null
        }
        if (file_name == null || file_name.isEmpty() ||
            file_name.contains("..") || file_name.contains("/") || file_name.contains("\\")) {
            file_name = URLUtil.guessFileName(url, content_disposition, mime_type)
        }

        return file_name
    }
}
