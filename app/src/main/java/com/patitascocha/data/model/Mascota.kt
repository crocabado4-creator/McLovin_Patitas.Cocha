package com.patitascocha.data.model

data class Mascota(
    val id: String = "",
    val nombre: String = "",
    val especie: String = EspecieMascota.PERRO.valor,
    val edad: Int = 0,
    val tamano: String = TamanoMascota.MEDIANO.valor,
    val descripcion: String = "",
    val fotos: List<String> = emptyList(),
    val estadoAdopcion: String = EstadoAdopcion.DISPONIBLE.valor,
    val idRescatista: String = "",
    val fechaPublicacion: Long = 0L,
) {
    val especieEnum: EspecieMascota?
        get() = EspecieMascota.from(especie)

    val tamanoEnum: TamanoMascota?
        get() = TamanoMascota.from(tamano)

    val estadoEnum: EstadoAdopcion?
        get() = EstadoAdopcion.from(estadoAdopcion)

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "nombre" to nombre,
        "especie" to especie,
        "edad" to edad,
        "tamano" to tamano,
        "descripcion" to descripcion,
        "fotos" to fotos,
        "estado_adopcion" to estadoAdopcion,
        "id_rescatista" to idRescatista,
        "fecha_publicacion" to fechaPublicacion,
    )

    companion object {
        fun fromMap(id: String, map: Map<*, *>?): Mascota {
            if (map == null) return Mascota(id = id)
            @Suppress("UNCHECKED_CAST")
            val fotosRaw = map["fotos"] as? List<String>
                ?: (map["fotos"] as? List<*>)?.mapNotNull { it as? String }
                ?: emptyList()
            return Mascota(
                id = id,
                nombre = map["nombre"] as? String ?: "",
                especie = map["especie"] as? String ?: EspecieMascota.PERRO.valor,
                edad = (map["edad"] as? Number)?.toInt() ?: 0,
                tamano = map["tamano"] as? String ?: TamanoMascota.MEDIANO.valor,
                descripcion = map["descripcion"] as? String ?: "",
                fotos = fotosRaw,
                estadoAdopcion = map["estado_adopcion"] as? String ?: EstadoAdopcion.DISPONIBLE.valor,
                idRescatista = map["id_rescatista"] as? String ?: "",
                fechaPublicacion = (map["fecha_publicacion"] as? Number)?.toLong() ?: 0L,
            )
        }
    }
}
