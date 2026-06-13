package com.patitascocha.ui.mascota

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patitascocha.data.OperationResult
import com.patitascocha.data.repository.MascotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MascotaViewModel(
    private val repository: MascotaRepository = MascotaRepository(),
) : ViewModel() {

    private val _listState = MutableStateFlow(MascotaListUiState())
    val listState: StateFlow<MascotaListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(MascotaFormUiState())
    val formState: StateFlow<MascotaFormUiState> = _formState.asStateFlow()

    fun cargarMascotas(rescatistaId: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.listarMascotasDeRescatista(rescatistaId)) {
                is OperationResult.Success -> _listState.update {
                    it.copy(isLoading = false, mascotas = result.data)
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cargarMascotaParaEdicion(mascotaId: String, onLoaded: (MascotaFormState) -> Unit) {
        viewModelScope.launch {
            _formState.update { it.copy(cargandoEdicion = true, errorMessage = null) }
            when (val result = repository.obtenerMascota(mascotaId)) {
                is OperationResult.Success -> {
                    val form = MascotaFormState.fromMascota(result.data)
                    _formState.update { it.copy(cargandoEdicion = false) }
                    onLoaded(form)
                }
                is OperationResult.Error -> _formState.update {
                    it.copy(cargandoEdicion = false, errorMessage = result.message)
                }
            }
        }
    }

    fun publicarMascota(rescatistaId: String, form: MascotaFormState) {
        if (!validarFormulario(form, esEdicion = false)) return

        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null, guardado = false) }
            when (
                val result = repository.publicarMascota(
                    rescatistaId = rescatistaId,
                    nombre = form.nombre,
                    especie = form.especie.valor,
                    edad = form.edad.toInt(),
                    tamano = form.tamano.valor,
                    descripcion = form.descripcion,
                    fotosUri = form.fotosUri,
                )
            ) {
                is OperationResult.Success -> {
                    _formState.update { it.copy(isLoading = false, guardado = true) }
                    _listState.update { state ->
                        state.copy(
                            mascotas = listOf(result.data) + state.mascotas,
                            mensajeExito = "Mascota registrada. Ya visible en el catálogo de adopción.",
                        )
                    }
                }
                is OperationResult.Error -> _formState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun actualizarMascota(rescatistaId: String, form: MascotaFormState) {
        val mascotaId = form.mascotaId ?: return
        if (!validarFormulario(form, esEdicion = true)) return

        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null, guardado = false) }
            when (
                val result = repository.actualizarMascota(
                    rescatistaId = rescatistaId,
                    mascotaId = mascotaId,
                    nombre = form.nombre,
                    especie = form.especie.valor,
                    edad = form.edad.toInt(),
                    tamano = form.tamano.valor,
                    descripcion = form.descripcion,
                    estadoAdopcion = form.estado.valor,
                    fotosUrlsMantener = form.fotosUrls,
                    fotosNuevasUri = form.fotosUri,
                    fechaPublicacion = form.fechaPublicacion,
                )
            ) {
                is OperationResult.Success -> {
                    _formState.update { it.copy(isLoading = false, guardado = true) }
                    _listState.update { state ->
                        state.copy(
                            mascotas = state.mascotas.map {
                                if (it.id == result.data.id) result.data else it
                            },
                            mensajeExito = "Cambios guardados",
                        )
                    }
                }
                is OperationResult.Error -> _formState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun eliminarMascota(rescatistaId: String, mascotaId: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.eliminarMascota(rescatistaId, mascotaId)) {
                is OperationResult.Success -> _listState.update { state ->
                    state.copy(
                        isLoading = false,
                        mascotas = state.mascotas.filter { it.id != mascotaId },
                        mensajeExito = "Mascota eliminada",
                    )
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun validarFormulario(form: MascotaFormState, esEdicion: Boolean): Boolean {
        when {
            form.nombre.isBlank() -> {
                _formState.update { it.copy(errorMessage = "Ingresa el nombre de la mascota.") }
                return false
            }
            form.descripcion.isBlank() -> {
                _formState.update { it.copy(errorMessage = "Agrega una descripción.") }
                return false
            }
            form.edad.toIntOrNull() == null || form.edad.toInt() < 0 -> {
                _formState.update { it.copy(errorMessage = "Ingresa una edad válida (años).") }
                return false
            }
            form.totalFotos == 0 -> {
                _formState.update { it.copy(errorMessage = "Agrega al menos una foto.") }
                return false
            }
            form.totalFotos > MascotaRepository.MAX_FOTOS -> {
                _formState.update { it.copy(errorMessage = "Máximo ${MascotaRepository.MAX_FOTOS} fotos.") }
                return false
            }
        }
        return true
    }

    fun limpiarErrorLista() {
        _listState.update { it.copy(errorMessage = null) }
    }

    fun limpiarErrorForm() {
        _formState.update { it.copy(errorMessage = null) }
    }

    fun resetForm() {
        _formState.value = MascotaFormUiState()
    }

    fun consumirMensajeExito() {
        _listState.update { it.copy(mensajeExito = null) }
    }
}
