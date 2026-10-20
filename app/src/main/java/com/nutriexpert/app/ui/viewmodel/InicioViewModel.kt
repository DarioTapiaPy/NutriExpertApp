package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.data.repository.SesionRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface InicioEvento {
    data object AbrirCatalogo : InicioEvento
}

/** La selección del menú se mantiene en el ViewModel al volver del catálogo. */
class InicioViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    val emailActual = sesionRepository.emailActual

    private val _moduloSeleccionado = MutableStateFlow(0)
    val moduloSeleccionado: StateFlow<Int> = _moduloSeleccionado.asStateFlow()

    private val _eventos = Channel<InicioEvento>(Channel.BUFFERED)
    val eventos = _eventos.receiveAsFlow()

    fun seleccionarModulo(indice: Int) {
        when (indice) {
            3 -> _eventos.trySend(InicioEvento.AbrirCatalogo)
            in 0..2 -> _moduloSeleccionado.value = indice
        }
    }

    fun cerrarSesion() = sesionRepository.cerrar()
}
