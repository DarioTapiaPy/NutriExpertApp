package com.nutriexpert.app.domain

import org.junit.Assert.*
import org.junit.Test

class ValidacionPredioTest {
    @Test fun formularioCorrecto() {
        assertTrue(ValidacionPredio.validar("El Almendral", "Sector Norte", "Palto", "Floración", "2,5").esValido)
    }

    @Test fun nombreObligatorioYMinimo() {
        assertNotNull(ValidacionPredio.validar(" ", "", "Palto", "Floración", "1").nombre)
        assertNotNull(ValidacionPredio.validar("A", "", "Palto", "Floración", "1").nombre)
    }

    @Test fun superficieAdmiteComaOSeparadorPunto() {
        assertEquals(2.5, ValidacionPredio.superficieHa("2,5")!!, 0.0)
        assertEquals(2.5, ValidacionPredio.superficieHa("2.5")!!, 0.0)
    }

    @Test fun superficieInvalida() {
        listOf("0", "-1", "abc", "100001", "1,123", "").forEach {
            assertNull(ValidacionPredio.superficieHa(it))
        }
    }

    @Test fun cultivoYEtapaRequeridos() {
        val errores = ValidacionPredio.validar("Campo A", "", "", "", "1")
        assertNotNull(errores.cultivo)
        assertNotNull(errores.etapa)
    }

    @Test fun sectorOpcionalYLimitado() {
        assertTrue(ValidacionPredio.validar("Campo A", "", "Tomate", "Vegetativo", "1").esValido)
        assertNotNull(ValidacionPredio.validar("Campo A", "x".repeat(81), "Tomate", "Vegetativo", "1").sector)
    }
}
