package com.patitascocha.ui.mascota

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.patitascocha.data.model.EspecieMascota
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.TamanoMascota
import com.patitascocha.data.repository.MascotaRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaFormScreen(
    rescatistaId: String,
    mascotaId: String?,
    onNavigateBack: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: MascotaViewModel,
) {
    val formUiState by viewModel.formState.collectAsState()
    var form by remember { mutableStateOf(MascotaFormState()) }
    var especieExpanded by remember { mutableStateOf(false) }
    var tamanoExpanded by remember { mutableStateOf(false) }
    var estadoExpanded by remember { mutableStateOf(false) }
    val esEdicion = mascotaId != null

    LaunchedEffect(mascotaId) {
        if (mascotaId != null) {
            viewModel.cargarMascotaParaEdicion(mascotaId) { loaded ->
                form = loaded
            }
        } else {
            viewModel.resetForm()
            form = MascotaFormState()
        }
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val espacio = MascotaRepository.MAX_FOTOS - form.totalFotos
            val nuevas = uris.take(espacio.coerceAtLeast(0))
            form = form.copy(fotosUri = form.fotosUri + nuevas)
            viewModel.limpiarErrorForm()
        }
    }

    LaunchedEffect(formUiState.guardado) {
        if (formUiState.guardado) {
            viewModel.resetForm()
            onGuardado()
        }
    }

    if (esEdicion && formUiState.cargandoEdicion) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar mascota" else "Registrar para adopción") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (!esEdicion) {
                Text(
                    "Al registrar, la mascota quedará en el catálogo de adopción con estado " +
                        "Disponible para que los adoptantes la vean y postulen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = form.nombre,
                onValueChange = { form = form.copy(nombre = it) },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))

            DropdownField(
                label = "Especie",
                value = form.especie.etiqueta,
                expanded = especieExpanded,
                onExpandedChange = { especieExpanded = it },
            ) {
                EspecieMascota.entries.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.etiqueta) },
                        onClick = {
                            form = form.copy(especie = opcion)
                            especieExpanded = false
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = form.edad,
                onValueChange = { form = form.copy(edad = it.filter { c -> c.isDigit() }) },
                label = { Text("Edad (años)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))

            DropdownField(
                label = "Tamaño",
                value = form.tamano.etiqueta,
                expanded = tamanoExpanded,
                onExpandedChange = { tamanoExpanded = it },
            ) {
                TamanoMascota.entries.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.etiqueta) },
                        onClick = {
                            form = form.copy(tamano = opcion)
                            tamanoExpanded = false
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (esEdicion) {
                DropdownField(
                    label = "Estado de adopción",
                    value = form.estado.etiqueta,
                    expanded = estadoExpanded,
                    onExpandedChange = { estadoExpanded = it },
                ) {
                    EstadoAdopcion.entries.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion.etiqueta) },
                            onClick = {
                                form = form.copy(estado = opcion)
                                estadoExpanded = false
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = form.descripcion,
                onValueChange = { form = form.copy(descripcion = it) },
                label = { Text("Descripción") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Fotos (${form.totalFotos}/${MascotaRepository.MAX_FOTOS})",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                form.fotosUrls.forEachIndexed { index, url ->
                    FotoPreview(
                        model = url,
                        onRemove = {
                            form = form.copy(
                                fotosUrls = form.fotosUrls.filterIndexed { i, _ -> i != index },
                            )
                        },
                    )
                }
                form.fotosUri.forEachIndexed { index, uri ->
                    FotoPreview(
                        model = uri,
                        onRemove = {
                            form = form.copy(
                                fotosUri = form.fotosUri.filterIndexed { i, _ -> i != index },
                            )
                        },
                    )
                }
            }

            if (form.totalFotos < MascotaRepository.MAX_FOTOS) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { pickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Agregar fotos")
                }
            }

            formUiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (formUiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        if (esEdicion) {
                            viewModel.actualizarMascota(rescatistaId, form)
                        } else {
                            viewModel.publicarMascota(rescatistaId, form)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !esEdicion || form.mascotaId != null,
                ) {
                    Text(if (esEdicion) "Guardar cambios" else "Publicar en catálogo de adopción")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    menuContent: @Composable () -> Unit,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            menuContent()
        }
    }
}

@Composable
private fun FotoPreview(
    model: Any,
    onRemove: () -> Unit,
) {
    Box {
        AsyncImage(
            model = model,
            contentDescription = null,
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd),
        ) {
            Icon(Icons.Default.Close, contentDescription = "Quitar foto", modifier = Modifier.size(20.dp))
        }
    }
}
