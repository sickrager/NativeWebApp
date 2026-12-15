package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.FaviconUtils
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Hermetic tests for the ICO-to-PNG extraction (refs #195): the extractor
 * reads the container header, picks the largest embedded PNG entry and
 * rejects non-ICO payloads.
 */
class FaviconIcoExtractionTest {

    private fun ico(vararg entries: Triple<Int, Int, ByteArray>): ByteArray {
        // 6-byte header (reserved 0, type 1, count), then 16-byte dir entries
        val dir = ByteArray(6 + entries.size * 16)
        dir[3] = 1
        dir[4] = entries.size.toByte()
        var cursor = 6
        var payloadOffset = dir.size
        val payloads = ArrayList<ByteArray>()
        for ((width, _, payload) in entries) {
            dir[cursor] = width.toByte()
            writeIntLE(dir, cursor + 8, payload.size)
            writeIntLE(dir, cursor + 12, payloadOffset)
            payloads.add(payload)
            payloadOffset += payload.size
            cursor += 16
        }
        val out = ByteArray(dir.size + payloads.sumOf { it.size })
        dir.copyInto(out, 0)
        var offset = dir.size
        for (p in payloads) {
            p.copyInto(out, offset)
            offset += p.size
        }
        return out
    }

    private fun writeIntLE(b: ByteArray, offset: Int, value: Int) {
        b[offset] = (value and 0xFF).toByte()
        b[offset + 1] = ((value shr 8) and 0xFF).toByte()
        b[offset + 2] = ((value shr 16) and 0xFF).toByte()
        b[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun pngBytes(size: Int): ByteArray {
        val head = byteArrayOf((-119).toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte())
        return head + ByteArray(size - head.size) { 0x11.toByte() }
    }

    @Test
    fun extractsLargestEmbeddedPng() {
        val small = pngBytes(40)
        val large = pngBytes(120)
        val ico = ico(Triple(16, 16, small), Triple(48, 48, large))
        assertArrayEquals(large, FaviconUtils.extractPngFromIco(ico))
    }

    @Test
    fun returnsNullForNonIcoPayload() {
        assertNull(FaviconUtils.extractPngFromIco("<html>not an icon</html>".toByteArray()))
        assertNull(FaviconUtils.extractPngFromIco(ByteArray(0)))
    }

    @Test
    fun returnsNullForIcoWithoutPngEntry() {
        val bmpEntry = ByteArray(64) { 0x7F.toByte() }
        assertNull(FaviconUtils.extractPngFromIco(ico(Triple(32, 32, bmpEntry))))
    }
}
