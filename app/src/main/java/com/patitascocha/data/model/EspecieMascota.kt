package com.patitascocha.data.model

enum class EspecieMascota(val valor: String, val etiqueta: String) {
    PERRO("perro", "Perro"),
    GATO("gato", "Gato"),
    OTRO("otro", "Otro");

    companion object {
        fun from(valor: String?): EspecieMascota? =
            entries.firstOrNull { it.valor == valor }
    }
}
