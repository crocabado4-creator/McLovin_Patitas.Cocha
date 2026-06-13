package com.patitascocha.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.EspecieMascota
import com.patitascocha.data.model.Mascota
import com.patitascocha.data.model.TamanoMascota
import com.patitascocha.data.repository.MascotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogoViewModel(
    private val repository: MascotaRepository = MascotaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

    private var todasDisponibles: List<Mascota> = emptyList()

    fun cargarCatalogo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.listarMascotasDisponibles()) {
                is OperationResult.Success -> {
                    todasDisponibles = result.data
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            totalSinFiltrar = result.data.size,
                            mascotas = aplicarFiltros(result.data, state.filtros),
                        )
                    }
                }
                is OperationResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun filtrarPorEspecie(especie: EspecieMascota?) {
        actualizarFiltros(_uiState.value.filtros.copy(especie = especie))
    }

    fun filtrarPorTamano(tamano: TamanoMascota?) {
        actualizarFiltros(_uiState.value.filtros.copy(tamano = tamano))
    }

    fun limpiarFiltros() {
        actualizarFiltros(CatalogoFiltros())
    }

    private fun actualizarFiltros(filtros: CatalogoFiltros) {
        _uiState.update { state ->
            state.copy(
                filtros = filtros,
                mascotas = aplicarFiltros(todasDisponibles, filtros),
            )
        }
    }

    private fun aplicarFiltros(
        mascotas: List<Mascota>,
        filtros: CatalogoFiltros,
    ): List<Mascota> = mascotas.filter { mascota ->
        val coincideEspecie = filtros.especie == null || mascota.especie == filtros.especie.valor
        val coincideTamano = filtros.tamano == null || mascota.tamano == filtros.tamano.valor
        coincideEspecie && coincideTamano
    }

    fun limpiarError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
