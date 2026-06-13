package com.patitascocha.data.repository

import com.google.firebase.auth.FirebaseUser
import com.patitascocha.data.FirebaseProvider
import com.patitascocha.data.model.RolUsuario
import com.patitascocha.data.model.Usuario
import kotlinx.coroutines.tasks.await

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
}

class AuthRepository(
    private val auth: com.google.firebase.auth.FirebaseAuth = FirebaseProvider.auth,
    private val database: com.google.firebase.database.DatabaseReference = FirebaseProvider.database,
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun registrar(
        email: String,
        password: String,
        nombre: String,
        telefono: String,
        rol: RolUsuario,
    ): AuthResult<Usuario> {
        return try {
            val credential = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = credential.user?.uid
                ?: return AuthResult.Error("No se pudo crear la cuenta.")

            val usuario = Usuario(
                id = uid,
                email = email.trim(),
                nombre = nombre.trim(),
                rol = rol.valor,
                telefono = telefono.trim(),
                fechaRegistro = System.currentTimeMillis(),
            )
            guardarPerfil(usuario)
            AuthResult.Success(usuario)
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e))
        }
    }

    suspend fun iniciarSesion(email: String, password: String): AuthResult<Usuario> {
        return try {
            val credential = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = credential.user?.uid
                ?: return AuthResult.Error("No se pudo iniciar sesión.")

            when (val perfil = obtenerPerfil(uid)) {
                is AuthResult.Success -> AuthResult.Success(perfil.data)
                is AuthResult.Error -> perfil
            }
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e))
        }
    }

    suspend fun obtenerPerfil(uid: String): AuthResult<Usuario> {
        return try {
            val snapshot = database.child("usuarios").child(uid).get().await()
            if (!snapshot.exists()) {
                return AuthResult.Error("Perfil no encontrado. Contacta soporte.")
            }
            @Suppress("UNCHECKED_CAST")
            val map = snapshot.value as? Map<*, *>
            AuthResult.Success(Usuario.fromMap(uid, map))
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e))
        }
    }

    suspend fun cargarSesionActual(): AuthResult<Usuario>? {
        val uid = currentUser?.uid ?: return null
        return obtenerPerfil(uid)
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    private suspend fun guardarPerfil(usuario: Usuario) {
        database.child("usuarios").child(usuario.id).setValue(usuario.toMap()).await()
    }

    private fun mapFirebaseError(e: Exception): String = when {
        e.message?.contains("email address is badly formatted", ignoreCase = true) == true ->
            "El correo no es válido."
        e.message?.contains("password is invalid", ignoreCase = true) == true ||
            e.message?.contains("wrong-password", ignoreCase = true) == true ->
            "Contraseña incorrecta."
        e.message?.contains("no user record", ignoreCase = true) == true ||
            e.message?.contains("user-not-found", ignoreCase = true) == true ->
            "No existe una cuenta con ese correo."
        e.message?.contains("email address is already in use", ignoreCase = true) == true ->
            "Ese correo ya está registrado."
        e.message?.contains("weak-password", ignoreCase = true) == true ||
            e.message?.contains("Password should be at least", ignoreCase = true) == true ->
            "La contraseña debe tener al menos 6 caracteres."
        e.message?.contains("network error", ignoreCase = true) == true ->
            "Sin conexión. Revisa tu internet."
        e.message?.contains("Permission denied", ignoreCase = true) == true ->
            "Permiso denegado en la base de datos. Revisa las reglas de Firebase."
        else -> e.message ?: "Ocurrió un error inesperado."
    }
}
