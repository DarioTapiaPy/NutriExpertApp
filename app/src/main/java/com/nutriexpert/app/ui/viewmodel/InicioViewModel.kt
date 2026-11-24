
package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.data.repository.SesionRepository

class InicioViewModel(
    private val sesionRepository: SesionRepository
) : ViewModel() {

    val emailActual = sesionRepository.emailActual
    val modoDemostracion = sesionRepository.modoDemostracion

    fun cerrarSesion() = sesionRepository.cerrar()
}
