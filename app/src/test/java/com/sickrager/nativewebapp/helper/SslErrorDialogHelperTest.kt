package com.sickrager.nativewebapp.helper

import android.net.http.SslError
import com.sickrager.nativewebapp.R
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hermetic tests for the SSL error detail mapping of SslErrorDialogHelper
 * (refs #268, step 2): every primary error code must map to exactly the one
 * detail string the former when-branch appended, unknown codes to none.
 * Pure JVM; the SslError codes are compile-time constants.
 */
class SslErrorDialogHelperTest {

    @Test
    fun untrustedMapsToAuthorityDetail() {
        assertEquals(
            listOf(R.string.ssl_error_unknown_authority),
            SslErrorDialogHelper.errorDetailResIds(SslError.SSL_UNTRUSTED)
        )
    }

    @Test
    fun expiredMapsToExpiredDetail() {
        assertEquals(
            listOf(R.string.ssl_error_expired),
            SslErrorDialogHelper.errorDetailResIds(SslError.SSL_EXPIRED)
        )
    }

    @Test
    fun idMismatchMapsToMismatchDetail() {
        assertEquals(
            listOf(R.string.ssl_error_id_mismatch),
            SslErrorDialogHelper.errorDetailResIds(SslError.SSL_IDMISMATCH)
        )
    }

    @Test
    fun notYetValidMapsToNotYetValidDetail() {
        assertEquals(
            listOf(R.string.ssl_error_notyetvalid),
            SslErrorDialogHelper.errorDetailResIds(SslError.SSL_NOTYETVALID)
        )
    }

    @Test
    fun unknownCodeMapsToNoDetail() {
        assertEquals(
            emptyList<Int>(),
            SslErrorDialogHelper.errorDetailResIds(-1)
        )
    }
}
