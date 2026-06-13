package com.patitascocha.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patitascocha.notifications.NotificationSetup
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.patitascocha.data.model.RolUsuario
import com.patitascocha.ui.auth.AuthViewModel
import com.patitascocha.ui.auth.LoginScreen
import com.patitascocha.ui.auth.RegisterScreen
import com.patitascocha.ui.catalogo.CatalogoScreen
import com.patitascocha.ui.catalogo.DetalleMascotaScreen
import com.patitascocha.ui.catalogo.FavoritosScreen
import com.patitascocha.ui.home.HomeScreen
import com.patitascocha.ui.mascota.MascotaFormScreen
import com.patitascocha.ui.mascota.MisMascotasScreen
import com.patitascocha.ui.mascota.MascotaViewModel
import com.patitascocha.ui.postulacion.GestionPostulacionesScreen
import com.patitascocha.ui.postulacion.MisPostulacionesScreen
import com.patitascocha.ui.postulacion.PostulacionFormScreen
import com.patitascocha.ui.postulacion.PostulacionViewModel
import com.patitascocha.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CATALOGO = "catalogo"
    const val DETALLE_MASCOTA = "detalle_mascota"
    const val FAVORITOS = "favoritos"
    const val POSTULAR = "postular"
    const val MIS_POSTULACIONES = "mis_postulaciones"
    const val GESTION_POSTULACIONES = "gestion_postulaciones"
    const val RESCATISTA_GRAPH = "rescatista"
    const val MIS_MASCOTAS = "mis_mascotas"
    const val PUBLICAR_MASCOTA = "publicar_mascota"
    const val EDITAR_MASCOTA = "editar_mascota"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val uiState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.usuario?.id) {
        val usuario = uiState.usuario
        if (usuario != null) {
            NotificationSetup.iniciar(context, usuario)
            // Navegar a Home si estamos en login o splash y el usuario se ha logueado
            val currentRoute = navController.currentDestination?.route
            if (currentRoute == Routes.LOGIN || currentRoute == Routes.SPLASH) {
                navController.navigate(Routes.HOME) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            NotificationSetup.detener()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onAnimationFinished = {
                    val destination = if (uiState.usuario != null) Routes.HOME else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                onLogin = authViewModel::iniciarSesion,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onClearError = authViewModel::limpiarError,
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = uiState,
                onRegister = authViewModel::registrar,
                onNavigateToLogin = { navController.popBackStack() },
                onClearError = authViewModel::limpiarError,
            )
        }
        composable(Routes.HOME) {
            val usuario = uiState.usuario
            if (usuario != null) {
                HomeScreen(
                    usuario = usuario,
                    onCatalogo = { navController.navigate(Routes.CATALOGO) },
                    onMisPostulaciones = { navController.navigate(Routes.MIS_POSTULACIONES) },
                    onMisFavoritos = { navController.navigate(Routes.FAVORITOS) },
                    onRegistrarMascota = {
                        navController.navigate("${Routes.RESCATISTA_GRAPH}/${usuario.id}") {
                            launchSingleTop = true
                        }
                        navController.navigate("${Routes.PUBLICAR_MASCOTA}/${usuario.id}")
                    },
                    onMisMascotas = {
                        navController.navigate("${Routes.RESCATISTA_GRAPH}/${usuario.id}")
                    },
                    onGestionPostulaciones = { navController.navigate(Routes.GESTION_POSTULACIONES) },
                    onLogout = {
                        authViewModel.cerrarSesion()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
        }
        composable(Routes.CATALOGO) {
            CatalogoScreen(
                onNavigateBack = { navController.popBackStack() },
                onVerDetalle = { mascotaId ->
                    navController.navigate("${Routes.DETALLE_MASCOTA}/$mascotaId")
                },
            )
        }
        composable(Routes.FAVORITOS) {
            val usuario = uiState.usuario
            if (usuario != null) {
                FavoritosScreen(
                    userId = usuario.id,
                    onNavigateBack = { navController.popBackStack() },
                    onVerDetalle = { mascotaId ->
                        navController.navigate("${Routes.DETALLE_MASCOTA}/$mascotaId")
                    }
                )
            }
        }
        composable(
            route = "${Routes.DETALLE_MASCOTA}/{mascotaId}",
            arguments = listOf(
                navArgument("mascotaId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val mascotaId = backStackEntry.arguments?.getString("mascotaId").orEmpty()
            val usuario = uiState.usuario
            val esAdoptante = usuario?.rolEnum == RolUsuario.ADOPTANTE
            DetalleMascotaScreen(
                mascotaId = mascotaId,
                usuarioId = usuario?.id,
                puedePostular = esAdoptante,
                onNavigateBack = { navController.popBackStack() },
                onPostular = { id, _ ->
                    navController.navigate("${Routes.POSTULAR}/$id")
                },
            )
        }
        composable(
            route = "${Routes.POSTULAR}/{mascotaId}",
            arguments = listOf(
                navArgument("mascotaId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val mascotaId = backStackEntry.arguments?.getString("mascotaId").orEmpty()
            val adoptanteId = uiState.usuario?.id.orEmpty()
            val postulacionViewModel: PostulacionViewModel = viewModel()
            PostulacionFormScreen(
                adoptanteId = adoptanteId,
                mascotaId = mascotaId,
                onNavigateBack = { navController.popBackStack() },
                onEnviada = { navController.popBackStack() },
                viewModel = postulacionViewModel,
            )
        }
        composable(Routes.MIS_POSTULACIONES) {
            val adoptanteId = uiState.usuario?.id.orEmpty()
            val postulacionViewModel: PostulacionViewModel = viewModel()
            MisPostulacionesScreen(
                adoptanteId = adoptanteId,
                onNavigateBack = { navController.popBackStack() },
                viewModel = postulacionViewModel,
            )
        }
        composable(Routes.GESTION_POSTULACIONES) {
            val rescatistaId = uiState.usuario?.id.orEmpty()
            val postulacionViewModel: PostulacionViewModel = viewModel()
            GestionPostulacionesScreen(
                rescatistaId = rescatistaId,
                onNavigateBack = { navController.popBackStack() },
                viewModel = postulacionViewModel,
            )
        }

        navigation(
            route = "${Routes.RESCATISTA_GRAPH}/{rescatistaId}",
            startDestination = Routes.MIS_MASCOTAS,
            arguments = listOf(
                navArgument("rescatistaId") { type = NavType.StringType },
            ),
        ) {
            composable(Routes.MIS_MASCOTAS) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("${Routes.RESCATISTA_GRAPH}/{rescatistaId}")
                }
                val rescatistaId = parentEntry.arguments?.getString("rescatistaId").orEmpty()
                val mascotaViewModel: MascotaViewModel = viewModel(parentEntry)
                MisMascotasScreen(
                    rescatistaId = rescatistaId,
                    onNavigateBack = { navController.popBackStack() },
                    onPublicar = {
                        navController.navigate("${Routes.PUBLICAR_MASCOTA}/$rescatistaId")
                    },
                    onEditar = { mascotaId ->
                        navController.navigate("${Routes.EDITAR_MASCOTA}/$rescatistaId/$mascotaId")
                    },
                    viewModel = mascotaViewModel,
                )
            }
            composable(
                route = "${Routes.PUBLICAR_MASCOTA}/{rescatistaId}",
                arguments = listOf(
                    navArgument("rescatistaId") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val rescatistaId = backStackEntry.arguments?.getString("rescatistaId").orEmpty()
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("${Routes.RESCATISTA_GRAPH}/{rescatistaId}")
                }
                val mascotaViewModel: MascotaViewModel = viewModel(parentEntry)
                MascotaFormScreen(
                    rescatistaId = rescatistaId,
                    mascotaId = null,
                    onNavigateBack = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() },
                    viewModel = mascotaViewModel,
                )
            }
            composable(
                route = "${Routes.EDITAR_MASCOTA}/{rescatistaId}/{mascotaId}",
                arguments = listOf(
                    navArgument("rescatistaId") { type = NavType.StringType },
                    navArgument("mascotaId") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val rescatistaId = backStackEntry.arguments?.getString("rescatistaId").orEmpty()
                val mascotaId = backStackEntry.arguments?.getString("mascotaId").orEmpty()
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("${Routes.RESCATISTA_GRAPH}/{rescatistaId}")
                }
                val mascotaViewModel: MascotaViewModel = viewModel(parentEntry)
                MascotaFormScreen(
                    rescatistaId = rescatistaId,
                    mascotaId = mascotaId,
                    onNavigateBack = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() },
                    viewModel = mascotaViewModel,
                )
            }
        }
    }
}
