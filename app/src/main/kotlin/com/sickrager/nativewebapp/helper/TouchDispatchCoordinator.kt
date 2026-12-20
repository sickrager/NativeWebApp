package com.sickrager.nativewebapp.helper

/**
 * Verbindet einen persistenten mit einem austauschbaren Touch-Handler (refs #343).
 *
 * Der persistente Handler behält Vorrang. Konsumiert er ein Ereignis, wird der
 * externe Handler nicht aufgerufen. Andernfalls bleibt dessen Ergebnis erhalten.
 * Die Klasse ist bewusst frei von Android-Abhängigkeiten und damit hermetisch
 * testbar. Alle Aufrufe erfolgen wie bei View.OnTouchListener auf dem UI-Thread.
 */
class TouchDispatchCoordinator<T> {

    private var persistentHandler: ((T) -> Boolean)? = null
    private var externalHandler: ((T) -> Boolean)? = null

    fun setPersistentHandler(handler: ((T) -> Boolean)?) {
        persistentHandler = handler
    }

    fun setExternalHandler(handler: ((T) -> Boolean)?) {
        externalHandler = handler
    }

    fun dispatch(event: T): Boolean {
        if (persistentHandler?.invoke(event) == true) {
            return true
        }
        return externalHandler?.invoke(event) == true
    }
}
