package com.patitascocha.ui.postulacion

import com.patitascocha.data.model.PostulacionConDetalle
import com.patitascocha.data.model.TipoVivienda

data class PostulacionListUiState(
    val isLoading: Boolean = false,
    val postulaciones: List<PostulacionConDetalle> = emptyList(),
    val errorMessage: String? = null,
    val mensajeExito: String? = null,
)

data class PostulacionFormUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val enviada: Boolean = false,
)

data class PostulacionFormState(
    val vivienda: TipoVivienda = TipoVivienda.CASA,
    val otrasMascotas: String = "no",
    val experiencia: String = "",
)
