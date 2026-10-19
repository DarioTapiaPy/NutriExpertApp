package com.nutriexpert.app.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {
    @Test fun correoValido() {
        assertTrue(esEmailValido("agricultor@ejemplo.cl"))
    }
    @Test fun correoInvalido() {
        assertFalse(esEmailValido("agricultor-sin-arroba"))
    }
    @Test fun passwordCorta() {
        assertFalse(esPasswordValida("abc"))
    }
    @Test fun passwordSuficiente() {
        assertTrue(esPasswordValida("Secreto123"))
    }
}
