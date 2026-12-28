package com.tiketku.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun testRupiahFormat() {
        assertEquals("Rp 0", rupiah(0))
        assertEquals("Rp 50.000", rupiah(50000))
        assertEquals("Rp 1.500.000", rupiah(1500000))
    }

    @Test
    fun testDurasiText() {
        assertEquals("0 jam", durasiText(0))
        assertEquals("0 jam 45 mnt", durasiText(45))
        assertEquals("1 jam", durasiText(60))
        assertEquals("2 jam 30 mnt", durasiText(150))
    }
}
