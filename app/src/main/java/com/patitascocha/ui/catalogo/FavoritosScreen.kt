package com.patitascocha.ui.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.patitascocha.data.OperationResult
import com.patitascocha.data.model.Mascota
import com.patitascocha.data.repository.MascotaRepository
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(
    userId: String,
    onNavigateBack: () -> Unit,
    onVerDetalle: (String) -> Unit,
) {
    var isLoading by remember { mutableStateOf(true) }
    var favoritos by remember { mutableStateOf<List<Mascota>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val repository = remember { MascotaRepository() }

    LaunchedEffect(userId) {
        isLoading = true
        val result = withContext(Dispatchers.IO) {
            repository.listarFavoritos(userId)
        }
        when (result) {
            is OperationResult.Success -> {
                favoritos = result.data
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
                title = { Text("Mis Favoritos", fontWeight = FontWeight.Bold, color = CochaNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = CochaNavy)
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
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CochaCeleste)
                }
            } else if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            } else if (favoritos.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Aún no tienes mascotas favoritas.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(favoritos, key = { _, m -> m.id }) { index, mascota ->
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
