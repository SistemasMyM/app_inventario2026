package pe.com.mympromefar.app_inventario.ui.navigation

sealed class Screen(val route: String) {
    data object Inicio : Screen("inicio")
    data object QrEscaner : Screen ("qr_escaner")
    data object Inventario : Screen("inventario")
}
