package com.patitascocha.ui.auth

import com.patitascocha.data.model.RolUsuario
import com.patitascocha.data.model.Usuario

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val usuario: Usuario? = null,
)

data class RegisterFormState(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val rol: RolUsuario = RolUsuario.ADOPTANTE,
)

data class LoginFormState(
    val email: String = "",
    val password: String = "",
)
