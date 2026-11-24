package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.nutriexpert.app.BuildConfig
import androidx.lifecycle.viewModelScope
import com.nutriexpert.app.data.repository.SesionRepository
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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val cargando: Boolean = false
)

sealed interface LoginEvento {
    data class AccesoCorrecto(val email: String) : LoginEvento
}

/** Centraliza reglas de validación y coordina el repositorio. No conoce Compose. */
class LoginViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _eventos = Channel<LoginEvento>(Channel.BUFFERED)
    val eventos: Flow<LoginEvento> = _eventos.receiveAsFlow()

    /** La opción local existe en Debug; nunca reemplaza el login de AWS en Release. */
    val modoDemoDisponible: Boolean = BuildConfig.DEBUG

    fun ingresarDemo() {
        if (!modoDemoDisponible || _uiState.value.cargando) return
        sesionRepository.iniciarDemo()
        viewModelScope.launch {
            _eventos.send(LoginEvento.AccesoCorrecto(SesionRepository.CORREO_DEMO))
        }
    }

    fun onEmailChange(valor: String) {
        _uiState.update { it.copy(email = valor, emailError = null, generalError = null) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { it.copy(password = valor, passwordError = null, generalError = null) }
    }

    fun ingresar() {
        val actual = _uiState.value
        if (actual.cargando) return

        val emailError = when {
            actual.email.isBlank() -> "Ingresa tu correo electrónico"
            !esEmailValido(actual.email) -> "Ingresa un correo válido"
            else -> null
        }
        val passwordError = when {
            actual.password.isBlank() -> "Ingresa tu contraseña"
            !esPasswordValida(actual.password) -> "Debe tener al menos 8 caracteres"
            else -> null
        }
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(cargando = true, generalError = null) }
        viewModelScope.launch {
            try {

                val email = actual.email.trim().lowercase()

                val token = usuarioRepository.autenticar(
                    email,
                    actual.password
                )

                if (token != null) {
                    sesionRepository.iniciar(email, token)
                    _eventos.send(LoginEvento.AccesoCorrecto(email))
                } else {
                    _uiState.update {
                        it.copy(generalError = "Correo o contraseña incorrectos")
                    }
                }
            }catch (_: Exception) {
                _uiState.update { it.copy(generalError = "No se pudo iniciar sesión. Intenta de nuevo") }
            } finally {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }
}
