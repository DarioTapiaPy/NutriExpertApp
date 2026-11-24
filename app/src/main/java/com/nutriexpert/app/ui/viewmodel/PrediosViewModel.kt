package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutriexpert.app.data.repository.PredioRepository
import com.nutriexpert.app.data.repository.SesionRepository
import com.nutriexpert.app.data.room.PredioEntity
import com.nutriexpert.app.domain.ValidacionPredio
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Un formulario administrado por el ViewModel; la pantalla solo dibuja el estado. */
data class FormularioPredioState(
    val idEditando: Long? = null,
    val visible: Boolean = false,
    val nombre: String = "",
    val sector: String = "",
    val cultivo: String = "",
    val etapa: String = "",
    val superficie: String = "",
    val camposTocados: Set<String> = emptySet(),
    val intentoGuardar: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val errores: ValidacionPredio.Errores = ValidacionPredio.validar("", "", "", "", "")
) {
    val puedeGuardar: Boolean get() = errores.esValido && !guardando
    fun mostrarError(campo: String): Boolean = intentoGuardar || campo in camposTocados
}

@OptIn(ExperimentalCoroutinesApi::class)
class PrediosViewModel(
    private val repository: PredioRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {
    val emailActual: StateFlow<String?> = sesionRepository.emailActual

    val predios: StateFlow<List<PredioEntity>> = sesionRepository.emailActual
        .flatMapLatest { correo ->
            if (correo.isNullOrBlank()) flowOf(emptyList())
            else repository.observar(correo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _form = MutableStateFlow(FormularioPredioState())
    val form: StateFlow<FormularioPredioState> = _form.asStateFlow()

    fun nuevo() { _form.value = FormularioPredioState(visible = true) }

    fun editar(predio: PredioEntity) {
        if (predio.usuarioCorreo != sesionRepository.emailActual.value) return
        _form.value = FormularioPredioState(
            idEditando = predio.id,
            visible = true,
            nombre = predio.nombre,
            sector = predio.sector,
            cultivo = predio.cultivo,
            etapa = predio.etapaFenologica,
            superficie = predio.superficieHa.toString().removeSuffix(".0"),
            errores = ValidacionPredio.validar(
                predio.nombre, predio.sector, predio.cultivo,
                predio.etapaFenologica, predio.superficieHa.toString()
            )
        )
    }

    fun cancelar() { _form.value = FormularioPredioState() }

    private fun cambiar(campo: String, modificacion: (FormularioPredioState) -> FormularioPredioState) {
        _form.update { anterior ->
            val cambiado = modificacion(anterior)
            cambiado.copy(
                camposTocados = cambiado.camposTocados + campo,
                errores = ValidacionPredio.validar(
                    cambiado.nombre, cambiado.sector, cambiado.cultivo,
                    cambiado.etapa, cambiado.superficie
                )
            )
        }
    }

    fun cambiarNombre(valor: String) = cambiar("nombre") { it.copy(nombre = valor) }
    fun cambiarSector(valor: String) = cambiar("sector") { it.copy(sector = valor) }
    fun cambiarCultivo(valor: String) = cambiar("cultivo") { it.copy(cultivo = valor) }
    fun cambiarEtapa(valor: String) = cambiar("etapa") { it.copy(etapa = valor) }
    fun cambiarSuperficie(valor: String) = cambiar("superficie") { it.copy(superficie = valor) }

    fun guardar() {
        val actual = _form.value
        val errores = ValidacionPredio.validar(
            actual.nombre, actual.sector, actual.cultivo,
            actual.etapa, actual.superficie
        )
        if (!errores.esValido) {
            _form.update { it.copy(errores = errores, intentoGuardar = true) }
            return
        }
        val correo = sesionRepository.emailActual.value
        if (correo.isNullOrBlank()) {
            _form.update { it.copy(mensaje = "Inicia sesión para guardar un predio") }
            return
        }
        if (actual.guardando) return
        val superficie = ValidacionPredio.superficieHa(actual.superficie) ?: return
        _form.update { it.copy(guardando = true) }

        viewModelScope.launch {
            try {
                val predio = PredioEntity(
                    id = actual.idEditando ?: 0L,
                    usuarioCorreo = correo,
                    nombre = actual.nombre.trim(),
                    sector = actual.sector.trim(),
                    cultivo = actual.cultivo,
                    etapaFenologica = actual.etapa,
                    superficieHa = superficie,
                    creadoEnMillis = System.currentTimeMillis()
                )
                val correcto = if (actual.idEditando == null) {
                    repository.crear(predio)
                    true
                } else repository.editar(predio)

                _form.value = FormularioPredioState(
                    mensaje = if (correcto) "Predio guardado en este dispositivo"
                              else "No se encontró el predio que intentabas editar"
                )
            } catch (ex: Exception) {
                _form.update { it.copy(guardando = false, mensaje = "No se pudo guardar el predio") }
            }
        }
    }

    fun eliminar(predio: PredioEntity) {
        val correo = sesionRepository.emailActual.value
        if (correo == null || predio.usuarioCorreo != correo) return
        viewModelScope.launch {
            try {
                val eliminado = repository.eliminar(predio.id, correo)
                _form.update {
                    it.copy(mensaje = if (eliminado) "Predio eliminado" else "El predio ya no existe")
                }
            } catch (ex: Exception) {
                _form.update { it.copy(mensaje = "No se pudo eliminar el predio") }
            }
        }
    }

    fun mensajeMostrado() { _form.update { it.copy(mensaje = null) } }
}
