package com.sickrager.nativewebapp.lib

// Credits to SO user ban-geo-engineering https://stackoverflow.com/users/1617737/ban-geoengineering
// https://stackoverflow.com/questions/46370836/android-movable-draggable-floating-action-button-fab
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MovableFloatingActionButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FloatingActionButton(context, attrs, defStyleAttr), View.OnTouchListener {

    private var downRawX = 0f
    private var downRawY = 0f
    private var dX = 0f
    private var dY = 0f

    init {
        setOnTouchListener(this)
    }

    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        val layoutParams = view.layoutParams as ViewGroup.MarginLayoutParams

        val action = motionEvent.action
        return when (action) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = motionEvent.rawX
                downRawY = motionEvent.rawY
                dX = view.x - downRawX
                dY = view.y - downRawY
                true // Consumed
            }
            MotionEvent.ACTION_MOVE -> {
                val viewWidth = view.width
                val viewHeight = view.height

                val viewParent = view.parent as View
                val parentWidth = viewParent.width
                val parentHeight = viewParent.height

                var newX = motionEvent.rawX + dX
                newX = maxOf(newX, layoutParams.leftMargin.toFloat()) // Don't allow the FAB past the left hand side of the parent
                newX = minOf(newX, (parentWidth - viewWidth - layoutParams.rightMargin).toFloat()) // Don't allow the FAB past the right hand side of the parent

                var newY = motionEvent.rawY + dY
                newY = maxOf(newY, layoutParams.topMargin.toFloat()) // Don't allow the FAB past the top of the parent
                newY = minOf(newY, (parentHeight - viewHeight - layoutParams.bottomMargin).toFloat()) // Don't allow the FAB past the bottom of the parent

                view.animate()
                    .x(newX)
                    .y(newY)
                    .setDuration(0)
                    .start()
                true // Consumed
            }
            MotionEvent.ACTION_UP -> {
                val upRawX = motionEvent.rawX
                val upRawY = motionEvent.rawY

                val upDX = upRawX - downRawX
                val upDY = upRawY - downRawY

                val clicked = Math.abs(upDX) < CLICK_DRAG_TOLERANCE && Math.abs(upDY) < CLICK_DRAG_TOLERANCE
                if (clicked) { // A click
                    performClick()
                } else { // A drag
                    true // Consumed
                }
            }
            else -> super.onTouchEvent(motionEvent)
        }
    }

    companion object {
        // Often, there will be a slight, unintentional, drag when the user taps the FAB, so we need to account for this.
        private const val CLICK_DRAG_TOLERANCE = 10f
    }
}
