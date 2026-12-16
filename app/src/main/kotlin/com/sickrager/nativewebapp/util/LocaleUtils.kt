package com.sickrager.nativewebapp.util

import java.util.*


object LocaleUtils {
    @JvmStatic
    val fileEnding: String
        get() = when (Locale.getDefault().language) {
            "de" -> "de"
            "es" -> "es"
            "pt" -> "pt"
            "hu" -> "hu"
            "sl" -> "sl"
            "hr" -> "hr"
            "sk" -> "sk"
            "cs" -> "cs"
            "it" -> "it"
            "fr" -> "fr"
            "uk" -> "uk"
            else -> "en"
        }
}

// refs #231: no-op comment to re-trigger CI after transient failure (rule 18)
