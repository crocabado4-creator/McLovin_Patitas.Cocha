package com.patitascocha.ui.mascota

import android.net.Uri
import com.patitascocha.data.model.EspecieMascota
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.Mascota
import com.patitascocha.data.model.TamanoMascota

data class MascotaListUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val errorMessage: String? = null,
    val mensajeExito: String? = null,
)

data class MascotaFormUiState(
    val isLoading: Boolean = false,
    val cargandoEdicion: Boolean = false,
    val errorMessage: String? = null,
    val guardado: Boolean = false,
)

data class MascotaFormState(
    val mascotaId: String? = null,
    val nombre: String = "",
    val especie: EspecieMascota = EspecieMascota.PERRO,
    val edad: String = "",
    val tamano: TamanoMascota = TamanoMascota.MEDIANO,
    val descripcion: String = "",
    val estado: EstadoAdopcion = EstadoAdopcion.DISPONIBLE,
    val fotosUrls: List<String> = emptyList(),
    val fotosUri: List<Uri> = emptyList(),
    val fechaPublicacion: Long = 0L,
) {
    val esEdicion: Boolean get() = mascotaId != null
    val totalFotos: Int get() = fotosUrls.size + fotosUri.size

    companion object {
        fun fromMascota(mascota: Mascota) = MascotaFormState(
            mascotaId = mascota.id,
            nombre = mascota.nombre,
            especie = mascota.especieEnum ?: EspecieMascota.PERRO,
            edad = mascota.edad.toString(),
            tamano = mascota.tamanoEnum ?: TamanoMascota.MEDIANO,
            descripcion = mascota.descripcion,
            estado = mascota.estadoEnum ?: EstadoAdopcion.DISPONIBLE,
            fotosUrls = mascota.fotos,
            fotosUri = emptyList(),
            fechaPublicacion = mascota.fechaPublicacion,
        )
    }
}
