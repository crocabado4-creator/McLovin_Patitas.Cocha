package com.patitascocha.data.model

data class Usuario(
    val id: String = "",
    val email: String = "",
    val nombre: String = "",
    val rol: String = RolUsuario.ADOPTANTE.valor,
    val telefono: String = "",
    val fechaRegistro: Long = 0L,
) {
    val rolEnum: RolUsuario?
        get() = RolUsuario.from(rol)

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "email" to email,
        "nombre" to nombre,
        "rol" to rol,
        "telefono" to telefono,
        "fecha_registro" to fechaRegistro,
    )

    companion object {
        fun fromMap(id: String, map: Map<*, *>?): Usuario {
            if (map == null) return Usuario(id = id)
            return Usuario(
                id = id,
                email = map["email"] as? String ?: "",
                nombre = map["nombre"] as? String ?: "",
                rol = map["rol"] as? String ?: RolUsuario.ADOPTANTE.valor,
                telefono = map["telefono"] as? String ?: "",
                fechaRegistro = (map["fecha_registro"] as? Number)?.toLong() ?: 0L,
            )
        }
    }
}
