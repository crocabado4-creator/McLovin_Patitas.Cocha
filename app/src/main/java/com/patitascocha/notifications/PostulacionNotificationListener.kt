package com.patitascocha.notifications

import android.content.Context
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.patitascocha.data.FirebaseProvider
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.data.model.Postulacion
import com.patitascocha.data.model.RolUsuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object PostulacionNotificationListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var childListener: ChildEventListener? = null
    private val estadosConocidos = mutableMapOf<String, String>()
    private var sessionStart = System.currentTimeMillis()
    private var userId: String? = null
    private var rol: String? = null
    private var mascotasRescatista = emptySet<String>()

    fun start(context: Context, uid: String, rolUsuario: String) {
        stop()
        userId = uid
        rol = rolUsuario
        sessionStart = System.currentTimeMillis()
        estadosConocidos.clear()

        scope.launch {
            if (rolUsuario == RolUsuario.RESCATISTA.valor) {
                cargarMascotasRescatista(uid)
            }
            registrarListener(context)
        }
    }

    fun stop() {
        childListener?.let { FirebaseProvider.database.child("postulaciones").removeEventListener(it) }
        childListener = null
        estadosConocidos.clear()
        userId = null
        rol = null
    }

    private suspend fun cargarMascotasRescatista(rescatistaId: String) {
        val snap = FirebaseProvider.database.child("mascotas_por_rescatista")
            .child(rescatistaId).get().await()
        mascotasRescatista = if (snap.exists()) {
            snap.children.mapNotNull { it.key }.toSet()
        } else {
            emptySet()
        }
    }

    private fun registrarListener(context: Context) {
        val appContext = context.applicationContext
        childListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val postulacion = parsePostulacion(snapshot) ?: return
                estadosConocidos[postulacion.id] = postulacion.estadoSolicitud

                if (postulacion.fecha < sessionStart - 3000) return

                if (rol == RolUsuario.RESCATISTA.valor &&
                    postulacion.idMascota in mascotasRescatista &&
                    postulacion.estadoSolicitud == EstadoSolicitud.PENDIENTE.valor
                ) {
                    scope.launch {
                        val nombre = nombreMascota(postulacion.idMascota)
                        NotificationHelper.mostrar(
                            appContext,
                            "Nueva postulación",
                            "Alguien quiere adoptar a $nombre",
                        )
                    }
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val postulacion = parsePostulacion(snapshot) ?: return
                val estadoAnterior = estadosConocidos[postulacion.id]
                estadosConocidos[postulacion.id] = postulacion.estadoSolicitud

                if (estadoAnterior == postulacion.estadoSolicitud) return

                if (rol == RolUsuario.ADOPTANTE.valor &&
                    postulacion.idAdoptante == userId &&
                    estadoAnterior != null
                ) {
                    val mensaje = when (postulacion.estadoSolicitud) {
                        EstadoSolicitud.APROBADA.valor -> "Tu postulación fue aprobada. ¡Felicidades!"
                        EstadoSolicitud.RECHAZADA.valor -> "Tu postulación no fue aceptada en esta ocasión."
                        EstadoSolicitud.CANCELADA.valor -> "Cancelaste tu postulación."
                        else -> null
                    }
                    mensaje?.let {
                        scope.launch {
                            val nombre = nombreMascota(postulacion.idMascota)
                            NotificationHelper.mostrar(appContext, "Postulación — $nombre", it)
                        }
                    }
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                snapshot.key?.let { estadosConocidos.remove(it) }
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) = Unit
            override fun onCancelled(error: DatabaseError) = Unit
        }
        FirebaseProvider.database.child("postulaciones").addChildEventListener(childListener!!)
    }

    private suspend fun nombreMascota(mascotaId: String): String {
        val snap = FirebaseProvider.database.child("mascotas").child(mascotaId).get().await()
        return (snap.child("nombre").value as? String) ?: "una mascota"
    }

    private fun parsePostulacion(snapshot: DataSnapshot): Postulacion? {
        val id = snapshot.key ?: return null
        @Suppress("UNCHECKED_CAST")
        val map = snapshot.value as? Map<*, *> ?: return null
        return Postulacion.fromMap(id, map)
    }
}
