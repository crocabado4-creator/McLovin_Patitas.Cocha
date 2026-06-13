package com.patitascocha.ui.catalogo

import com.patitascocha.data.model.EspecieMascota
import com.patitascocha.data.model.Mascota
import com.patitascocha.data.model.TamanoMascota

data class CatalogoFiltros(
    val especie: EspecieMascota? = null,
    val tamano: TamanoMascota? = null,
)

data class CatalogoUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val filtros: CatalogoFiltros = CatalogoFiltros(),
    val totalSinFiltrar: Int = 0,
    val errorMessage: String? = null,
)
