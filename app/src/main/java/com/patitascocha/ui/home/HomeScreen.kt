package com.patitascocha.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patitascocha.R
import com.patitascocha.data.model.RolUsuario
import com.patitascocha.data.model.Usuario
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuario: Usuario,
    onCatalogo: () -> Unit,
    onMisPostulaciones: () -> Unit,
    onMisFavoritos: () -> Unit,
    onRegistrarMascota: () -> Unit,
    onMisMascotas: () -> Unit,
    onGestionPostulaciones: () -> Unit,
    onLogout: () -> Unit,
) {
    val esRescatista = usuario.rolEnum == RolUsuario.RESCATISTA
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_patitas_cocha),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Patitas Cocha", fontWeight = FontWeight.Bold, color = CochaNavy)
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Salir", tint = CochaNavy)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(Color.White, CochaCeleste.copy(alpha = 0.2f))))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(1000)) + slideInVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "¡Bienvenido, ${usuario.nombre}!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CochaNavy
                        )
                        Text(
                            if (esRescatista) "Héroe de 4 patas" else "Futuro adoptante",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CochaCeleste,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                "¿Qué quieres hacer hoy?",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                textAlign = TextAlign.Start,
                color = CochaNavy.copy(alpha = 0.7f)
            )

            if (esRescatista) {
                HomeButton(
                    text = "Registrar nueva mascota",
                    description = "Ayuda a un peludito a encontrar hogar",
                    icon = Icons.Default.AddCircle,
                    color = CochaNavy,
                    onClick = onRegistrarMascota
                )
                HomeButton(
                    text = "Mis rescatados",
                    description = "Gestiona las mascotas que publicaste",
                    icon = Icons.Default.Pets,
                    color = CochaCeleste,
                    onClick = onMisMascotas
                )
                HomeButton(
                    text = "Postulaciones",
                    description = "Revisa quiénes quieren adoptar",
                    icon = Icons.Default.Assignment,
                    color = Color(0xFF26A69A),
                    onClick = onGestionPostulaciones
                )
            } else {
                HomeButton(
                    text = "Buscar compañero",
                    description = "Explora gatitos y perritos en adopción",
                    icon = Icons.Default.Search,
                    color = CochaNavy,
                    onClick = onCatalogo
                )
                HomeButton(
                    text = "Mis favoritos",
                    description = "Los peluditos que te gustaron",
                    icon = Icons.Default.Favorite,
                    color = Color(0xFFE91E63),
                    onClick = onMisFavoritos
                )
                HomeButton(
                    text = "Mis solicitudes",
                    description = "Estado de tus adopciones",
                    icon = Icons.Default.Assignment,
                    color = CochaCeleste,
                    onClick = onMisPostulaciones
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Mensaje de Cochabamba
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CochaNavy.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = CochaNavy)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Rescatando corazones en Cochabamba, la ciudad de la eterna primavera.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CochaNavy
                    )
                }
            }
        }
    }
}

@Composable
fun HomeButton(
    text: String,
    description: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CochaNavy)
                Text(description, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}
