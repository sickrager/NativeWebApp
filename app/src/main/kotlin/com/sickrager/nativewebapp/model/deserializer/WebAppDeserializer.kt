package com.sickrager.nativewebapp.model.deserializer

import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.lang.reflect.Type

class WebAppDeserializer : JsonDeserializer<WebApp> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): WebApp {
        val obj = json.asJsonObject
        val webapp = Gson().fromJson(obj, WebApp::class.java)
        patchIsolationFlag(webapp, obj)
        patchDataVersion1500(webapp, obj)
        return webapp
    }

    /**
     * Web apps persisted before the per-app sandbox switch existed must stay isolated.
     * Gson leaves a missing boolean at its JVM default (false), so old or null values are
     * restored explicitly. Explicit true and false values are preserved (refs #372).
     */
    private fun patchIsolationFlag(webapp: WebApp, obj: JsonObject) {
        val key = "isUseIsolatedProfile"
        if (!obj.has(key) || obj.get(key).isJsonNull) {
            webapp.isUseIsolatedProfile = true
        }
    }

    /**
     *  With release v1.5.0 (code 1500), we added the array "adBlockSettings" to WebApp.
    If the value in JSON string is null, we set an empty array for usual web apps and the default adblock provider for the global web app.
     */
    private fun patchDataVersion1500(webapp: WebApp, obj: JsonObject) {
        var adblockKeyPresent = false

        val parsedAdblockSettings =
            if (obj.has("adBlockSettings") && obj.get("adBlockSettings").isJsonArray) {
                val array = obj.getAsJsonArray("adBlockSettings")
                adblockKeyPresent = true
                array.mapNotNull { item ->
                    try {
                        val configObj = item.asJsonObject
                        val label = configObj.get("label")?.asString ?: return@mapNotNull null
                        val value = configObj.get("value")?.asString ?: return@mapNotNull null
                        AdblockConfig(label, value)
                    } catch (e: Exception) {
                        null // Skip malformed entries
                    }
                }
            } else {
                emptyList()
            }

        webapp.adBlockSettings = parsedAdblockSettings.toMutableList()
        if (webapp.ID == Int.MAX_VALUE && !adblockKeyPresent) {
            webapp.adBlockSettings = Const.getDefaultAdBlockConfig()
        }
        webapp.adBlockSettings = webapp.adBlockSettings.take(8).toMutableList()
    }
}