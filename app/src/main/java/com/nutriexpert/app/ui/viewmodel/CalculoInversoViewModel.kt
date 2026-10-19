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
        _uiState.update { it.copy(reqNText = value) }
    }

    fun onReqP2O5Change(value: String) {
        _uiState.update { it.copy(reqP2O5Text = value) }
    }

    fun onReqK2OChange(value: String) {
        _uiState.update { it.copy(reqK2OText = value) }
    }

    fun onReqCaOChange(value: String) {
        _uiState.update { it.copy(reqCaOText = value) }
    }

    fun onReqMgOChange(value: String) {
        _uiState.update { it.copy(reqMgOText = value) }
    }

    fun onFuenteNChange(fuente: Fertilizante) {
        _uiState.update { it.copy(fuenteN = fuente) }
    }

    fun onFuentePChange(fuente: Fertilizante) {
        _uiState.update { it.copy(fuenteP = fuente) }
    }

    fun onFuenteKChange(fuente: Fertilizante) {
        _uiState.update { it.copy(fuenteK = fuente) }
    }

    fun onFuenteCaChange(fuente: Fertilizante) {
        _uiState.update { it.copy(fuenteCa = fuente) }
    }

    fun onFuenteMgChange(fuente: Fertilizante) {
        _uiState.update { it.copy(fuenteMg = fuente) }
    }

    fun calcular() {
        val state = _uiState.value
        val reqN = state.reqNText.toDoubleOrNull() ?: 0.0
        val reqP2O5 = state.reqP2O5Text.toDoubleOrNull() ?: 0.0
        val reqK2O = state.reqK2OText.toDoubleOrNull() ?: 0.0
        val reqCaO = state.reqCaOText.toDoubleOrNull() ?: 0.0
        val reqMgO = state.reqMgOText.toDoubleOrNull() ?: 0.0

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
