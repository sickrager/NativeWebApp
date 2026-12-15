package com.sickrager.nativewebapp.model

import android.util.Log
import androidx.annotation.NonNull

class SandboxManager private constructor() {

    private val sandboxes = Array(NUM_OF_SANDBOXES) { Sandbox(it) }
    var nextContainer = 0

    fun calculateNextFreeContainerId(): Int {
        if (nextContainer == NUM_OF_SANDBOXES) {
            nextContainer = 0
        }
        return nextContainer++
    }

    fun registerWebAppToSandbox(webapp: WebApp) {
        val sId = webapp.containerId
        if (sId < 0 || sId >= NUM_OF_SANDBOXES) {
            Log.e(TAG, "Invalid container id " + sId + " for web app " + webapp.title + "; not registering")
            return
        }
        sandboxes[sId].registerWebApp(webapp.ID, webapp.baseUrl)
        Log.d(TAG, "Sandbox " + webapp.containerId + " is occupied by " + webapp.title)
    }

    fun unregisterWebAppFromSandbox(sandboxId: Int) {
        if (sandboxId < 0 || sandboxId >= NUM_OF_SANDBOXES) {
            Log.e(TAG, "Invalid sandbox id " + sandboxId + "; nothing to unregister")
            return
        }
        if (!sandboxes[sandboxId].isUnoccupied()) {
            val currentlySetWebapp = DataManager.getInstance().getWebApp(sandboxes[sandboxId].currentlyRegisteredWebapp)
            sandboxes[sandboxId].unregisterWebApp()
            Log.d(TAG, "Sandbox " + sandboxId + " is left by " + (currentlySetWebapp?.title ?: "an unknown web app"))
        }
    }

    fun isSandboxUsedByAnotherApp(@NonNull webapp: WebApp): Boolean {
        val sId = webapp.containerId
        if (sId < 0 || sId >= NUM_OF_SANDBOXES) {
            return false
        }
        return sandboxes[sId].isUsedByAnotherApp(webapp)
    }

    companion object {
        private const val NUM_OF_SANDBOXES = 8
        private const val TAG = "SBX "
        private var instance: SandboxManager? = null

        // Flavour gating removed (refs #142): the sandbox manager exists in the
        // single remaining variant. The nullable return type is kept so that
        // existing callers do not need to change.
        @JvmStatic
        fun getInstance(): SandboxManager? {
            if (instance == null) instance = SandboxManager()
            return instance
        }
    }
}
