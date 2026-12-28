package com.tiketku.app.util

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun testRequired() {
        assertNotNull(Validators.required("", "Nama"))
        assertNotNull(Validators.required("   ", "Nama"))
        assertNull(Validators.required("Budi", "Nama"))
    }

    @Test
    fun testPassword() {
        assertNotNull(Validators.password("123"))
        assertNull(Validators.password("12345678"))
    }

    @Test
    fun testPositiveInt() {
        assertNotNull(Validators.positiveInt("abc", "Harga"))
        assertNotNull(Validators.positiveInt("0", "Harga"))
        assertNotNull(Validators.positiveInt("-10", "Harga"))
        assertNull(Validators.positiveInt("50000", "Harga"))
    }

    @Test
    fun testTime() {
        assertNotNull(Validators.time(""))
        assertNotNull(Validators.time("25:00"))
        assertNotNull(Validators.time("08:60"))
        assertNull(Validators.time("08:30"))
        assertNull(Validators.time("23:59"))
    }
}
