package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutriexpert.app.data.repository.UsuarioRepository
import com.nutriexpert.app.utils.esEmailValido
import com.nutriexpert.app.utils.esPasswordValida
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val nombreError: String? = null,
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val generalError: String? = null,
    val cargando: Boolean = false
)

sealed interface RegistroEvento {
    data object RegistroCorrecto : RegistroEvento
}

class RegistroViewModel(private val usuarioRepository: UsuarioRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    private val _eventos = Channel<RegistroEvento>(Channel.BUFFERED)
    val eventos: Flow<RegistroEvento> = _eventos.receiveAsFlow()

    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(
                nombre = valor,
                nombreError = null,
                generalError = null
            )
        }
    }

    fun onEmailChange(v: String) {
        _uiState.update { it.copy(email = v, emailError = null, generalError = null) }
    }
    fun onPasswordChange(v: String) {
        _uiState.update { it.copy(password = v, passwordError = null, generalError = null) }
    }
    fun onConfirmacionChange(v: String) {
        _uiState.update { it.copy(confirmacion = v, confirmacionError = null, generalError = null) }
    }

    fun registrar() {
        val actual = _uiState.value
        if (actual.cargando) return


        val errorNombre = when {
            actual.nombre.isBlank() -> "Ingresa tu nombre completo"
            else -> null
        }

        val errorEmail = when {
            actual.email.isBlank() -> "Ingresa tu correo electrónico"
            !esEmailValido(actual.email) -> "Ingresa un correo válido"
            else -> null
        }
        val errorPassword = when {
            actual.password.isBlank() -> "Ingresa una contraseña"
            !esPasswordValida(actual.password) -> "Debe tener al menos 8 caracteres"
            else -> null
        }
        val errorConfirmacion = when {
            actual.confirmacion.isBlank() -> "Confirma tu contraseña"
            actual.confirmacion != actual.password -> "Las contraseñas no coinciden"
            else -> null
        }
        if (errorNombre != null || errorEmail != null ||
            errorPassword != null || errorConfirmacion != null) {

            _uiState.update {
                it.copy(
                    nombreError = errorNombre,
                    emailError = errorEmail,
                    passwordError = errorPassword,
                    confirmacionError = errorConfirmacion
                )
            }
            return
        }

        _uiState.update { it.copy(cargando = true, generalError = null) }
        viewModelScope.launch {
            try {

                val registrado = usuarioRepository.registrar(
                    actual.nombre.trim(),
                    actual.email.trim(),
                    actual.password
                )

                if (registrado) {
                    _eventos.send(RegistroEvento.RegistroCorrecto)
                } else {
                    _uiState.update { it.copy(emailError = "Este correo ya está registrado") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(generalError = "No se pudo crear la cuenta. Intenta de nuevo") }
            } finally {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }
}
