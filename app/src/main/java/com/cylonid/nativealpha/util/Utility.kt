package com.cylonid.nativealpha.util

import android.view.View
import android.view.ViewGroup
import android.webkit.URLUtil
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

    @JvmStatic
    fun getFileNameFromDownload(url: String?, content_disposition: String?, mime_type: String?): String? {
        var file_name: String? = null
        if (!content_disposition.isNullOrEmpty()) {
            val pattern = Pattern.compile(
                "attachment; filename=\"(.*)\"; filename\\*=UTF-8''(.*)",
                Pattern.CASE_INSENSITIVE
            )
            val m = pattern.matcher(content_disposition)
            file_name = if (m.matches()) m.group(2) else null
        }
        if (file_name == null) {
            file_name = URLUtil.guessFileName(url, content_disposition, mime_type)
        }

        return file_name
    }
}
