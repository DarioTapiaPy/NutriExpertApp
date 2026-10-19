package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.data.repository.SesionRepository

/** La pantalla principal solo lee la sesión y puede cerrarla. */
class InicioViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    val emailActual = sesionRepository.emailActual
    fun cerrarSesion() = sesionRepository.cerrar()
}
