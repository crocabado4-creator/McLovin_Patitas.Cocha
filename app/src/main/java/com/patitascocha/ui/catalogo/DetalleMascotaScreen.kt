package com.patitascocha.ui.catalogo

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.Mascota
import com.patitascocha.data.repository.MascotaRepository
import com.patitascocha.ui.theme.CochaNavy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleMascotaScreen(
    mascotaId: String,
    usuarioId: String?,
    puedePostular: Boolean,
    onNavigateBack: () -> Unit,
    onPostular: (mascotaId: String, nombreMascota: String) -> Unit,
) {
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mascota by remember { mutableStateOf<Mascota?>(null) }
    var esFavorito by remember { mutableStateOf(false) }
    
    val repository = remember { MascotaRepository() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(mascotaId, usuarioId) {
        isLoading = true
        errorMessage = null
        val result = withContext(Dispatchers.IO) {
            repository.obtenerMascota(mascotaId)
        }
        
        when (result) {
            is OperationResult.Success -> {
                mascota = result.data
                if (usuarioId != null) {
                    esFavorito = withContext(Dispatchers.IO) {
                        repository.esFavorito(usuarioId, mascotaId)
                    }
                }
                isLoading = false
            }
            is OperationResult.Error -> {
                errorMessage = result.message
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(mascota?.nombre ?: "Detalle", color = CochaNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = CochaNavy)
                    }
                },
                actions = {
                    if (usuarioId != null && mascota != null) {
                        IconButton(onClick = {
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    repository.toggleFavorito(usuarioId, mascotaId)
                                }
                                if (result is OperationResult.Success) {
                                    esFavorito = result.data
                                }
                            }
                        }) {
                            Icon(
                                imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (esFavorito) Color.Red else CochaNavy
                            )
                        }
                    }
                }
            )
        },
    ) { padding ->
        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(padding).padding(24.dp),
                )
            }
            mascota != null -> {
                val m = mascota!!
                val disponible = m.estadoAdopcion == EstadoAdopcion.DISPONIBLE.valor

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    if (m.fotos.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            m.fotos.forEach { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = m.nombre,
                                    modifier = Modifier
                                        .size(250.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(m.nombre, style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = CochaNavy)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    ) {
                        Text(
                            "${m.especieEnum?.etiqueta ?: m.especie} · ${m.edad} años · ${m.tamanoEnum?.etiqueta ?: m.tamano}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Estado: ${m.estadoEnum?.etiqueta ?: m.estadoAdopcion}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (disponible) Color(0xFF2E7D32) else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Sobre mí", style = MaterialTheme.typography.titleLarge, color = CochaNavy, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(m.descripcion, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(32.dp))

                    if (puedePostular && disponible) {
                        Button(
                            onClick = { onPostular(m.id, m.nombre) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Postular para adopción", style = MaterialTheme.typography.titleMedium)
                        }
                    } else if (puedePostular && !disponible) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Esta mascota no está disponible actualmente para nuevas postulaciones.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
