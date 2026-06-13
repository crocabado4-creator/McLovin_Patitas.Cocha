package com.patitascocha.data.model

enum class TipoVivienda(val valor: String, val etiqueta: String) {
    CASA("casa", "Casa"),
    DEPARTAMENTO("departamento", "Departamento"),
    QUINTA("quinta", "Quinta / campo");

    companion object {
        fun from(valor: String?): TipoVivienda? =
            entries.firstOrNull { it.valor == valor }
    }
}
