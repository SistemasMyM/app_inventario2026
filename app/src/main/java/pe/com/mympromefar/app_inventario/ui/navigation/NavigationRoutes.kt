package pe.com.mympromefar.app_inventario.ui.navigation

sealed class Screen(val route: String) {
    data object Inicio : Screen("inicio")
    data object Inventario : Screen("inventario")
}
