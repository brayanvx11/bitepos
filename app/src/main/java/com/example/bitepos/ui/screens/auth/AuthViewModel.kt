package com.example.bitepos.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.UserSession
import com.example.bitepos.data.repository.AuthRepository
import com.example.bitepos.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val session: UserSession) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val authRepository: AuthRepository = RepositoryProvider.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentSession: StateFlow<UserSession?> = authRepository.currentSession

    fun registrarNegocio(
        nombreNegocio: String,
        adminEmail: String,
        adminPassword: String,
        cocinaPin: String
    ) {
        if (nombreNegocio.isBlank() || adminEmail.isBlank() || adminPassword.isBlank() || cocinaPin.isBlank()) {
            _uiState.value = AuthUiState.Error("Por favor completa todos los campos requeridos.")
            return
        }
        if (adminPassword.length < 6) {
            _uiState.value = AuthUiState.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }
        if (cocinaPin.length < 4) {
            _uiState.value = AuthUiState.Error("El PIN de cocina debe tener al menos 4 dígitos.")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.registrarNegocio(nombreNegocio, adminEmail, adminPassword, cocinaPin)
            result.onSuccess { session ->
                _uiState.value = AuthUiState.Success(session)
            }.onFailure { ex ->
                _uiState.value = AuthUiState.Error(ex.localizedMessage ?: "Error al registrar el negocio.")
            }
        }
    }

    fun loginAdmin(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Ingresa tu correo y contraseña.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.loginAdmin(email, pass)
            result.onSuccess { session ->
                _uiState.value = AuthUiState.Success(session)
            }.onFailure { ex ->
                _uiState.value = AuthUiState.Error(ex.localizedMessage ?: "Credenciales de Administrador incorrectas.")
            }
        }
    }

    fun loginCocinero(codigoNegocio: String, pin: String) {
        if (codigoNegocio.isBlank() || pin.isBlank()) {
            _uiState.value = AuthUiState.Error("Ingresa el código/nombre del negocio y el PIN de cocina.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.loginCocinero(codigoNegocio, pin)
            result.onSuccess { session ->
                _uiState.value = AuthUiState.Success(session)
            }.onFailure { ex ->
                _uiState.value = AuthUiState.Error(ex.localizedMessage ?: "PIN o negocio de cocina no encontrado.")
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.cerrarSesion()
            _uiState.value = AuthUiState.Idle
        }
    }
}
