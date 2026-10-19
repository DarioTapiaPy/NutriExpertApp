package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.data.model.CatalogoFertilizantes
import com.nutriexpert.app.data.model.Fertilizante
import com.nutriexpert.app.data.model.ResultadoCalculoInverso
import com.nutriexpert.app.domain.CalculoInversoEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalculoInversoUiState(
    val reqNText: String = "200",
    val reqP2O5Text: String = "50",
    val reqK2OText: String = "300",
    val reqCaOText: String = "120",
    val reqMgOText: String = "60",
    val fuenteN: Fertilizante = CatalogoFertilizantes.fuentesN[0],
    val fuenteP: Fertilizante = CatalogoFertilizantes.fuentesP[0],
    val fuenteK: Fertilizante = CatalogoFertilizantes.fuentesK[0],
    val fuenteCa: Fertilizante = CatalogoFertilizantes.fuentesCa[0],
    val fuenteMg: Fertilizante = CatalogoFertilizantes.fuentesMg[0],
    val resultado: ResultadoCalculoInverso? = null,
    val mensajeToast: String? = null
)

class CalculoInversoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculoInversoUiState())
    val uiState: StateFlow<CalculoInversoUiState> = _uiState.asStateFlow()

    init {
        // Ejecuta cálculo inicial con valores predeterminados
        calcular()
    }

    fun onReqNChange(value: String) {
        _uiState.update { it.copy(resultado = null, reqNText = value) }
    }

    fun onReqP2O5Change(value: String) {
        _uiState.update { it.copy(resultado = null, reqP2O5Text = value) }
    }

    fun onReqK2OChange(value: String) {
        _uiState.update { it.copy(resultado = null, reqK2OText = value) }
    }

    fun onReqCaOChange(value: String) {
        _uiState.update { it.copy(resultado = null, reqCaOText = value) }
    }

    fun onReqMgOChange(value: String) {
        _uiState.update { it.copy(resultado = null, reqMgOText = value) }
    }

    fun onFuenteNChange(fuente: Fertilizante) {
        _uiState.update { it.copy(resultado = null, fuenteN = fuente) }
    }

    fun onFuentePChange(fuente: Fertilizante) {
        _uiState.update { it.copy(resultado = null, fuenteP = fuente) }
    }

    fun onFuenteKChange(fuente: Fertilizante) {
        _uiState.update { it.copy(resultado = null, fuenteK = fuente) }
    }

    fun onFuenteCaChange(fuente: Fertilizante) {
        _uiState.update { it.copy(resultado = null, fuenteCa = fuente) }
    }

    fun onFuenteMgChange(fuente: Fertilizante) {
        _uiState.update { it.copy(resultado = null, fuenteMg = fuente) }
    }

    fun calcular() {
        val state = _uiState.value
        val entradas = listOf(state.reqNText, state.reqP2O5Text, state.reqK2OText,
            state.reqCaOText, state.reqMgOText).map {
            it.trim().replace(",", ".").toDoubleOrNull()
        }
        if (entradas.any { it == null || !it.isFinite() || it < 0.0 }) {
            _uiState.update { it.copy(resultado = null,
                mensajeToast = "Ingresa requerimientos numéricos mayores o iguales a cero.") }
            return
        }
        val (reqN, reqP2O5, reqK2O, reqCaO, reqMgO) = entradas.map { requireNotNull(it) }

        val res = CalculoInversoEngine.calcular(
            reqN = reqN,
            reqP2O5 = reqP2O5,
            reqK2O = reqK2O,
            reqCaO = reqCaO,
            reqMgO = reqMgO,
            fuenteN = state.fuenteN,
            fuenteP = state.fuenteP,
            fuenteK = state.fuenteK,
            fuenteCa = state.fuenteCa,
            fuenteMg = state.fuenteMg
        )

        _uiState.update { it.copy(resultado = res) }
    }

    fun limpiarMensajeToast() {
        _uiState.update { it.copy(mensajeToast = null) }
    }

    fun cargarRecetaEnCalculadoraDirecta() {
        _uiState.update {
            it.copy(mensajeToast = "¡Receta cargada exitosamente en la Calculadora Directa!")
        }
    }
}
