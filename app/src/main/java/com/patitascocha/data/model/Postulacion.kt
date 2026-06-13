package com.patitascocha.data.model

data class RespuestasFormulario(
    val vivienda: String = "",
    val otrasMascotas: String = "",
    val experiencia: String = "",
) {
    fun toMap(): Map<String, String> = mapOf(
        "vivienda" to vivienda,
        "otras_mascotas" to otrasMascotas,
        "experiencia" to experiencia,
    )

    companion object {
        fun fromMap(map: Map<*, *>?): RespuestasFormulario {
            if (map == null) return RespuestasFormulario()
            return RespuestasFormulario(
                vivienda = map["vivienda"] as? String ?: "",
                otrasMascotas = map["otras_mascotas"] as? String ?: "",
                experiencia = map["experiencia"] as? String ?: "",
            )
        }
    }
}

data class Postulacion(
    val id: String = "",
    val idMascota: String = "",
    val idAdoptante: String = "",
    val respuestasFormulario: RespuestasFormulario = RespuestasFormulario(),
    val estadoSolicitud: String = EstadoSolicitud.PENDIENTE.valor,
    val fecha: Long = 0L,
) {
    val estadoEnum: EstadoSolicitud?
        get() = EstadoSolicitud.from(estadoSolicitud)

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "id_mascota" to idMascota,
        "id_adoptante" to idAdoptante,
        "respuestas_formulario" to respuestasFormulario.toMap(),
        "estado_solicitud" to estadoSolicitud,
        "fecha" to fecha,
    )

    companion object {
        fun fromMap(id: String, map: Map<*, *>?): Postulacion {
            if (map == null) return Postulacion(id = id)
            @Suppress("UNCHECKED_CAST")
            val respuestas = map["respuestas_formulario"] as? Map<*, *>
            return Postulacion(
                id = id,
                idMascota = map["id_mascota"] as? String ?: "",
                idAdoptante = map["id_adoptante"] as? String ?: "",
                respuestasFormulario = RespuestasFormulario.fromMap(respuestas),
                estadoSolicitud = map["estado_solicitud"] as? String ?: EstadoSolicitud.PENDIENTE.valor,
                fecha = (map["fecha"] as? Number)?.toLong() ?: 0L,
            )
        }
    }
}

data class PostulacionConDetalle(
    val postulacion: Postulacion,
    val nombreMascota: String = "",
    val fotoMascota: String? = null,
    val nombreAdoptante: String = "",
    val correoAdoptante: String = "",
    val telefonoAdoptante: String = "",
)
