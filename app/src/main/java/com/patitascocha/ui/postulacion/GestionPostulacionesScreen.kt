package com.patitascocha.ui.postulacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.ui.theme.CochaNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionPostulacionesScreen(
    rescatistaId: String,
    onNavigateBack: () -> Unit,
    viewModel: PostulacionViewModel,
) {
    val listState by viewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(rescatistaId) {
        viewModel.cargarPorRescatista(rescatistaId)
    }

    LaunchedEffect(listState.mensajeExito) {
        listState.mensajeExito?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumirMensajeExito()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Postulaciones Recibidas", fontWeight = FontWeight.Bold, color = CochaNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = CochaNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                listState.isLoading && listState.postulaciones.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                listState.errorMessage != null && listState.postulaciones.isEmpty() -> {
                    Text(
                        text = listState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                }
                listState.postulaciones.isEmpty() -> {
                    Text(
                        text = "No tienes postulaciones pendientes por revisar.",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        itemsIndexed(listState.postulaciones, key = { _, it -> it.postulacion.id }) { index, detalle ->
                            PostulacionRescatistaCard(
                                detalle = detalle,
                                index = index,
                                acciones = {
                                    when (detalle.postulacion.estadoSolicitud) {
                                        EstadoSolicitud.PENDIENTE.valor -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                Button(
                                                    onClick = {
                                                        viewModel.aprobar(rescatistaId, detalle.postulacion.id)
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Aprobar")
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        viewModel.rechazar(rescatistaId, detalle.postulacion.id)
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Rechazar")
                                                }
                                            }
                                        }
                                        EstadoSolicitud.APROBADA.valor -> {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Text(
                                                    "¡Postulación aprobada! Si la entrega ya se realizó, confirma aquí:",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.Gray
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        viewModel.completarAdopcion(
                                                            rescatistaId,
                                                            detalle.postulacion.id,
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Confirmar Adopción Finalizada")
                                                }
                                            }
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
