package com.patitascocha.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patitascocha.data.model.RolUsuario
import com.patitascocha.data.repository.AuthRepository
import com.patitascocha.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restaurarSesion()
    }

    fun restaurarSesion() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.cargarSesionActual()) {
                null -> _uiState.update { it.copy(isLoading = false) }
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, usuario = result.data)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Completa correo y contraseña.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.iniciarSesion(email, password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, usuario = result.data)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun registrar(
        nombre: String,
        email: String,
        telefono: String,
        password: String,
        confirmPassword: String,
        rol: RolUsuario,
    ) {
        when {
            nombre.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Ingresa tu nombre.") }
                return
            }
            email.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Ingresa tu correo.") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres.") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Las contraseñas no coinciden.") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = repository.registrar(
                    email = email,
                    password = password,
                    nombre = nombre,
                    telefono = telefono,
                    rol = rol,
                )
            ) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, usuario = result.data)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cerrarSesion() {
        repository.cerrarSesion()
        _uiState.value = AuthUiState()
    }

    fun limpiarError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
