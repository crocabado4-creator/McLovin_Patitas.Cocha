package com.patitascocha.data.model

enum class TamanoMascota(val valor: String, val etiqueta: String) {
    PEQUENO("pequeno", "Pequeño"),
    MEDIANO("mediano", "Mediano"),
    GRANDE("grande", "Grande");

    companion object {
        fun from(valor: String?): TamanoMascota? =
            entries.firstOrNull { it.valor == valor }
    }
}
