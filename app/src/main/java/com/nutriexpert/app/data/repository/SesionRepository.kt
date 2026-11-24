
package com.nutriexpert.app.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SesionRepository {

    private val _emailActual = MutableStateFlow<String?>(null)
    val emailActual: StateFlow<String?> = _emailActual.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    // Este indicador permite identificar una sesión ficticia sin confundirla con AWS.
    private val _modoDemostracion = MutableStateFlow(false)
    val modoDemostracion: StateFlow<Boolean> = _modoDemostracion.asStateFlow()

    companion object {
        const val CORREO_DEMO = "demo.predios@nutriexpert.local"
    }

    /** Acceso local de demostración: no registra usuarios ni genera tokens AWS. */
    fun iniciarDemo() {
        _token.value = null
        _modoDemostracion.value = true
        _emailActual.value = CORREO_DEMO
    }

    fun iniciar(email: String, token: String) {
        _modoDemostracion.value = false
        _emailActual.value = email
        _token.value = token
    }

    fun cerrar() {
        _modoDemostracion.value = false
        _emailActual.value = null
        _token.value = null
    }
}
