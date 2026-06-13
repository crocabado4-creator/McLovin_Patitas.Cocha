package com.patitascocha.ui.mascota

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.patitascocha.data.model.EstadoAdopcion
import com.patitascocha.data.model.Mascota
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy
import kotlinx.coroutines.delay

@Composable
fun MascotaCard(
    mascota: Mascota,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    index: Int = 0,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(index * 100L)
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .scale(scale)
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val fotoUrl = mascota.fotos.firstOrNull()
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CochaCeleste.copy(alpha = 0.1f))
                ) {
                    if (fotoUrl != null) {
                        AsyncImage(
                            model = fotoUrl,
                            contentDescription = mascota.nombre,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.align(Alignment.Center).size(32.dp),
                            tint = CochaCeleste
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        mascota.nombre, 
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CochaNavy
                    )
                    Text(
                        "${mascota.especieEnum?.etiqueta ?: mascota.especie} · ${mascota.edad} años",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val visibleEnCatalogo = mascota.estadoAdopcion == EstadoAdopcion.DISPONIBLE.valor
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (visibleEnCatalogo) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                    ) {
                        Text(
                            text = if (visibleEnCatalogo) "Disponible" else mascota.estadoAdopcion,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (visibleEnCatalogo) Color(0xFF2E7D32) else Color.Gray
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    IconButton(
                        onClick = onEditar,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = CochaCeleste)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(
                        onClick = onEliminar,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFFEF5350))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }
}
