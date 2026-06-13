package com.patitascocha.data.repository

import com.google.firebase.database.DatabaseReference
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.data.model.Postulacion
import com.patitascocha.data.model.PostulacionConDetalle
import com.patitascocha.data.model.RespuestasFormulario
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PostulacionRepository(
    private val database: DatabaseReference,
    private val mascotaRepository: MascotaRepository
) {

    suspend fun crearPostulacion(
        idAdoptante: String,
        idMascota: String,
        respuestas: RespuestasFormulario
    ): OperationResult<Postulacion> {
        return try {
            val id = UUID.randomUUID().toString()
            val postulacion = Postulacion(
                id = id,
                idMascota = idMascota,
                idAdoptante = idAdoptante,
                respuestasFormulario = respuestas,
                estadoSolicitud = EstadoSolicitud.PENDIENTE.valor,
                fecha = System.currentTimeMillis()
            )
            database.child("postulaciones").child(id).setValue(postulacion.toMap()).await()
            OperationResult.Success(postulacion)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun listarPorAdoptante(idAdoptante: String): OperationResult<List<PostulacionConDetalle>> {
        return try {
            val snap = database.child("postulaciones")
                .orderByChild("id_adoptante")
                .equalTo(idAdoptante)
                .get().await()
            OperationResult.Success(mapearListaConDetalle(snap))
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun listarPorRescatista(idRescatista: String): OperationResult<List<PostulacionConDetalle>> {
        return try {
            val resultMascotas = mascotaRepository.listarMascotasDeRescatista(idRescatista)
            if (resultMascotas is OperationResult.Error) return OperationResult.Error(resultMascotas.message)
            
            val mascotasIds = (resultMascotas as OperationResult.Success).data.map { it.id }.toSet()
            
            val snap = database.child("postulaciones").get().await()
            val todas = mapearListaConDetalle(snap)
            val filtradas = todas.filter { it.postulacion.idMascota in mascotasIds }
            
            OperationResult.Success(filtradas)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun cambiarEstadoRescatista(
        rescatistaId: String,
        idPostulacion: String,
        nuevoEstado: EstadoSolicitud
    ): OperationResult<Postulacion> {
        return try {
            val snap = database.child("postulaciones").child(idPostulacion).get().await()
            if (!snap.exists()) return OperationResult.Error("La postulación no existe.")
            
            @Suppress("UNCHECKED_CAST")
            val postulacion = Postulacion.fromMap(idPostulacion, snap.value as? Map<*, *>)
            
            val resultMascota = mascotaRepository.obtenerMascota(postulacion.idMascota)
            if (resultMascota is OperationResult.Error) return OperationResult.Error(resultMascota.message)
            if ((resultMascota as OperationResult.Success).data.idRescatista != rescatistaId) {
                return OperationResult.Error("No tienes permiso sobre esta mascota.")
            }

            val actualizada = postulacion.copy(estadoSolicitud = nuevoEstado.valor)
            database.child("postulaciones").child(idPostulacion).child("estado_solicitud").setValue(nuevoEstado.valor).await()
            
            OperationResult.Success(actualizada)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun completarAdopcion(rescatistaId: String, idPostulacion: String): OperationResult<Postulacion> {
        return try {
            val snap = database.child("postulaciones").child(idPostulacion).get().await()
            if (!snap.exists()) return OperationResult.Error("La postulación no existe.")
            
            @Suppress("UNCHECKED_CAST")
            val postulacion = Postulacion.fromMap(idPostulacion, snap.value as? Map<*, *>)
            
            database.child("postulaciones").child(idPostulacion).child("estado_solicitud").setValue(EstadoSolicitud.APROBADA.valor).await()
            
            val resultMascota = mascotaRepository.obtenerMascota(postulacion.idMascota)
            if (resultMascota is OperationResult.Success) {
                val mascota = resultMascota.data
                mascotaRepository.actualizarMascota(
                    rescatistaId = rescatistaId,
                    mascotaId = mascota.id,
                    nombre = mascota.nombre,
                    especie = mascota.especie,
                    edad = mascota.edad,
                    tamano = mascota.tamano,
                    descripcion = mascota.descripcion,
                    estadoAdopcion = EstadoAdopcion.ADOPTADO.valor,
                    fotosUrlsMantener = mascota.fotos,
                    fotosNuevasUri = emptyList(),
                    fechaPublicacion = mascota.fechaPublicacion
                )
            }
            
            val otrasSnap = database.child("postulaciones")
                .orderByChild("id_mascota")
                .equalTo(postulacion.idMascota)
                .get().await()
            
            otrasSnap.children.forEach { child ->
                if (child.key != idPostulacion) {
                    val estado = child.child("estado_solicitud").value as? String
                    if (estado == EstadoSolicitud.PENDIENTE.valor) {
                        child.ref.child("estado_solicitud").setValue(EstadoSolicitud.RECHAZADA.valor)
                    }
                }
            }

            OperationResult.Success(postulacion.copy(estadoSolicitud = EstadoSolicitud.APROBADA.valor))
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun cancelarPostulacion(adoptanteId: String, idPostulacion: String): OperationResult<Postulacion> {
        return try {
            val snap = database.child("postulaciones").child(idPostulacion).get().await()
            if (!snap.exists()) return OperationResult.Error("La postulación no existe.")
            
            @Suppress("UNCHECKED_CAST")
            val postulacion = Postulacion.fromMap(idPostulacion, snap.value as? Map<*, *>)
            
            if (postulacion.idAdoptante != adoptanteId) {
                return OperationResult.Error("No puedes cancelar una postulación que no es tuya.")
            }

            database.child("postulaciones").child(idPostulacion).child("estado_solicitud").setValue(EstadoSolicitud.CANCELADA.valor).await()
            
            OperationResult.Success(postulacion.copy(estadoSolicitud = EstadoSolicitud.CANCELADA.valor))
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    private suspend fun mapearListaConDetalle(snap: com.google.firebase.database.DataSnapshot): List<PostulacionConDetalle> = coroutineScope {
        snap.children.mapNotNull { child ->
            val map = child.value as? Map<*, *> ?: return@mapNotNull null
            val id = child.key ?: return@mapNotNull null
            Postulacion.fromMap(id, map)
        }.map { postulacion ->
            async { construirDetalle(postulacion) }
        }.awaitAll()
    }

    private suspend fun construirDetalle(postulacion: Postulacion): PostulacionConDetalle {
        val (nombreMascota, fotoMascota) = when (val m = mascotaRepository.obtenerMascota(postulacion.idMascota)) {
            is OperationResult.Success -> Pair(m.data.nombre, m.data.fotos.firstOrNull())
            is OperationResult.Error -> Pair("Mascota", null)
        }
        
        val idUser = postulacion.idAdoptante
        if (idUser.isBlank()) {
            return PostulacionConDetalle(postulacion, nombreMascota, fotoMascota, "Adoptante anónimo")
        }

        val snapshotUsuario = database.child("usuarios").child(idUser).get().await()
        var nombreAdoptante = "Adoptante"
        var correoAdoptante = "No disponible"
        var telefonoAdoptante = "No disponible"
        
        if (snapshotUsuario.exists()) {
            nombreAdoptante = snapshotUsuario.child("nombre").value?.toString() ?: "Adoptante"
            correoAdoptante = snapshotUsuario.child("email").value?.toString() 
                ?: snapshotUsuario.child("correo").value?.toString() 
                ?: "No disponible"
            telefonoAdoptante = snapshotUsuario.child("telefono").value?.toString() 
                ?: snapshotUsuario.child("celular").value?.toString() 
                ?: "No disponible"
        }
        
        return PostulacionConDetalle(
            postulacion = postulacion,
            nombreMascota = nombreMascota,
            fotoMascota = fotoMascota,
            nombreAdoptante = nombreAdoptante,
            correoAdoptante = correoAdoptante,
            telefonoAdoptante = telefonoAdoptante
        )
    }

    private fun mapError(e: Exception): String = when {
        e.message?.contains("Permission denied", ignoreCase = true) == true ->
            "Permiso denegado. Revisa las reglas de Firebase."
        e.message?.contains("network", ignoreCase = true) == true ->
            "Sin conexión. Revisa tu internet."
        else -> e.message ?: "Error en la postulación."
    }
}
