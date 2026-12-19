package pe.com.mympromefar.app_inventario.ui.screens.inventory

import androidx.compose.ui.graphics.Color

/* =========================================================================
 *  Paleta del módulo Inventario — alineada a la línea teal del proyecto.
 * ========================================================================= */
object Inv {
    val HeaderTop   = Color(0xFF00897B)
    val HeaderBot   = Color(0xFF00695C)
    val Primary     = Color(0xFF00695C)
    val PrimaryDark = Color(0xFF003D33)
    val Mint        = Color(0xFF7DE0C6)
    val MintText    = Color(0xFFB2DFDB)
    val Accent      = Color(0xFFE6F3F0)
    val BgLight     = Color(0xFFF8F9FA)
    val Surface     = Color(0xFFFFFFFF)
    val Hairline    = Color(0xFFE7EDEB)
    val TextStrong  = Color(0xFF212529)
    val TextMuted   = Color(0xFF6C757D)
    val TextFaint   = Color(0xFF9AACA7)
    val Danger      = Color(0xFFDC3545)
    val Ok          = Color(0xFF2E7D32)
}

/* ---------- Estados ---------- */
enum class EstadoTarea(val label: String) {
    PENDIENTE("Pendiente"),
    EN_PROGRESO("En progreso"),
    COMPLETADO("Completado"),
    CON_DIFERENCIAS("Con diferencias");
}

data class EstadoStyleTarea(val fg: Color, val bg: Color, val dot: Color)

fun estadoStyle(e: EstadoTarea): EstadoStyleTarea = when (e) {
    EstadoTarea.PENDIENTE       -> EstadoStyleTarea(Color(0xFF475C6B), Color(0xFFEEF2F1), Color(0xFF94A3A0))
    EstadoTarea.EN_PROGRESO     -> EstadoStyleTarea(Inv.Primary, Inv.Accent, Color(0xFF00897B))
    EstadoTarea.COMPLETADO      -> EstadoStyleTarea(Color(0xFF2E7D32), Color(0xFFE6F4EA), Color(0xFF2F9D6F))
    EstadoTarea.CON_DIFERENCIAS -> EstadoStyleTarea(Color(0xFFC62828), Color(0xFFFDECEA), Color(0xFFD34B3F))
}
