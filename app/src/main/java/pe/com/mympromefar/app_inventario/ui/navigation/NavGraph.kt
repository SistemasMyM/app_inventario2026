package pe.com.mympromefar.app_inventario.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import pe.com.mympromefar.app_inventario.ui.screens.inventory.InventoryScreen
import pe.com.mympromefar.app_inventario.ui.screens.main.MainScreen
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import pe.com.mympromefar.app_inventario.ui.screens.qr.QrEscanerScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import pe.com.mympromefar.app_inventario.ui.screens.inventory.scanner.LectorCodigoBarras

private const val ARG_ID_ACTIVIDAD_QR = "idActividadQr"
@Composable
fun AppNavHost(
    navController: NavHostController,
    topAppBarViewModel: TopAppBarViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Inicio.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        }
    ) {
        composable(Screen.Inicio.route) {
            MainScreen(topAppBarViewModel = topAppBarViewModel)
        }

        composable(Screen.QrEscaner.route) {
            val context = LocalContext.current
            LectorCodigoBarras(
                pasos = listOf("Ubicación", "Producto"),
                pasoActual = 0,
                instruccion = "Escanea la etiqueta del estante",
                busca = "A-A02R15N04P01",
                onCodigoLeido = { codigo ->
                    Toast.makeText(context, codigo, Toast.LENGTH_LONG).show()
                },
                onCancelar = { navController.popBackStack() }
            )
        }
        composable(Screen.Inventario.route) { entry ->
            val idActividadQr by entry.savedStateHandle
                .getStateFlow<Int?>(ARG_ID_ACTIVIDAD_QR, null)
                .collectAsState()

            InventoryScreen(
                topAppBarViewModel = topAppBarViewModel,
                idActividadQr = idActividadQr,
                onIdActividadQrUsado = { entry.savedStateHandle[ARG_ID_ACTIVIDAD_QR] = null }
            )
        }
    }
}
