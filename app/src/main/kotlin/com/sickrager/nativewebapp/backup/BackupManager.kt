package com.sickrager.nativewebapp.backup

import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.DiagnosticLog

/**
 * Executes the encrypted full backup on top of the core from PR #312
 * (refs #273): builds the plaintext payload from the current data and
 * applies an imported backup. UI stays in SettingsActivity.
 */
object BackupManager {

    /** All active web apps (including per-app settings and order) plus the global settings. */
    fun buildExportPayload(): String {
        val data = DataManager.getInstance()
        val content = BackupContent(
            BackupCodec.CURRENT_FORMAT,
            data.activeWebsites,
            data.settings
        )
        return BackupCodec.toJson(content)
    }

    /** Encrypts the current state with the user password (Argon2id + AES-256-GCM). */
    fun encryptCurrentState(password: CharArray): ByteArray {
        val payload = buildExportPayload().toByteArray(Charsets.UTF_8)
        return BackupCrypto.encrypt(payload, password)
    }

    /**
     * Decrypts an imported backup and applies it. Every web app from the file
     * becomes a NEW entry (user decision 18.12.2026): fresh ID, order appended
     * after the current last position, collision titles get a numbered suffix.
     * Global settings from the file replace the current ones.
     * @return number of imported web apps
     */
    fun importFromEncrypted(payload: ByteArray, password: CharArray): Int {
        val json = String(BackupCrypto.decrypt(payload, password), Charsets.UTF_8)
        val content = BackupCodec.fromJson(json)
        return importFromContent(content)
    }

    /**
     * Copy settings for an imported app and transfer per-app isolation explicitly.
     * This import-specific path avoids changing copySettings, which is also used by the
     * global template and must not overwrite the isolation flag of an existing app.
     */
    internal fun copySettingsForImport(newApp: WebApp, source: WebApp) {
        newApp.copySettings(source)
        newApp.isUseIsolatedProfile = source.isUseIsolatedProfile
    }

    fun importFromContent(content: BackupContent): Int {
        val data = DataManager.getInstance()
        val existingBaseUrls = HashSet<String>()
        val existingTitles = HashSet<String>()
        var nextOrder = 0
        for (app in data.websites) {
            if (app.isActiveEntry) {
                existingBaseUrls.add(app.baseUrl)
                existingTitles.add(app.title)
                if (app.order > nextOrder) nextOrder = app.order
            }
        }
        val incoming = content.webApps.map { ImportCandidate(it.baseUrl, it.title, it.order) }
        val plan = BackupImportPlanner.plan(existingBaseUrls, existingTitles, incoming)
        var imported = 0
        for ((index, planned) in plan.withIndex()) {
            val source = content.webApps[index]
            val newApp = WebApp(source.baseUrl, data.incrementedID)
            newApp.title = planned.finalTitle
            copySettingsForImport(newApp, source)
            nextOrder += 1
            newApp.order = nextOrder
            data.addWebsite(newApp)
            imported += 1
        }
        content.globalSettings?.let { data.settings = it }
        DiagnosticLog.i("BackupManager", "importFromContent: imported " + imported + " web apps (" + plan.count { it.isCollision } + " collisions)")
        return imported
    }

}
