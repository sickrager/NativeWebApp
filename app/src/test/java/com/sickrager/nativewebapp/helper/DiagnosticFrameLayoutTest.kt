package com.sickrager.nativewebapp.helper

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Robolectric-Tests für unveränderten Child-Dispatch und Mehrfinger-Sperren (refs #351). */
@RunWith(RobolectricTestRunner::class)
class DiagnosticFrameLayoutTest {

    private lateinit var context: Context
    private lateinit var container: DiagnosticFrameLayout

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        container = DiagnosticFrameLayout(context)
    }

    private class RecordingView(context: Context) : View(context) {
        val calls = mutableListOf<String>()
        val pointerIds = mutableListOf<List<Int>>()
        var result = true

        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            calls += "child:${event.actionMasked}"
            pointerIds += (0 until event.pointerCount).map(event::getPointerId)
            return result
        }
    }

    private class RecordingParent(context: Context) : FrameLayout(context) {
        val interceptionRequests = mutableListOf<Boolean>()

        override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
            interceptionRequests += disallowIntercept
            super.requestDisallowInterceptTouchEvent(disallowIntercept)
        }
    }

    private fun addRecordingChild(): RecordingView {
        val child = RecordingView(context)
        container.addView(child, FrameLayout.LayoutParams(100, 100))
        container.layout(0, 0, 100, 100)
        child.layout(0, 0, 100, 100)
        return child
    }

    private fun dispatch(
        target: DiagnosticFrameLayout,
        action: Int,
        pointers: List<MultitouchGestureHelper.Pointer>,
        actionIndex: Int = 0
    ): Boolean {
        val event = GestureMotionEvents.obtain(action, pointers, actionIndex)
        return try {
            target.dispatchTouchEvent(event)
        } finally {
            event.recycle()
        }
    }

    private fun pointer(id: Int, x: Float = 10f, y: Float = 10f) =
        MultitouchGestureHelper.Pointer(id, x, y)

    @Test
    fun childReceivesCompleteStreamBeforeObservation() {
        val child = addRecordingChild()
        val calls = child.calls
        container.setGestureTouchHandler { _, event ->
            calls += "observer:${event.actionMasked}"
        }
        val first = pointer(7)
        val second = pointer(3, 20f, 20f)

        assertTrue(dispatch(container, MotionEvent.ACTION_DOWN, listOf(first)))
        assertTrue(
            dispatch(
                container,
                MotionEvent.ACTION_POINTER_DOWN,
                listOf(first, second),
                actionIndex = 1
            )
        )
        assertTrue(
            dispatch(
                container,
                MotionEvent.ACTION_MOVE,
                listOf(second, first)
            )
        )
        assertTrue(
            dispatch(
                container,
                MotionEvent.ACTION_POINTER_UP,
                listOf(second, first),
                actionIndex = 0
            )
        )
        assertTrue(dispatch(container, MotionEvent.ACTION_UP, listOf(first)))

        assertEquals(
            listOf(
                "child:0", "observer:0",
                "child:5", "observer:5",
                "child:2", "observer:2",
                "child:6", "observer:6",
                "child:1", "observer:1"
            ),
            calls
        )
        assertEquals(listOf(3, 7), child.pointerIds[2])
    }

    @Test
    fun falseChildResultRemainsFalseAndIsStillObserved() {
        val child = addRecordingChild()
        child.result = false
        var observed = false
        container.setGestureTouchHandler { _, _ -> observed = true }

        val result = dispatch(container, MotionEvent.ACTION_DOWN, listOf(pointer(0)))

        assertFalse(result)
        assertTrue(observed)
    }

    @Test
    fun secondFingerLocksParentUntilFinalUp() {
        val parent = RecordingParent(context)
        parent.addView(container, FrameLayout.LayoutParams(100, 100))
        addRecordingChild()
        val states = mutableListOf<Boolean>()
        container.setMultiTouchListener { active -> states += active }
        val first = pointer(0)
        val second = pointer(1, 20f, 20f)

        dispatch(container, MotionEvent.ACTION_DOWN, listOf(first))
        dispatch(
            container,
            MotionEvent.ACTION_POINTER_DOWN,
            listOf(first, second),
            actionIndex = 1
        )
        dispatch(container, MotionEvent.ACTION_MOVE, listOf(first, second))
        dispatch(
            container,
            MotionEvent.ACTION_POINTER_UP,
            listOf(first, second),
            actionIndex = 0
        )

        assertEquals(true, parent.interceptionRequests.first())
        assertEquals(true, parent.interceptionRequests.last())
        assertEquals(true, states.last())

        dispatch(container, MotionEvent.ACTION_UP, listOf(second))

        assertEquals(false, parent.interceptionRequests.last())
        assertEquals(false, states.last())
    }

    @Test
    fun refreshParentIsReleasedOnlyByHandlerAfterChildDispatch() {
        val parent = RecordingParent(context)
        parent.addView(container, FrameLayout.LayoutParams(100, 100))
        val child = addRecordingChild()
        val calls = child.calls
        var allowRefresh = false
        container.setRefreshGestureHandler { event ->
            calls += "refresh:${event.actionMasked}"
            allowRefresh
        }

        dispatch(container, MotionEvent.ACTION_DOWN, listOf(pointer(0)))
        dispatch(container, MotionEvent.ACTION_MOVE, listOf(pointer(0, 10f, 20f)))
        assertEquals(true, parent.interceptionRequests.last())

        allowRefresh = true
        dispatch(container, MotionEvent.ACTION_MOVE, listOf(pointer(0, 10f, 30f)))

        assertEquals(false, parent.interceptionRequests.last())
        assertEquals(
            listOf(
                "child:0", "refresh:0",
                "child:2", "refresh:2",
                "child:2", "refresh:2"
            ),
            calls
        )
    }

    @Test
    fun cancelReleasesParentAndResetsMultiTouchState() {
        val parent = RecordingParent(context)
        parent.addView(container, FrameLayout.LayoutParams(100, 100))
        addRecordingChild()
        val states = mutableListOf<Boolean>()
        container.setMultiTouchListener { active -> states += active }
        val pointers = listOf(pointer(0), pointer(1, 20f, 20f))

        dispatch(container, MotionEvent.ACTION_DOWN, listOf(pointers.first()))
        dispatch(container, MotionEvent.ACTION_POINTER_DOWN, pointers, actionIndex = 1)
        dispatch(container, MotionEvent.ACTION_CANCEL, pointers)

        assertEquals(false, parent.interceptionRequests.last())
        assertEquals(false, states.last())
    }
}
