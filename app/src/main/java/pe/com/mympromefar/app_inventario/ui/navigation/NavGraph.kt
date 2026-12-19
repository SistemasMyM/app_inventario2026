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

        composable(Screen.Inventario.route) {
            InventoryScreen(topAppBarViewModel = topAppBarViewModel)
        }
    }
}
