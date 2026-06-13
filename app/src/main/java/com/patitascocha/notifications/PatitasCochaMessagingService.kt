package com.patitascocha.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.patitascocha.data.FirebaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Recibe notificaciones push enviadas desde Firebase Cloud Messaging (requiere Cloud Functions o consola).
 * El token FCM se guarda en [usuarios/{uid}/fcm_token] para envíos futuros.
 */
class PatitasCochaMessagingService : FirebaseMessagingService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseProvider.auth.currentUser?.uid ?: return
        scope.launch {
            FirebaseProvider.database.child("usuarios").child(uid).child("fcm_token")
                .setValue(token).await()
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val titulo = message.notification?.title ?: "PatitasCocha"
        val cuerpo = message.notification?.body ?: message.data["mensaje"] ?: return
        NotificationHelper.mostrar(applicationContext, titulo, cuerpo)
    }
}
