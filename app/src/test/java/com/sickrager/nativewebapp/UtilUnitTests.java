package com.sickrager.nativewebapp;

import com.sickrager.nativewebapp.util.ShortcutIconUtils;
import com.sickrager.nativewebapp.util.Utility;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Hermetic unit tests. The former live-website favicon tests were replaced by
 * the fixture-based ShortcutDialogFragmentTest (refs #163).
 */
public class UtilUnitTests {

    @Test
    public void getWidthFromHTMLElementString() {
        assertEquals(192, ShortcutIconUtils.getWidthFromIcon("192x192"));
    }

    @Test
    public void sha256HexMatchesKnownVector() {
        // SHA-256("abc") reference vector; the format must stay identical to the
        // former Hasher library so existing backups remain restorable (refs #153).
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Utility.sha256Hex("abc"));
    }
}
