package com.sickrager.nativewebapp.model

class Sandbox(val sIndex: Int) {

    var currentlyRegisteredWebapp: Int = -1
        private set
    private var baseUrl: String = SANDBOX_NO_BASE_URL_SET

    fun isUnoccupied(): Boolean =
        currentlyRegisteredWebapp == -1 && baseUrl == SANDBOX_NO_BASE_URL_SET

    fun isUsedByAnotherApp(webapp: WebApp): Boolean {
        if (isUnoccupied()) return false

        return currentlyRegisteredWebapp != webapp.ID || baseUrl != webapp.baseUrl
    }

    fun registerWebApp(currentlyRegisteredWebapp: Int, baseUrl: String) {
        this.currentlyRegisteredWebapp = currentlyRegisteredWebapp
        this.baseUrl = baseUrl
    }

    fun unregisterWebApp() {
        this.currentlyRegisteredWebapp = -1
        this.baseUrl = SANDBOX_NO_BASE_URL_SET
    }

    companion object {
        private const val SANDBOX_NO_BASE_URL_SET = "SANDBOX_NO_BASE_URL"
    }
}
