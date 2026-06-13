package com.patitascocha.ui.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patitascocha.R
import com.patitascocha.data.model.RolUsuario
import com.patitascocha.ui.theme.CochaCeleste
import com.patitascocha.ui.theme.CochaNavy

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (
        nombre: String,
        email: String,
        telefono: String,
        password: String,
        confirmPassword: String,
        rol: RolUsuario,
    ) -> Unit,
    onNavigateToLogin: () -> Unit,
    onClearError: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var rol by rememberSaveable { mutableStateOf(RolUsuario.ADOPTANTE) }
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1000),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CochaCeleste, Color.White)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_patitas_cocha),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.alpha(alphaAnim),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Únete a la Familia",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CochaNavy
                )
                Text(
                    "Cochabamba te espera",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CochaNavy.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Elige tu rol",
                            fontWeight = FontWeight.Bold,
                            color = CochaNavy,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RolOption(
                                text = "Adoptante",
                                selected = rol == RolUsuario.ADOPTANTE,
                                icon = Icons.Default.Favorite,
                                modifier = Modifier.weight(1f),
                                onClick = { rol = RolUsuario.ADOPTANTE }
                            )
                            RolOption(
                                text = "Rescatista",
                                selected = rol == RolUsuario.RESCATISTA,
                                icon = Icons.Default.Pets,
                                modifier = Modifier.weight(1f),
                                onClick = { rol = RolUsuario.RESCATISTA }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        RegisterTextField(
                            value = nombre,
                            onValueChange = { nombre = it; if (uiState.errorMessage != null) onClearError() },
                            label = "Nombre completo",
                            icon = Icons.Default.Person
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RegisterTextField(
                            value = email,
                            onValueChange = { email = it; if (uiState.errorMessage != null) onClearError() },
                            label = "Correo Electrónico",
                            icon = Icons.Default.Email,
                            keyboardType = KeyboardType.Email
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RegisterTextField(
                            value = telefono,
                            onValueChange = { telefono = it },
                            label = "Teléfono",
                            icon = Icons.Default.Phone,
                            keyboardType = KeyboardType.Phone
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RegisterTextField(
                            value = password,
                            onValueChange = { password = it; if (uiState.errorMessage != null) onClearError() },
                            label = "Contraseña",
                            icon = Icons.Default.Lock,
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onTogglePassword = { passwordVisible = !passwordVisible }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RegisterTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; if (uiState.errorMessage != null) onClearError() },
                            label = "Confirmar contraseña",
                            icon = Icons.Default.Lock,
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onTogglePassword = { passwordVisible = !passwordVisible }
                        )

                        uiState.errorMessage?.let { error ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = CochaCeleste)
                        } else {
                            Button(
                                onClick = { onRegister(nombre, email, telefono, password, confirmPassword, rol) },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CochaNavy)
                            ) {
                                Text("REGISTRARME", fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = onNavigateToLogin) {
                                Text("¿Ya tienes cuenta? Inicia sesión", color = CochaCeleste)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RolOption(
    text: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CochaCeleste else Color(0xFFF5F5F5),
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (selected) Color.White else Color.Gray)
            Spacer(Modifier.width(8.dp))
            Text(text, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color.Gray, fontSize = 14.sp)
        }
    }
}

@Composable
fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = CochaCeleste) },
        trailingIcon = if (isPassword) {
            {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = onTogglePassword) {
                    Icon(image, contentDescription = null, tint = CochaCeleste)
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CochaCeleste,
            focusedLabelColor = CochaCeleste
        )
    )
}
