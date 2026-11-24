package com.nutriexpert.app.data.repository

import org.junit.Assert.*
import org.junit.Test

class SesionRepositoryTest {
    @Test fun demoNoGeneraTokenDeServidor() {
        val repositorio = SesionRepository()
        repositorio.iniciarDemo()
        assertEquals(SesionRepository.CORREO_DEMO, repositorio.emailActual.value)
        assertTrue(repositorio.modoDemostracion.value)
        assertNull(repositorio.token.value)
    }

    @Test fun loginRealDesactivaModoDemo() {
        val repositorio = SesionRepository()
        repositorio.iniciarDemo()
        repositorio.iniciar("prueba@ejemplo.cl", "token-ficticio-para-test")
        assertEquals("prueba@ejemplo.cl", repositorio.emailActual.value)
        assertEquals("token-ficticio-para-test", repositorio.token.value)
        assertFalse(repositorio.modoDemostracion.value)
    }

    @Test fun cerrarSesionLimpiaDemo() {
        val repositorio = SesionRepository()
        repositorio.iniciarDemo()
        repositorio.cerrar()
        assertNull(repositorio.emailActual.value)
        assertNull(repositorio.token.value)
        assertFalse(repositorio.modoDemostracion.value)
    }
}
