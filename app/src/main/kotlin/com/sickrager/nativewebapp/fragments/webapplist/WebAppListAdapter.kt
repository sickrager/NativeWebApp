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
        applyIconSize(viewHolder)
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

    /**
     * Scales the favicon with the tile: at least the former 48dp, growing to
     * 42% of the tile width on the enlarged two-pane tiles (refs #302).
     */
    private fun applyIconSize(viewHolder: ViewHolder) {
        val apply = {
            val size = computeIconSizePx(viewHolder.itemView.width, viewHolder.itemView.resources.displayMetrics.density)
            val lp = viewHolder.iconView.layoutParams
            if (lp.width != size || lp.height != size) {
                lp.width = size
                lp.height = size
                viewHolder.iconView.layoutParams = lp
            }
        }
        if (viewHolder.itemView.width > 0) {
            apply()
        } else {
            viewHolder.iconView.post(apply)
        }
    }

    fun updateWebAppList() {
        dataSet = DataManager.getInstance().displayedWebsites
    }


    private fun openWebView(webapp: WebApp) {
        startWebView(webapp, activityOfFragment)
    }


    override fun getViewToTouchToStartDraggingItem(item: WebApp, viewHolder: ViewHolder, position: Int) = viewHolder.dragAnchor

    companion object {
        private const val ICON_MIN_DP = 48f
        private const val ICON_TILE_FRACTION = 0.42f

        /**
         * Favicon size in px: 42% of the tile width, but never smaller than
         * the former fixed 48dp. Pure helper for hermetic tests (refs #302).
         */
        internal fun computeIconSizePx(tileWidthPx: Int, density: Float): Int {
            if (density <= 0f) return 0
            val minPx = (ICON_MIN_DP * density).toInt()
            if (tileWidthPx <= 0) return minPx
            return (tileWidthPx * ICON_TILE_FRACTION).toInt().coerceAtLeast(minPx)
        }
    }
}