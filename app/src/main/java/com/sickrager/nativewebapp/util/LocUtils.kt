package com.sickrager.nativewebapp.util

import java.util.*

object LocUtils {
    val fileEnding: String
        get() = when (Locale.getDefault().language) {
            "de" -> "de"
            else -> "en"
        }
}