package com.patitascocha.ui.mascota

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.patitascocha.data.model.Mascota
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisMascotasScreen(
    rescatistaId: String,
    onNavigateBack: () -> Unit,
    onPublicar: () -> Unit,
    onEditar: (mascotaId: String) -> Unit,
    viewModel: MascotaViewModel,
) {
    val listState by viewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var mascotaAEliminar by remember { mutableStateOf<Mascota?>(null) }

    LaunchedEffect(rescatistaId) {
        viewModel.cargarMascotas(rescatistaId)
    }

    LaunchedEffect(listState.mensajeExito) {
        listState.mensajeExito?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            viewModel.consumirMensajeExito()
        }
    }

    if (mascotaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { mascotaAEliminar = null },
            title = { Text("¿Eliminar mascota?") },
            text = { Text("¿Estás seguro de que quieres eliminar a ${mascotaAEliminar?.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    mascotaAEliminar?.let { viewModel.eliminarMascota(rescatistaId, it.id) }
                    mascotaAEliminar = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mascotaAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Rescatados", fontWeight = FontWeight.Bold, color = CochaNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = CochaNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onPublicar,
                containerColor = CochaNavy,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Registrar")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(Color.White, CochaCeleste.copy(alpha = 0.1f)))),
        ) {
            when {
                listState.isLoading && listState.mascotas.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = CochaCeleste)
                }
                listState.errorMessage != null && listState.mascotas.isEmpty() -> {
                    Text(
                        text = listState.errorMessage ?: "Error desconocido",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
                listState.mascotas.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Aún no tienes mascotas registradas.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CochaNavy.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onPublicar,
                            colors = ButtonDefaults.buttonColors(containerColor = CochaCeleste)
                        ) {
                            Text("Registrar mi primera mascota")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(listState.mascotas, key = { _, m -> m.id }) { index, mascota ->
                            MascotaCard(
                                mascota = mascota,
                                index = index,
                                onEditar = { onEditar(mascota.id) },
                                onEliminar = { mascotaAEliminar = mascota },
                            )
                        }
                    }
                }
            }
        }
    }
}
