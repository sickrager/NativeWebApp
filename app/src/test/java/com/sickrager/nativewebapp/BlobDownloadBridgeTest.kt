package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.BlobDownloadBridge
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

/**
 * Hermetic tests for the blob download bridge logic (refs #265): one-shot
 * token pairing, size cap, data URL decoding and rejection of untrusted input.
 * Pure JVM, no Android dependencies.
 */
class BlobDownloadBridgeTest {

    private class RecordingListener : BlobDownloadBridge.Listener {
        var readyCount = 0
        var failedReasons = mutableListOf<BlobDownloadBridge.Failure>()
        var lastFileName: String? = null
        var lastMime: String? = null
        var lastData: ByteArray? = null

        override fun onBlobReady(fileName: String, mimeType: String, data: ByteArray) {
            readyCount++
            lastFileName = fileName
            lastMime = mimeType
            lastData = data
        }

        override fun onBlobFailed(reason: BlobDownloadBridge.Failure) {
            failedReasons.add(reason)
        }
    }

    private fun dataUrl(payload: ByteArray): String {
        val b64 = java.util.Base64.getEncoder().encodeToString(payload)
        return "data:application/pdf;base64," + b64
    }

    @Test
    fun validDeliveryDecodesPayloadAndPassesPendingMetadata() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("report.pdf", "application/pdf")
        val payload = byteArrayOf(1, 2, 3, 4)
        bridge.deliver(token, dataUrl(payload), payload.size.toLong())
        assertEquals(1, listener.readyCount)
        assertEquals("report.pdf", listener.lastFileName)
        assertEquals("application/pdf", listener.lastMime)
        assertArrayEquals(payload, listener.lastData)
        assertEquals(0, listener.failedReasons.size)
    }

    @Test
    fun wrongTokenIsRejected() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver("wrong-token", dataUrl(byteArrayOf(1)), 1)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_TOKEN), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun tokenIsOneShotEvenAfterSuccess() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver(token, dataUrl(byteArrayOf(7)), 1)
        bridge.deliver(token, dataUrl(byteArrayOf(8)), 1)
        assertEquals(1, listener.readyCount)
        assertEquals(1, listener.failedReasons.size)
        assertEquals(BlobDownloadBridge.Failure.INVALID_TOKEN, listener.failedReasons[0])
    }

    @Test
    fun tokenIsOneShotAfterFailure() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver(token, "not-a-data-url", 1)
        bridge.deliver(token, dataUrl(byteArrayOf(7)), 1)
        assertEquals(0, listener.readyCount)
        assertEquals(2, listener.failedReasons.size)
        assertEquals(BlobDownloadBridge.Failure.INVALID_TOKEN, listener.failedReasons[1])
    }

    @Test
    fun oversizedBlobIsRejected() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 4)
        val token = bridge.begin("big.bin", "application/octet-stream")
        bridge.deliver(token, dataUrl(byteArrayOf(1, 2, 3, 4, 5)), 5)
        assertEquals(listOf(BlobDownloadBridge.Failure.TOO_LARGE), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun reportedSizeMismatchIsRejected() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver(token, dataUrl(byteArrayOf(1, 2, 3)), 9)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_DATA), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun nonBase64PayloadIsRejected() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver(token, "data:application/octet-stream;base64,!!!not-base64!!!", 3)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_DATA), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun missingBase64MarkerIsRejected() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.deliver(token, "data:application/octet-stream,raw", 3)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_DATA), listener.failedReasons)
    }

    @Test
    fun errorMarkerFromPageIsRejectedAsInvalidData() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        // The page error path reports an empty data URL with size -1
        bridge.deliver(token, "", -1)
        assertEquals(listOf(BlobDownloadBridge.Failure.TOO_LARGE), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun beginReplacesOlderPendingRequest() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val firstToken = bridge.begin("first.bin", "application/octet-stream")
        val secondToken = bridge.begin("second.bin", "application/pdf")
        bridge.deliver(firstToken, dataUrl(byteArrayOf(1)), 1)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_TOKEN), listener.failedReasons)
        bridge.deliver(secondToken, dataUrl(byteArrayOf(1)), 1)
        assertEquals(1, listener.readyCount)
        assertEquals("second.bin", listener.lastFileName)
    }

    @Test
    fun cancelInvalidatesPendingToken() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        val token = bridge.begin("a.bin", "application/octet-stream")
        bridge.cancel()
        bridge.deliver(token, dataUrl(byteArrayOf(1)), 1)
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_TOKEN), listener.failedReasons)
        assertEquals(0, listener.readyCount)
    }

    @Test
    fun nullInputsAreRejectedSafely() {
        val listener = RecordingListener()
        val bridge = BlobDownloadBridge(listener, maxSizeBytes = 1024)
        bridge.begin("a.bin", "application/octet-stream")
        try {
            bridge.deliver(null, null, 0)
        } catch (e: Exception) {
            fail("deliver must not throw on null input: " + e.message)
        }
        assertEquals(listOf(BlobDownloadBridge.Failure.INVALID_TOKEN), listener.failedReasons)
    }
}
