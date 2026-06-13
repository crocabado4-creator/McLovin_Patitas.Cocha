package com.patitascocha.ui.postulacion

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.patitascocha.data.model.EstadoSolicitud
import com.patitascocha.data.model.PostulacionConDetalle
import com.patitascocha.ui.theme.CochaArena
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNaranja
import com.patitascocha.ui.theme.CochaTeal
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PostulacionRescatistaCard(
    detalle: PostulacionConDetalle,
    index: Int = 0,
    modifier: Modifier = Modifier,
    acciones: @Composable () -> Unit = {},
) {
    var visible by remember { mutableStateOf(false) }
    var respuestasVisibles by remember { mutableStateOf(false) }
    val postulacion = detalle.postulacion
    val fechaTexto = remember(postulacion.fecha) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(postulacion.fecha))
    }

    LaunchedEffect(Unit) {
        delay(index * 80L)
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "cardScale",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 4 } + expandVertically(tween(400)),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(brushEstado(postulacion.estadoSolicitud, MaterialTheme.colorScheme.error)),
                )

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CochaTeal.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (detalle.fotoMascota != null) {
                                    AsyncImage(
                                        model = detalle.fotoMascota,
                                        contentDescription = detalle.nombreMascota,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Pets,
                                        contentDescription = null,
                                        tint = CochaTeal,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    detalle.nombreMascota.ifBlank { "Mascota" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CochaTeal
                                )
                                Text(
                                    fechaTexto,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        EstadoChip(estado = postulacion.estadoSolicitud)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CochaArena.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CochaTeal.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = CochaTeal,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Datos del Adoptante",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CochaTeal,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                detalle.nombreAdoptante,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Correo Electrónico
                            ContactoFila(
                                icono = Icons.Default.Email,
                                etiqueta = "Correo electrónico",
                                valor = detalle.correoAdoptante,
                                accion = ContactoAccion.EMAIL,
                            )
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Teléfono / Celular
                            ContactoFila(
                                icono = Icons.Default.Phone,
                                etiqueta = "Número de contacto",
                                valor = detalle.telefonoAdoptante,
                                accion = ContactoAccion.TELEFONO,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { respuestasVisibles = !respuestasVisibles }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Ver respuestas del formulario",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            if (respuestasVisibles) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(
                        visible = respuestasVisibles,
                        enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                        exit = fadeOut(tween(200)) + shrinkVertically(tween(200)),
                    ) {
                        val r = postulacion.respuestasFormulario
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RespuestaItem("¿Qué tipo de vivienda tiene?", r.vivienda)
                            RespuestaItem("¿Tiene otras mascotas?", r.otrasMascotas)
                            RespuestaItem("Experiencia previa con mascotas", r.experiencia)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)

                    acciones()
                }
            }
        }
    }
}

@Composable
private fun EstadoChip(estado: String) {
    val (fondo, texto) = when (EstadoSolicitud.from(estado)) {
        EstadoSolicitud.PENDIENTE -> CochaNaranja.copy(alpha = 0.15f) to CochaNaranja
        EstadoSolicitud.APROBADA -> CochaTeal.copy(alpha = 0.15f) to CochaTeal
        EstadoSolicitud.RECHAZADA -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        EstadoSolicitud.CANCELADA -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.outline
        null -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val etiqueta = EstadoSolicitud.from(estado)?.etiqueta ?: estado

    Surface(
        shape = RoundedCornerShape(50),
        color = fondo,
    ) {
        Text(
            etiqueta,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = texto,
        )
    }
}

@Composable
private fun RespuestaItem(titulo: String, valor: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp),
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.labelSmall,
            color = CochaTeal,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            valor.ifBlank { "Sin respuesta" },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private enum class ContactoAccion { EMAIL, TELEFONO }

@Composable
private fun ContactoFila(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    etiqueta: String,
    valor: String,
    accion: ContactoAccion,
) {
    val context = LocalContext.current
    val disponible = valor.isNotBlank() && valor != "No registrado"
    val colorValor = if (disponible) Color(0xFF1976D2) else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (disponible) {
                    Modifier.clickable {
                        when (accion) {
                            ContactoAccion.EMAIL -> {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$valor")
                                }
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Enviar correo"))
                                } catch (_: Exception) {}
                            }
                            ContactoAccion.TELEFONO -> {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:$valor")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = colorValor.copy(alpha = 0.1f)
        ) {
            Icon(
                icono,
                contentDescription = null,
                tint = colorValor,
                modifier = Modifier.padding(8.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                valor.ifBlank { "No registrado" },
                style = MaterialTheme.typography.bodyMedium,
                color = colorValor,
                fontWeight = if (disponible) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

private fun brushEstado(estado: String, colorError: Color): Brush = when (EstadoSolicitud.from(estado)) {
    EstadoSolicitud.PENDIENTE -> Brush.horizontalGradient(listOf(CochaNaranja, CochaCeleste))
    EstadoSolicitud.APROBADA -> Brush.horizontalGradient(listOf(CochaTeal, CochaCeleste))
    EstadoSolicitud.RECHAZADA -> Brush.horizontalGradient(listOf(colorError, Color(0xFFEF9A9A)))
    EstadoSolicitud.CANCELADA -> Brush.horizontalGradient(listOf(Color(0xFFB0BEC5), Color(0xFFECEFF1)))
    null -> Brush.horizontalGradient(listOf(CochaTeal, CochaCeleste))
}
