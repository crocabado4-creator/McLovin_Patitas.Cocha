package com.patitascocha.data.model

enum class EstadoAdopcion(val valor: String, val etiqueta: String) {
    DISPONIBLE("disponible", "Disponible"),
    EN_PROCESO("en_proceso", "En proceso"),
    ADOPTADO("adoptado", "Adoptado");

    companion object {
        fun from(valor: String?): EstadoAdopcion? =
            entries.firstOrNull { it.valor == valor }
    }
}
