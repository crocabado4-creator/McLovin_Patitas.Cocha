package com.patitascocha.ui.postulacion

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.data.model.PostulacionConDetalle
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PostulacionCard(
    detalle: PostulacionConDetalle,
    modifier: Modifier = Modifier,
    subtitulo: String,
    index: Int = 0,
    mostrarRespuestas: Boolean = false,
    acciones: @Composable () -> Unit = {},
) {
    var visible by remember { mutableStateOf(false) }
    val postulacion = detalle.postulacion
    val fechaTexto = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        .format(Date(postulacion.fecha))

    LaunchedEffect(Unit) {
        delay(index * 100L)
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.9f,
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
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CochaCeleste.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = CochaCeleste)
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            subtitulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CochaNavy
                        )
                        Text(
                            "Fecha: $fechaTexto",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    
                    EstadoChip(estado = postulacion.estadoSolicitud)
                }

                if (mostrarRespuestas) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = Color(0xFFFDFDFD),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info, 
                                    contentDescription = null, 
                                    modifier = Modifier.size(14.dp), 
                                    tint = CochaCeleste
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Resumen de tu solicitud", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CochaNavy)
                            }
                            Spacer(Modifier.height(8.dp))
                            val r = postulacion.respuestasFormulario
                            ResumenItem("Vivienda", r.vivienda)
                            ResumenItem("Experiencia", r.experiencia)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                acciones()
            }
        }
    }
}

@Composable
private fun ResumenItem(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$label: ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

@Composable
private fun EstadoChip(estado: String) {
    val color = when (EstadoSolicitud.from(estado)) {
        EstadoSolicitud.PENDIENTE -> Color(0xFFF57C00)
        EstadoSolicitud.APROBADA -> Color(0xFF2E7D32)
        EstadoSolicitud.RECHAZADA -> Color(0xFFD32F2F)
        EstadoSolicitud.CANCELADA -> Color.Gray
        null -> Color.Black
    }
    
    val label = EstadoSolicitud.from(estado)?.etiqueta ?: estado

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
