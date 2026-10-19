package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.data.model.*
import com.nutriexpert.app.domain.CalculadoraDirectaEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class CalculadoraDirectaUiState(
    val filas: List<FilaFertilizanteDirecto> = emptyList(),
    val especieSeleccionada: CurvaEspecie = CalculadoraDirectaEngine.curvasDisponibles.first(),
    val proporcionesPorFila: Map<String, List<Double>> = emptyMap(),
    val resultado: ResultadoCalculadoraDirecta? = null,
    val mensajeToast: String? = null
)

class CalculadoraDirectaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculadoraDirectaUiState())
    val uiState: StateFlow<CalculadoraDirectaUiState> = _uiState.asStateFlow()

    init {
        cargarRecetaPredeterminada()
    }

    private fun cargarRecetaPredeterminada() {
        val filasIniciales = listOf(
            FilaFertilizanteDirecto(
                rowId = "row_1",
                fertilizante = CatalogoFertilizantes.buscarPorId("p_map"),
                dosisKgHaText = "83"
            ),
            FilaFertilizanteDirecto(
                rowId = "row_2",
                fertilizante = CatalogoFertilizantes.buscarPorId("ca_nitrato"),
                dosisKgHaText = "444"
            ),
            FilaFertilizanteDirecto(
                rowId = "row_3",
                fertilizante = CatalogoFertilizantes.buscarPorId("mg_sulfato"),
                dosisKgHaText = "375"
            ),
            FilaFertilizanteDirecto(
                rowId = "row_4",
                fertilizante = CatalogoFertilizantes.buscarPorId("k_nitrato"),
                dosisKgHaText = "667"
            ),
            FilaFertilizanteDirecto(
                rowId = "row_5",
                fertilizante = CatalogoFertilizantes.buscarPorId("n_smartblue"),
                dosisKgHaText = "70"
            )
        )

        val especie = CalculadoraDirectaEngine.curvasDisponibles.first()
        val props = filasIniciales.associate { fila ->
            fila.rowId to CalculadoraDirectaEngine.obtenerProporcionesSugeridas(especie, fila.fertilizante)
        }

        _uiState.update {
            it.copy(
                filas = filasIniciales,
                especieSeleccionada = especie,
                proporcionesPorFila = props
            )
        }
        recalcular()
    }

    fun onCambiarFertilizante(rowId: String, nuevoFertilizante: Fertilizante) {
        val state = _uiState.value
        val nuevasFilas = state.filas.map { fila ->
            if (fila.rowId == rowId) fila.copy(fertilizante = nuevoFertilizante) else fila
        }
        val nuevasProps = state.proporcionesPorFila.toMutableMap().apply {
            put(rowId, CalculadoraDirectaEngine.obtenerProporcionesSugeridas(state.especieSeleccionada, nuevoFertilizante))
        }
        _uiState.update { it.copy(filas = nuevasFilas, proporcionesPorFila = nuevasProps) }
        recalcular()
    }

    fun onCambiarDosis(rowId: String, nuevaDosisText: String) {
        val nuevasFilas = _uiState.value.filas.map { fila ->
            if (fila.rowId == rowId) fila.copy(dosisKgHaText = nuevaDosisText) else fila
        }
        _uiState.update { it.copy(filas = nuevasFilas) }
        recalcular()
    }

    fun onEliminarFila(rowId: String) {
        val state = _uiState.value
        if (state.filas.size <= 1) {
            _uiState.update { it.copy(mensajeToast = "Debe existir al menos un fertilizante en la mezcla.") }
            return
        }
        val nuevasFilas = state.filas.filterNot { it.rowId == rowId }
        val nuevasProps = state.proporcionesPorFila - rowId
        _uiState.update { it.copy(filas = nuevasFilas, proporcionesPorFila = nuevasProps) }
        recalcular()
    }

    fun onAgregarFertilizante() {
        val state = _uiState.value
        val usados = state.filas.map { it.fertilizante.id }.toSet()
        val sugerido = CatalogoFertilizantes.todosLosFertilizantes.firstOrNull { it.id !in usados }
            ?: CatalogoFertilizantes.todosLosFertilizantes.first()

        val nuevoId = "row_" + UUID.randomUUID().toString()
        val nuevaFila = FilaFertilizanteDirecto(
            rowId = nuevoId,
            fertilizante = sugerido,
            dosisKgHaText = "50"
        )
        val nuevasFilas = state.filas + nuevaFila
        val nuevasProps = state.proporcionesPorFila + (
                nuevoId to CalculadoraDirectaEngine.obtenerProporcionesSugeridas(state.especieSeleccionada, sugerido)
                )
        _uiState.update { it.copy(filas = nuevasFilas, proporcionesPorFila = nuevasProps) }
        recalcular()
    }

    fun onAjustarDosisALaMeta() {
        cargarRecetaPredeterminada()
        _uiState.update {
            it.copy(mensajeToast = "⚡ Dosis ajustadas a la meta nutricional (200 N - 50 P₂O₅ - 300 K₂O - 120 CaO - 60 MgO)")
        }
    }

    fun onCambiarEspecie(nuevaEspecie: CurvaEspecie) {
        val state = _uiState.value
        val nuevasProps = state.filas.associate { fila ->
            fila.rowId to CalculadoraDirectaEngine.obtenerProporcionesSugeridas(nuevaEspecie, fila.fertilizante)
        }
        _uiState.update {
            it.copy(
                especieSeleccionada = nuevaEspecie,
                proporcionesPorFila = nuevasProps
            )
        }
        recalcular()
    }

    fun onEditarKgEtapa(rowId: String, etapaIndex: Int, nuevoValorText: String) {
        val state = _uiState.value
        val fila = state.filas.firstOrNull { it.rowId == rowId } ?: return
        val nuevoKg = nuevoValorText.trim().replace(",", ".").toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: return

        val propsActuales = state.proporcionesPorFila[rowId]
            ?: CalculadoraDirectaEngine.obtenerProporcionesSugeridas(state.especieSeleccionada, fila.fertilizante)

        val nuevasPropsFila = CalculadoraDirectaEngine.redistribuirProporciones(
            proporcionesActuales = propsActuales,
            dosisTotalKgHa = fila.dosisKgHa,
            etapaEditadaIndex = etapaIndex,
            nuevoKgHaEtapa = nuevoKg
        )

        val mapaActualizado = state.proporcionesPorFila.toMutableMap().apply {
            put(rowId, nuevasPropsFila)
        }

        _uiState.update { it.copy(proporcionesPorFila = mapaActualizado) }
        recalcular()
    }

    fun onRestablecerCurvaTeorica() {
        val state = _uiState.value
        val nuevasProps = state.filas.associate { fila ->
            fila.rowId to CalculadoraDirectaEngine.obtenerProporcionesSugeridas(state.especieSeleccionada, fila.fertilizante)
        }
        _uiState.update {
            it.copy(
                proporcionesPorFila = nuevasProps,
                mensajeToast = "🔄 Curva teórica sugerida restablecida para ${state.especieSeleccionada.nombre}"
            )
        }
        recalcular()
    }

    fun onCalcularProgramaCompleto() {
        recalcular()
        _uiState.update {
            it.copy(mensajeToast = "✅ Programa nutricional y distribución fenológica actualizados")
        }
    }

    fun onAccionExportar(tipo: String) {
        _uiState.update {
            it.copy(mensajeToast = "Generando exportación ($tipo) del programa nutricional...")
        }
    }

    fun limpiarMensajeToast() {
        _uiState.update { it.copy(mensajeToast = null) }
    }

    private fun recalcular() {
        val state = _uiState.value
        val res = CalculadoraDirectaEngine.calcularPrograma(
            filas = state.filas,
            especie = state.especieSeleccionada,
            proporcionesPorFila = state.proporcionesPorFila
        )
        _uiState.update { it.copy(resultado = res) }
    }
}