package com.sickrager.nativewebapp.fragments.webapplist

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.transition.Visibility
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat.startActivity
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.WebAppSettingsActivity
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.FaviconUtils
import com.sickrager.nativewebapp.util.WebViewLauncher.startWebView
import com.ernestoyaquello.dragdropswiperecyclerview.DragDropSwipeAdapter
import com.google.android.material.internal.VisibilityAwareImageButton
import com.google.android.material.snackbar.Snackbar
import java.util.ArrayList

class WebAppListAdapter(dataSet: List<WebApp> = emptyList(), private val activityOfFragment: Activity)
    : DragDropSwipeAdapter<WebApp, WebAppListAdapter.ViewHolder>(dataSet) {

    class ViewHolder(webAppLayout: View) : DragDropSwipeAdapter.ViewHolder(webAppLayout) {
        val dragAnchor : ImageView = itemView.findViewById(R.id.dragAnchor)
        val titleView: TextView = itemView.findViewById(R.id.btnWebAppTitle)
        val iconView: ImageView = itemView.findViewById(R.id.webAppIcon)
    }

    override fun getViewHolder(itemView: View) = ViewHolder(itemView)
    override fun onBindViewHolder(item: WebApp, viewHolder: ViewHolder, position: Int) {
        viewHolder.titleView.text = item.title
        // TalkBack: das klickbare Kachel-Icon muss den Namen der Web-App
        // ankündigen, kein unbeschrifteter Button (resolves #251).
        viewHolder.iconView.contentDescription = item.title
        FaviconUtils.load(item, viewHolder.iconView)
        // Dragging is only possible in manual sorting mode; the handle is hidden
        // otherwise because the displayed order is computed (resolves #147).
        viewHolder.dragAnchor.visibility =
            if (DataManager.getInstance().settings.sortingMode == Const.SORTING_MANUAL) View.VISIBLE else View.INVISIBLE
        viewHolder.titleView.setOnClickListener {
            openWebView(item)
        }
        viewHolder.iconView.setOnClickListener {
            openWebView(item)
        }
        viewHolder.titleView.setOnLongClickListener {
            FaviconUtils.refresh(item, viewHolder.iconView)
            Snackbar.make(it, R.string.favicon_refresh_started, Snackbar.LENGTH_SHORT).show()
            true
        }
    }

    fun updateWebAppList() {
        dataSet = DataManager.getInstance().displayedWebsites
    }


    private fun openWebView(webapp: WebApp) {
        startWebView(webapp, activityOfFragment)
    }


    override fun getViewToTouchToStartDraggingItem(item: WebApp, viewHolder: ViewHolder, position: Int) = viewHolder.dragAnchor

}