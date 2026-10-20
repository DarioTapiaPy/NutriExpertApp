package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutriexpert.app.data.model.ProductoCatalogo
import com.nutriexpert.app.data.repository.CatalogoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CatalogoUiState(
    val productos: List<ProductoCatalogo> = emptyList(),
    val busqueda: String = "",
    val cargando: Boolean = true,
    val error: String? = null
) {
    val productosVisibles: List<ProductoCatalogo>
        get() = productos.filter {
            it.producto.contains(busqueda.trim(), ignoreCase = true) ||
                it.grupo.contains(busqueda.trim(), ignoreCase = true)
        }
}

class CatalogoViewModel(private val catalogoRepository: CatalogoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

    init {
        cargarProductos()
    }

    fun actualizarBusqueda(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    fun cargarProductos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val productos = withContext(Dispatchers.IO) {
                    catalogoRepository.obtenerProductos()
                }
                _uiState.update { it.copy(productos = productos, cargando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "No se pudo leer el catálogo local.")
                }
            }
        }
    }
}
