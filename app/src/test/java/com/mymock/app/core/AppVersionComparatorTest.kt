package com.mymock.app.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionComparatorTest {

    @Test
    fun `detects newer major minor and patch versions`() {
        assertTrue(AppVersionComparator.isNewer("v1.0.0", "0.9.0"))
        assertTrue(AppVersionComparator.isNewer("1.1.0", "1.0.9"))
        assertTrue(AppVersionComparator.isNewer("1.0.1", "1.0.0"))
    }

    @Test
    fun `returns false for equal or older versions`() {
        assertFalse(AppVersionComparator.isNewer("v0.9.0", "0.9.0"))
        assertFalse(AppVersionComparator.isNewer("0.8.5", "0.9.0"))
        assertFalse(AppVersionComparator.isNewer("v0.1.0", "0.9.0"))
    }

    @Test
    fun `treats stable release as newer than prerelease`() {
        assertTrue(AppVersionComparator.isNewer("v1.0.0", "1.0.0-beta.1"))
        assertFalse(AppVersionComparator.isNewer("v1.0.0-beta.1", "1.0.0"))
    }
}
