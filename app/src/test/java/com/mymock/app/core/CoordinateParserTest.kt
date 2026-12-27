package com.mymock.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateParserTest {

    @Test
    fun `parses comma separated coordinates`() {
        val result = CoordinateParser.parse("-6.175392, 106.827153")
        assertNotNull(result)
        assertEquals(-6.175392, result!!.latitude, 0.000001)
        assertEquals(106.827153, result.longitude, 0.000001)
    }

    @Test
    fun `parses space separated coordinates`() {
        val result = CoordinateParser.parse("35.6762 139.6503")
        assertNotNull(result)
        assertEquals(35.6762, result!!.latitude, 0.000001)
        assertEquals(139.6503, result.longitude, 0.000001)
    }

    @Test
    fun `rejects out of range latitude or longitude`() {
        assertNull(CoordinateParser.parse("95.0, 106.8"))
        assertNull(CoordinateParser.parse("-6.2, 181.5"))
        assertFalse(CoordinateParser.isValid(91.0, 0.0))
        assertTrue(CoordinateParser.isValid(-6.2, 106.8))
    }

    @Test
    fun `returns null for regular place names`() {
        assertNull(CoordinateParser.parse("Monas Jakarta"))
        assertNull(CoordinateParser.parse(""))
    }
}
