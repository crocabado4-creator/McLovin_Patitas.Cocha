package com.patitascocha.data.model

enum class RolUsuario(val valor: String) {
    ADOPTANTE("adoptante"),
    RESCATISTA("rescatista");

    companion object {
        fun from(valor: String?): RolUsuario? =
            entries.firstOrNull { it.valor == valor }
    }
}
