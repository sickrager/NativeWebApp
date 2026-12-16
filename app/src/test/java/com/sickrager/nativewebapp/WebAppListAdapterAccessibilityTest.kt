package com.sickrager.nativewebapp

import android.app.Activity
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import com.sickrager.nativewebapp.fragments.webapplist.WebAppListAdapter
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * Hermetischer Accessibility-Test für die Web-App-Kachel (resolves #251):
 * Das klickbare Kachel-Icon muss den Namen der Web-App als
 * contentDescription ankündigen, damit TalkBack keinen unbeschrifteten
 * Button ansagt.
 *
 * Die Fixture-URL nutzt die reservierte TLD .invalid (RFC 2606), dadurch
 * kann der von FaviconUtils.load() angestoßene asynchrone Abruf niemals
 * einen echten Host erreichen; die Assertions hängen nicht von seinem
 * Ergebnis ab.
 */
@RunWith(RobolectricTestRunner::class)
class WebAppListAdapterAccessibilityTest {

    private fun buildAdapterWithItem(title: String): Pair<WebAppListAdapter, WebAppListAdapter.ViewHolder> {
        val activity = Robolectric.buildActivity(Activity::class.java).get()
        val item = WebApp("https://accessibility.invalid", 99999, 0)
        item.title = title
        val adapter = WebAppListAdapter(listOf(item), activity)
        // Das Kachel-Layout loest Material-Theme-Attribute (?attr/colorSurface);
        // der plain-Activity-Kontext hat kein AppCompat/Material-Theme, daher
        // wird das App-Theme (Theme.Material3) explizit auf den Kontext gelegt.
        val themedContext = ContextThemeWrapper(activity, R.style.AppTheme)
        val itemView = LayoutInflater.from(themedContext).inflate(R.layout.web_app_list_item, null, false)
        // getViewHolder ist in der Bibliotheksbasisklasse protected und damit
        // aus dem Test nicht aufrufbar; der ViewHolder ist eine oeffentlich
        // konstruierbare verschachtelte Klasse und wird direkt instanziiert.
        return Pair(adapter, WebAppListAdapter.ViewHolder(itemView))
    }

    @Test
    fun tileIconAnnouncesWebAppName() {
        val (adapter, viewHolder) = buildAdapterWithItem("Beispiel Web-App")
        adapter.onBindViewHolder(viewHolder, 0)
        assertEquals(
            "Das Kachel-Icon muss den Namen der Web-App ankündigen",
            "Beispiel Web-App",
            viewHolder.iconView.contentDescription.toString()
        )
    }

    @Test
    fun tileIconAnnouncesUpdatedTitleAfterRebind() {
        val (adapter, viewHolder) = buildAdapterWithItem("Alter Name")
        adapter.onBindViewHolder(viewHolder, 0)
        adapter.dataSet[0].title = "Neuer Name"
        adapter.onBindViewHolder(viewHolder, 0)
        assertEquals(
            "Nach einem Rebind muss der neue Name angekündigt werden",
            "Neuer Name",
            viewHolder.iconView.contentDescription.toString()
        )
    }
}
