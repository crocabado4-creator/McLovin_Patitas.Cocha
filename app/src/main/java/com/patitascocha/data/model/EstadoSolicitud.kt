package com.patitascocha.data.model

enum class EstadoSolicitud(val valor: String, val etiqueta: String) {
    PENDIENTE("pendiente", "Pendiente"),
    APROBADA("aprobada", "Aprobada"),
    RECHAZADA("rechazada", "Rechazada"),
    CANCELADA("cancelada", "Cancelada");

    companion object {
        fun from(valor: String?): EstadoSolicitud? =
            entries.firstOrNull { it.valor == valor }
    }
}
