package com.sickrager.nativewebapp;

import com.sickrager.nativewebapp.util.ShortcutIconUtils;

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
}
