package com.sickrager.nativewebapp.helper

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
}
