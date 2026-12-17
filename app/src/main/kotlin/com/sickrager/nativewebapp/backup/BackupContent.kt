package com.sickrager.nativewebapp.backup

import com.google.gson.GsonBuilder
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.model.deserializer.GlobalSettingsDeserializer
import com.sickrager.nativewebapp.model.deserializer.WebAppDeserializer

/**
 * Plaintext payload of the encrypted full backup (refs #273): all web apps
 * including their per-app settings and manual order, plus the global settings
 * (user decision 18.12.2026). Serialized as JSON before BackupCrypto encrypts
 * it; the format field allows future migrations.
 */
data class BackupContent(
    val format: Int,
    val webApps: List<WebApp>,
    val globalSettings: GlobalSettings?
)

object BackupCodec {

    const val CURRENT_FORMAT = 1

    fun toJson(content: BackupContent): String {
        return GsonBuilder().disableHtmlEscaping().create().toJson(content)
    }

    fun fromJson(json: String): BackupContent {
        val gson = GsonBuilder()
            .registerTypeAdapter(WebApp::class.java, WebAppDeserializer())
            .registerTypeAdapter(GlobalSettings::class.java, GlobalSettingsDeserializer())
            .create()
        return gson.fromJson(json, BackupContent::class.java)
    }
}
