package com.sickrager.nativewebapp.helper

import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import java.net.URI
import java.net.URISyntaxException

/**
 * Reine Entscheidungslogik für das Bild-Contextmenü (refs #389).
 * Die Android-Typkonstanten werden als Parameter übergeben, damit diese
 * Logik ohne Android-Abhängigkeiten hermetisch getestet werden kann.
 */
object ImageHitTestHelper {

    fun imageUrl(
        type: Int?,
        extra: String?,
        imageType: Int,
        srcImageAnchorType: Int
    ): String? =
        if (type == imageType || type == srcImageAnchorType) {
            extra?.takeIf { it.isNotBlank() }
        } else {
            null
        }

    /** Liest die DOM-Fallback-URL aus dem von evaluateJavascript gelieferten JSON. */
    fun domImageUrl(result: String?): String? {
        val obj = if (result.isNullOrBlank()) null else parseObject(result)
        val value = obj?.get("fallbackImageUrl")
        val url = if (value != null && value.isJsonPrimitive && value.asJsonPrimitive.isString) {
            value.asString.trim()
        } else {
            ""
        }
        return httpUrlOrNull(url)
    }

    private fun httpUrlOrNull(url: String): String? {
        if (url.isBlank()) return null
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            null
        }
        val scheme = uri?.scheme
        val validScheme = scheme.equals("http", ignoreCase = true) ||
            scheme.equals("https", ignoreCase = true)
        return if (validScheme && !uri?.rawAuthority.isNullOrBlank()) url else null
    }

    private fun parseObject(result: String): JsonObject? = try {
        val root = JsonParser.parseString(result)
        when {
            root.isJsonObject -> root.asJsonObject
            root.isJsonPrimitive && root.asJsonPrimitive.isString ->
                JsonParser.parseString(root.asString).asJsonObject
            else -> null
        }
    } catch (_: JsonParseException) {
        null
    } catch (_: IllegalStateException) {
        null
    }
}
