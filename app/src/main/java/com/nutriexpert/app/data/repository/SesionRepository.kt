
package com.nutriexpert.app.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SesionRepository {

    private val _emailActual = MutableStateFlow<String?>(null)
    val emailActual: StateFlow<String?> = _emailActual.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    fun iniciar(email: String, token: String) {
        _emailActual.value = email
        _token.value = token
    }

    fun cerrar() {
        _emailActual.value = null
        _token.value = null
    }
}
