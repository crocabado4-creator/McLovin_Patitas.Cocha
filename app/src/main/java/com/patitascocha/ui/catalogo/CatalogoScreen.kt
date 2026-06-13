package com.patitascocha.ui.catalogo

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patitascocha.data.model.EspecieMascota
import com.patitascocha.data.model.TamanoMascota
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    onNavigateBack: () -> Unit,
    onVerDetalle: (mascotaId: String) -> Unit,
    viewModel: CatalogoViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarCatalogo()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Adopción", fontWeight = FontWeight.Bold, color = CochaNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = CochaNavy)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarCatalogo() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = CochaNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(Color.White, CochaCeleste.copy(alpha = 0.05f)))),
        ) {
            FiltrosCatalogo(
                filtros = uiState.filtros,
                onEspecie = viewModel::filtrarPorEspecie,
                onTamano = viewModel::filtrarPorTamano,
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading && uiState.mascotas.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = CochaCeleste)
                    }
                    uiState.errorMessage != null -> {
                        Text(
                            text = uiState.errorMessage ?: "Error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        )
                    }
                    uiState.mascotas.isEmpty() -> {
                        Text(
                            text = "No encontramos peluditos con esos filtros.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.Center).padding(24.dp),
                            color = CochaNavy.copy(alpha = 0.5f)
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(uiState.mascotas, key = { _, m -> m.id }) { index, mascota ->
                                MascotaCatalogoCard(
                                    mascota = mascota,
                                    index = index,
                                    onClick = { onVerDetalle(mascota.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltrosCatalogo(
    filtros: CatalogoFiltros,
    onEspecie: (EspecieMascota?) -> Unit,
    onTamano: (TamanoMascota?) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filtros.especie == null && filtros.tamano == null,
                onClick = { onEspecie(null); onTamano(null) },
                label = { Text("Todos") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CochaCeleste, selectedLabelColor = Color.White)
            )
            EspecieMascota.entries.forEach { especie ->
                FilterChip(
                    selected = filtros.especie == especie,
                    onClick = { onEspecie(if (filtros.especie == especie) null else especie) },
                    label = { Text(especie.etiqueta) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CochaCeleste, selectedLabelColor = Color.White)
                )
            }
        }
    }
}
