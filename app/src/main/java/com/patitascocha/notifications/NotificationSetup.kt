package com.patitascocha.notifications

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import com.patitascocha.data.FirebaseProvider
import com.patitascocha.data.model.Usuario
import kotlinx.coroutines.tasks.await

object NotificationSetup {
    suspend fun iniciar(context: Context, usuario: Usuario) {
        registrarTokenFcm(usuario.id)
        PostulacionNotificationListener.start(
            context = context,
            uid = usuario.id,
            rolUsuario = usuario.rol,
        )
    }

    fun detener() {
        PostulacionNotificationListener.stop()
    }

    private suspend fun registrarTokenFcm(uid: String) {
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            FirebaseProvider.database.child("usuarios").child(uid).child("fcm_token")
                .setValue(token).await()
        } catch (_: Exception) {
            // FCM puede fallar en emuladores sin Google Play
        }
    }
}
