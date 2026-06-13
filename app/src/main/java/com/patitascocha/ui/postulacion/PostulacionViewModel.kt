package com.patitascocha.ui.postulacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patitascocha.data.FirebaseProvider
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.data.model.RespuestasFormulario
import com.patitascocha.data.repository.MascotaRepository
import com.patitascocha.data.repository.PostulacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostulacionViewModel(
    private val repository: PostulacionRepository = PostulacionRepository(
        database = FirebaseProvider.database,
        mascotaRepository = MascotaRepository()
    ),
) : ViewModel() {

    private val _listState = MutableStateFlow(PostulacionListUiState())
    val listState: StateFlow<PostulacionListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(PostulacionFormUiState())
    val formState: StateFlow<PostulacionFormUiState> = _formState.asStateFlow()

    fun cargarPorAdoptante(adoptanteId: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.listarPorAdoptante(adoptanteId)) {
                is OperationResult.Success -> _listState.update {
                    it.copy(isLoading = false, postulaciones = result.data)
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cargarPorRescatista(rescatistaId: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.listarPorRescatista(rescatistaId)) {
                is OperationResult.Success -> _listState.update {
                    it.copy(isLoading = false, postulaciones = result.data)
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun enviarPostulacion(
        adoptanteId: String,
        mascotaId: String,
        form: PostulacionFormState,
    ) {
        when {
            form.experiencia.isBlank() -> {
                _formState.update { it.copy(errorMessage = "Describe tu experiencia con mascotas.") }
                return
            }
        }

        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null, enviada = false) }
            val respuestas = RespuestasFormulario(
                vivienda = form.vivienda.valor,
                otrasMascotas = form.otrasMascotas,
                experiencia = form.experiencia.trim(),
            )
            when (val result = repository.crearPostulacion(adoptanteId, mascotaId, respuestas)) {
                is OperationResult.Success -> {
                    _formState.update { it.copy(isLoading = false, enviada = true) }
                    _listState.update { state ->
                        val detalle = com.patitascocha.data.model.PostulacionConDetalle(
                            postulacion = result.data,
                            nombreMascota = "",
                        )
                        state.copy(
                            postulaciones = listOf(detalle) + state.postulaciones,
                            mensajeExito = "Postulación enviada correctamente",
                        )
                    }
                }
                is OperationResult.Error -> _formState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun aprobar(rescatistaId: String, postulacionId: String) {
        gestionarEstado(rescatistaId, postulacionId, EstadoSolicitud.APROBADA, esRescatista = true)
    }

    fun rechazar(rescatistaId: String, postulacionId: String) {
        gestionarEstado(rescatistaId, postulacionId, EstadoSolicitud.RECHAZADA, esRescatista = true)
    }

    fun completarAdopcion(rescatistaId: String, postulacionId: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.completarAdopcion(rescatistaId, postulacionId)) {
                is OperationResult.Success -> _listState.update { state ->
                    state.copy(
                        isLoading = false,
                        postulaciones = state.postulaciones.map { item ->
                            if (item.postulacion.idMascota == result.data.idMascota) {
                                when {
                                    item.postulacion.id == postulacionId -> 
                                        item.copy(postulacion = item.postulacion.copy(estadoSolicitud = EstadoSolicitud.APROBADA.valor))
                                    item.postulacion.estadoSolicitud == EstadoSolicitud.PENDIENTE.valor ->
                                        item.copy(
                                            postulacion = item.postulacion.copy(
                                                estadoSolicitud = EstadoSolicitud.RECHAZADA.valor,
                                            ),
                                        )
                                    else -> item
                                }
                            } else {
                                item
                            }
                        },
                        mensajeExito = "¡Adopción completada! La mascota fue marcada como adoptada.",
                    )
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cancelar(adoptanteId: String, postulacionId: String) {
        gestionarEstado(adoptanteId, postulacionId, EstadoSolicitud.CANCELADA, esRescatista = false)
    }

    private fun gestionarEstado(
        userId: String,
        postulacionId: String,
        estado: EstadoSolicitud,
        esRescatista: Boolean,
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (esRescatista) {
                when (estado) {
                    EstadoSolicitud.APROBADA ->
                        repository.cambiarEstadoRescatista(userId, postulacionId, EstadoSolicitud.APROBADA)
                    EstadoSolicitud.RECHAZADA ->
                        repository.cambiarEstadoRescatista(userId, postulacionId, EstadoSolicitud.RECHAZADA)
                    else -> OperationResult.Error("Acción no permitida.")
                }
            } else {
                repository.cancelarPostulacion(userId, postulacionId)
            }

            when (result) {
                is OperationResult.Success -> _listState.update { state ->
                    state.copy(
                        isLoading = false,
                        postulaciones = state.postulaciones.map { item ->
                            if (item.postulacion.id == postulacionId) {
                                item.copy(postulacion = result.data)
                            } else {
                                item
                            }
                        },
                        mensajeExito = when (estado) {
                            EstadoSolicitud.APROBADA -> "Postulación aprobada"
                            EstadoSolicitud.RECHAZADA -> "Postulación rechazada"
                            EstadoSolicitud.CANCELADA -> "Postulación cancelada"
                            else -> "Estado actualizado"
                        },
                    )
                }
                is OperationResult.Error -> _listState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun limpiarErrorForm() {
        _formState.update { it.copy(errorMessage = null) }
    }

    fun resetForm() {
        _formState.value = PostulacionFormUiState()
    }

    fun consumirMensajeExito() {
        _listState.update { it.copy(mensajeExito = null) }
    }
}
