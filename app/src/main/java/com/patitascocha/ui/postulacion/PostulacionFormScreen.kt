package com.patitascocha.ui.postulacion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.TipoVivienda
import com.patitascocha.data.repository.MascotaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostulacionFormScreen(
    adoptanteId: String,
    mascotaId: String,
    onNavigateBack: () -> Unit,
    onEnviada: () -> Unit,
    viewModel: PostulacionViewModel,
) {
    val formUiState by viewModel.formState.collectAsState()
    var form by remember { mutableStateOf(PostulacionFormState()) }
    var viviendaExpanded by remember { mutableStateOf(false) }
    var nombreMascota by remember { mutableStateOf("...") }
    val mascotaRepository = remember { MascotaRepository() }

    LaunchedEffect(mascotaId) {
        when (
            val result = withContext(Dispatchers.IO) {
                mascotaRepository.obtenerMascota(mascotaId)
            }
        ) {
            is OperationResult.Success -> nombreMascota = result.data.nombre
            is OperationResult.Error -> nombreMascota = "Mascota"
        }
    }

    LaunchedEffect(formUiState.enviada) {
        if (formUiState.enviada) {
            viewModel.resetForm()
            onEnviada()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Postular por $nombreMascota") },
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
            Text(
                "Completa el formulario de adopción",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = viviendaExpanded,
                onExpandedChange = { viviendaExpanded = it },
            ) {
                OutlinedTextField(
                    value = form.vivienda.etiqueta,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de vivienda") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(viviendaExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )
                ExposedDropdownMenu(
                    expanded = viviendaExpanded,
                    onDismissRequest = { viviendaExpanded = false },
                ) {
                    TipoVivienda.entries.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo.etiqueta) },
                            onClick = {
                                form = form.copy(vivienda = tipo)
                                viviendaExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("¿Tienes otras mascotas?", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            listOf("si" to "Sí", "no" to "No").forEach { (valor, etiqueta) ->
                RowSelectable(
                    selected = form.otrasMascotas == valor,
                    label = etiqueta,
                    onClick = { form = form.copy(otrasMascotas = valor) },
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = form.experiencia,
                onValueChange = {
                    form = form.copy(experiencia = it)
                    viewModel.limpiarErrorForm()
                },
                label = { Text("Experiencia con mascotas") },
                placeholder = { Text("Cuéntanos tu experiencia previa...") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            formUiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (formUiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = { viewModel.enviarPostulacion(adoptanteId, mascotaId, form) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Enviar postulación")
                }
            }
        }
    }
}

@Composable
private fun RowSelectable(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}
