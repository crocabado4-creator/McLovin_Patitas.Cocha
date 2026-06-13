package com.patitascocha.data.repository

import android.net.Uri
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.patitascocha.data.FirebaseProvider
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.Mascota
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MascotaRepository(
    private val database: DatabaseReference = FirebaseProvider.database,
    private val storage: FirebaseStorage = FirebaseProvider.storage,
) {
    suspend fun obtenerMascota(mascotaId: String): OperationResult<Mascota> {
        return try {
            val snap = database.child("mascotas").child(mascotaId).get().await()
            if (!snap.exists()) {
                return OperationResult.Error("La mascota no existe.")
            }
            @Suppress("UNCHECKED_CAST")
            OperationResult.Success(Mascota.fromMap(mascotaId, snap.value as? Map<*, *>))
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun publicarMascota(
        rescatistaId: String,
        nombre: String,
        especie: String,
        edad: Int,
        tamano: String,
        descripcion: String,
        fotosUri: List<Uri>,
    ): OperationResult<Mascota> {
        if (fotosUri.isEmpty()) {
            return OperationResult.Error("Agrega al menos una foto de la mascota.")
        }
        if (fotosUri.size > MAX_FOTOS) {
            return OperationResult.Error("Máximo $MAX_FOTOS fotos por publicación.")
        }

        return try {
            val mascotaId = database.child("mascotas").push().key
                ?: return OperationResult.Error("No se pudo generar el identificador.")

            val urlsFotos = subirFotos(rescatistaId, mascotaId, fotosUri)
            val mascota = Mascota(
                id = mascotaId,
                nombre = nombre.trim(),
                especie = especie,
                edad = edad,
                tamano = tamano,
                descripcion = descripcion.trim(),
                fotos = urlsFotos,
                estadoAdopcion = EstadoAdopcion.DISPONIBLE.valor,
                idRescatista = rescatistaId,
                fechaPublicacion = System.currentTimeMillis(),
            )

            val updates = mapOf(
                "/mascotas/$mascotaId" to mascota.toMap(),
                "/mascotas_por_rescatista/$rescatistaId/$mascotaId" to true,
            )
            database.updateChildren(updates).await()
            OperationResult.Success(mascota)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun actualizarMascota(
        rescatistaId: String,
        mascotaId: String,
        nombre: String,
        especie: String,
        edad: Int,
        tamano: String,
        descripcion: String,
        estadoAdopcion: String,
        fotosUrlsMantener: List<String>,
        fotosNuevasUri: List<Uri>,
        fechaPublicacion: Long,
    ): OperationResult<Mascota> {
        val totalFotos = fotosUrlsMantener.size + fotosNuevasUri.size
        if (totalFotos == 0) {
            return OperationResult.Error("Debe quedar al menos una foto.")
        }
        if (totalFotos > MAX_FOTOS) {
            return OperationResult.Error("Máximo $MAX_FOTOS fotos.")
        }

        return try {
            val existente = when (val loaded = obtenerMascota(mascotaId)) {
                is OperationResult.Success -> loaded.data
                is OperationResult.Error -> return loaded
            }
            if (existente.idRescatista != rescatistaId) {
                return OperationResult.Error("No tienes permiso para editar esta mascota.")
            }

            val urlsNuevas = subirFotos(rescatistaId, mascotaId, fotosNuevasUri)
            val fotosFinales = fotosUrlsMantener + urlsNuevas
            val fotosEliminadas = existente.fotos.filter { it !in fotosUrlsMantener }
            eliminarFotosPorUrl(fotosEliminadas)

            val mascota = Mascota(
                id = mascotaId,
                nombre = nombre.trim(),
                especie = especie,
                edad = edad,
                tamano = tamano,
                descripcion = descripcion.trim(),
                fotos = fotosFinales,
                estadoAdopcion = estadoAdopcion,
                idRescatista = rescatistaId,
                fechaPublicacion = fechaPublicacion,
            )

            database.child("mascotas").child(mascotaId).setValue(mascota.toMap()).await()
            OperationResult.Success(mascota)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun eliminarMascota(
        rescatistaId: String,
        mascotaId: String,
    ): OperationResult<Unit> {
        return try {
            val existente = when (val loaded = obtenerMascota(mascotaId)) {
                is OperationResult.Success -> loaded.data
                is OperationResult.Error -> return loaded
            }
            if (existente.idRescatista != rescatistaId) {
                return OperationResult.Error("No tienes permiso para eliminar esta mascota.")
            }

            eliminarCarpetaStorage(rescatistaId, mascotaId)
            eliminarFotosPorUrl(existente.fotos)

            val updates = mapOf<String, Any?>(
                "/mascotas/$mascotaId" to null,
                "/mascotas_por_rescatista/$rescatistaId/$mascotaId" to null,
            )
            database.updateChildren(updates).await()
            OperationResult.Success(Unit)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun listarMascotasDisponibles(): OperationResult<List<Mascota>> {
        return try {
            val snap = database.child("mascotas").get().await()
            if (!snap.exists()) {
                return OperationResult.Success(emptyList())
            }

            val mascotas = snap.children.mapNotNull { child ->
                @Suppress("UNCHECKED_CAST")
                val map = child.value as? Map<*, *> ?: return@mapNotNull null
                Mascota.fromMap(child.key ?: return@mapNotNull null, map)
            }
                .filter { it.estadoAdopcion == EstadoAdopcion.DISPONIBLE.valor }
                .sortedByDescending { it.fechaPublicacion }

            OperationResult.Success(mascotas)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun listarMascotasDeRescatista(rescatistaId: String): OperationResult<List<Mascota>> {
        return try {
            val indice = database.child("mascotas_por_rescatista").child(rescatistaId).get().await()
            if (!indice.exists()) {
                return OperationResult.Success(emptyList())
            }
            @Suppress("UNCHECKED_CAST")
            val ids = (indice.value as? Map<String, *>)
                ?.keys
                ?.toList()
                ?: emptyList()

            if (ids.isEmpty()) {
                return OperationResult.Success(emptyList())
            }

            val mascotas = ids.mapNotNull { id ->
                val snap = database.child("mascotas").child(id).get().await()
                if (!snap.exists()) return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                Mascota.fromMap(id, snap.value as? Map<*, *>)
            }.sortedByDescending { it.fechaPublicacion }

            OperationResult.Success(mascotas)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    // --- FAVORITOS ---

    suspend fun esFavorito(userId: String, mascotaId: String): Boolean {
        return try {
            val snap = database.child("favoritos_por_usuario").child(userId).child(mascotaId).get().await()
            snap.exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun toggleFavorito(userId: String, mascotaId: String): OperationResult<Boolean> {
        return try {
            val ref = database.child("favoritos_por_usuario").child(userId).child(mascotaId)
            val snapshot = ref.get().await()
            val nuevoEstado = if (snapshot.exists()) {
                ref.removeValue().await()
                false
            } else {
                ref.setValue(true).await()
                true
            }
            OperationResult.Success(nuevoEstado)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    suspend fun listarFavoritos(userId: String): OperationResult<List<Mascota>> {
        return try {
            val snapIds = database.child("favoritos_por_usuario").child(userId).get().await()
            if (!snapIds.exists()) return OperationResult.Success(emptyList())

            val ids = snapIds.children.mapNotNull { it.key }
            val mascotas = ids.mapNotNull { id ->
                val snap = database.child("mascotas").child(id).get().await()
                if (!snap.exists()) return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                Mascota.fromMap(id, snap.value as? Map<*, *>)
            }
            OperationResult.Success(mascotas)
        } catch (e: Exception) {
            OperationResult.Error(mapError(e))
        }
    }

    private suspend fun subirFotos(
        rescatistaId: String,
        mascotaId: String,
        uris: List<Uri>,
    ): List<String> {
        return uris.mapIndexed { index, uri ->
            val nombreArchivo = "${UUID.randomUUID()}_$index.jpg"
            val ref: StorageReference = storage.reference
                .child("mascotas")
                .child(rescatistaId)
                .child(mascotaId)
                .child(nombreArchivo)
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        }
    }

    private suspend fun eliminarFotosPorUrl(urls: List<String>) {
        urls.forEach { url ->
            try {
                storage.getReferenceFromUrl(url).delete().await()
            } catch (_: Exception) {
                // Puede fallar si el archivo ya no existe
            }
        }
    }

    private suspend fun eliminarCarpetaStorage(rescatistaId: String, mascotaId: String) {
        try {
            val folder = storage.reference
                .child("mascotas")
                .child(rescatistaId)
                .child(mascotaId)
            val listResult = folder.listAll().await()
            listResult.items.forEach { it.delete().await() }
            listResult.prefixes.forEach { prefix ->
                prefix.listAll().await().items.forEach { it.delete().await() }
            }
        } catch (_: Exception) {
            // listAll requiere permisos; las URLs se eliminan por separado
        }
    }

    private fun mapError(e: Exception): String = when {
        e.message?.contains("Permission denied", ignoreCase = true) == true ->
            "Permiso denegado. Revisa reglas de Storage o Realtime Database."
        e.message?.contains("Object does not exist", ignoreCase = true) == true ->
            "Error al obtener la URL de la imagen. Verifica Firebase Storage."
        e.message?.contains("network", ignoreCase = true) == true ->
            "Sin conexión. Revisa tu internet."
        else -> e.message ?: "Error en la operación."
    }

    companion object {
        const val MAX_FOTOS = 3
    }
}
