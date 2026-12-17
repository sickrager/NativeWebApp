package com.sickrager.nativewebapp.fragments.webapplist

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.WebAppSettingsActivity
import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DiagnosticLog
import com.sickrager.nativewebapp.util.FaviconUtils
import com.ernestoyaquello.dragdropswiperecyclerview.DragDropSwipeRecyclerView
import com.ernestoyaquello.dragdropswiperecyclerview.listener.OnItemDragListener
import com.ernestoyaquello.dragdropswiperecyclerview.listener.OnItemSwipeListener
import com.google.android.material.snackbar.Snackbar

class WebAppListFragment : Fragment(R.layout.fragment_web_app_list) {

    /**
     * Implemented by hosts that show the settings screen in a two-pane
     * detail pane (refs #260). Return true if the request was handled;
     * returning false makes the fragment launch WebAppSettingsActivity
     * as before.
     */
    interface SettingsOpenListener {
        fun openWebAppSettings(webappID: Int): Boolean
    }
    private lateinit var adapter: WebAppListAdapter

    private lateinit var list: DragDropSwipeRecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = WebAppListAdapter(DataManager.getInstance().displayedWebsites, requiredActivity())

        list = view.findViewById(R.id.web_app_list)
        // App-drawer-style grid: at least two columns, more on wide surfaces.
        // The column count follows the list's own width instead of the window
        // width: in two-pane mode the list pane is narrower than the screen
        // and its width is applied after this fragment's view is created
        // (refs #260, regression found in the v1.15.3 device check).
        // The provisional estimate starts from the window width so the grid
        // never begins in the two-column fallback while the list width is
        // still unknown (renewed device check of the v1.15.4 raster fix:
        // the raster visibly jumped because a zero width collapsed the span
        // count to the fallback before the first layout pass).
        list.layoutManager = GridLayoutManager(
            requiredActivity(),
            computeColumnCount(resources.displayMetrics.widthPixels, resources.displayMetrics.density)
        )
        list.adapter = adapter
        applyColumnCount()
        list.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyColumnCount() }
        list.orientation = DragDropSwipeRecyclerView.ListOrientation.VERTICAL_LIST_WITH_VERTICAL_DRAGGING
        list.dragListener = onItemDragListener
        list.swipeListener = onItemSwipeListener
    }

    /**
     * Recomputes the grid span count from the list's current pixel width.
     * Called once after view creation and again whenever the list is laid
     * out with a different size, e.g. when the two-pane mode narrows or
     * widens the list pane. Unsettled widths (zero or negative, e.g. before
     * the first layout pass or during transient window resizes) are ignored
     * so the grid never collapses to the fallback column count and back
     * (renewed device check of the v1.15.4 raster fix).
     */
    private fun applyColumnCount() {
        if (list.width <= 0) return
        val columns = computeColumnCount(list.width, resources.displayMetrics.density, currentTileTargetDp())
        val layoutManager = list.layoutManager
        if (layoutManager is GridLayoutManager && layoutManager.spanCount != columns) {
            // Diagnostic trail for device checks: every real span change is
            // logged with the list width that caused it.
            DiagnosticLog.i(
                "WebAppList",
                "spanCount " + layoutManager.spanCount + " -> " + columns +
                    " (list.width=" + list.width + "px)"
            )
            layoutManager.spanCount = columns
        }
    }

    /**
     * Tile target width in dp: 110dp on compact surfaces. When the list is
     * clearly narrower than the window (two-pane master pane, refs #302) the
     * tiles are enlarged to a 160dp target so favicons and titles get more
     * room instead of the pane gaining ever more narrow columns.
     */
    private fun currentTileTargetDp(): Float =
        if (list.width < resources.displayMetrics.widthPixels * PANE_NARROW_FRACTION) TWO_PANE_TILE_WIDTH_DP
        else COLUMN_WIDTH_DP

    fun updateWebAppList() {
        adapter.updateWebAppList()
    }

    private fun requiredActivity(): FragmentActivity {
        return requireNotNull(activity) { "WebAppListFragment is not attached to an activity." }
    }

    private val onItemSwipeListener = object : OnItemSwipeListener<WebApp> {
        override fun onItemSwiped(
            position: Int,
            direction: OnItemSwipeListener.SwipeDirection,
            item: WebApp
        ): Boolean {
            if(direction == OnItemSwipeListener.SwipeDirection.RIGHT_TO_LEFT) {
                DiagnosticLog.i("WebAppList", "onItemSwiped RIGHT_TO_LEFT: id=" + item.ID + " title=" + item.title + " sortingMode=" + DataManager.getInstance().settings.sortingMode)
                item.markInactive(requiredActivity())
                // Remove the cached favicon of the deactivated web app (resolves #250).
                FaviconUtils.deleteCache(requiredActivity(), item.ID)
                // Persist the inactive state regardless of the sorting mode:
                // saveCurrentDisplayedOrderOfWebAppsToDisk() returns early in
                // computed sorting modes (resolves #147) and would drop the change.
                DataManager.getInstance().saveWebAppData()
                saveCurrentDisplayedOrderOfWebAppsToDisk()
                updateWebAppList()

                val itemSwipedSnackBar =
                    view?.let { Snackbar.make(it, getString(R.string.x_was_removed, item.title), Snackbar.LENGTH_SHORT) }
                itemSwipedSnackBar?.setAction(getString(R.string.undo).uppercase()) {
                    DiagnosticLog.i("WebAppList", "undo swipe delete: id=" + item.ID)
                    item.isActiveEntry = true
                    DataManager.getInstance().saveWebAppData()
                    updateWebAppList()
                }
                itemSwipedSnackBar?.show()
                // The item has already been removed from display (updateWebAppList)
                // and persisted. Returning true tells the library that the app
                // handled the removal; returning false makes it call
                // removeItem(position) on the already-shrunk data set, which crashes
                // when the last tile was swiped (IndexOutOfBounds) or visually
                // removes the wrong successor otherwise (resolves #192).
                return true
            }
            if(direction == OnItemSwipeListener.SwipeDirection.LEFT_TO_RIGHT) {
                // On expanded screens the host shows the settings in its
                // two-pane detail pane; on compact screens the activity
                // is launched exactly as before (refs #260).
                if ((activity as? SettingsOpenListener)?.openWebAppSettings(item.ID) != true) {
                    val intent = Intent(
                        activity,
                        WebAppSettingsActivity::class.java
                    )
                    intent.putExtra(Const.INTENT_WEBAPPID, item.ID)
                    intent.setAction(Intent.ACTION_VIEW)
                    context?.let { ContextCompat.startActivity(it, intent, null) }
                }
                return true
            }
            return false
        }
    }

    private val onItemDragListener = object : OnItemDragListener<WebApp> {

        override fun onItemDropped(initialPosition: Int, finalPosition: Int, item: WebApp) {
            saveCurrentDisplayedOrderOfWebAppsToDisk()

        }

        override fun onItemDragged(previousPosition: Int, newPosition: Int, item: WebApp) {
        }
    }

    private fun saveCurrentDisplayedOrderOfWebAppsToDisk() {
        // In computed sorting modes the order field is not used (resolves #147).
        if (DataManager.getInstance().settings.sortingMode != Const.SORTING_MANUAL) return
        for ((i, webapp) in adapter.dataSet.withIndex()) {
            // Do not use "i" as index here, since adapter.dataSet includes only active website.
            // The DataManager's websites array contains both active and inactive websites.
            DataManager.getInstance().websites[webapp.ID].order = i
        }
        DataManager.getInstance().saveWebAppData()
    }
    companion object {
        private const val COLUMN_WIDTH_DP = 110f

        /** Tile target width in the narrowed two-pane master pane (refs #302). */
        private const val TWO_PANE_TILE_WIDTH_DP = 160f

        /**
         * A list narrower than this share of the window is a two-pane master
         * pane (the pane is at most ~40% of the window after #302); a
         * full-width compact list is at ~95%+ (refs #302).
         */
        private const val PANE_NARROW_FRACTION = 0.6f

        fun newInstance() = WebAppListFragment()

        /**
         * App-drawer-style grid: at least two columns, more on wide surfaces.
         * Width is the list's own width in pixels, so a narrow two-pane list
         * pane gets fewer columns than a full-width phone list (refs #260).
         * targetTileWidthDp widens the tiles in the two-pane master pane so
         * a wider pane produces bigger tiles instead of more narrow columns
         * (refs #302).
         */
        internal fun computeColumnCount(widthPx: Int, density: Float, targetTileWidthDp: Float = COLUMN_WIDTH_DP): Int =
            (widthPx / density / targetTileWidthDp).toInt().coerceAtLeast(2)
    }
}
