package pe.com.mympromefar.app_inventario.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class MyMColors(
    // Branding / superficies
    val background:   Color,
    val surface:      Color,
    val surfaceAlt:   Color,
    val topBar:       Color,
    val border:       Color,
    val divider:      Color,
    val onSurface:    Color,
    val onSurfaceVar: Color,
    val onTopBar:     Color,
    val primary:      Color,
    val primaryDim:   Color,
    val primaryBg:    Color,

    // Estados de programación (semánticos)
    val estadoProgramado: Color,
    val estadoDescarga:   Color,
    val estadoProcesado:  Color,
    val estadoRechazado:  Color,

    // Semánticos generales
    val success: Color,
    val warning: Color,
    val error:   Color,
    val scrim:   Color,
)

val myMLightColors = MyMColors(
    background       = Color(0xFFEFF6F3), // menta (estilo referencia)
    surface          = Color(0xFFFFFFFF),
    surfaceAlt       = Color(0xFFF7FAF9),
    topBar           = Color(0xFF00786A),
    border           = Color(0xFFD7E5E0),
    divider          = Color(0xFFE3ECE9),
    onSurface        = Color(0xFF1A1A1A),
    onSurfaceVar     = Color(0xFF5F6A67),
    onTopBar         = Color(0xFFFFFFFF),
    primary          = Color(0xFF00786A),
    primaryDim       = Color(0xFF003D33),
    primaryBg        = Color(0xFFE6F3F0),

    estadoProgramado = Color(0xFFFFD6A5),
    estadoDescarga   = Color(0xFFFFFEC4),
    estadoProcesado  = Color(0xFFCBFFA9),
    estadoRechazado  = Color(0xFFFF9B9B),

    success          = Color(0xFF28A745),
    warning          = Color(0xFFFFC107),
    error            = Color(0xFFB3261E),
    scrim            = Color(0x80000000),
)

val myMDarkColors = MyMColors(
    background       = Color(0xFF0E1614),
    surface          = Color(0xFF15201D),
    surfaceAlt       = Color(0xFF1A2723),
    topBar           = Color(0xFF0B423B),
    border           = Color(0xFF1F2D2A),
    divider          = Color(0xFF1F2D2A),
    onSurface        = Color(0xFFE6EFEC),
    onSurfaceVar     = Color(0xFF92A7A2),
    onTopBar         = Color(0xFFFFFFFF),
    primary          = Color(0xFF4DD0BC),
    primaryDim       = Color(0xFF2EA597),
    primaryBg        = Color(0xFF1A3A35),

    estadoProgramado = Color(0xFF7A5A2A),
    estadoDescarga   = Color(0xFF7A7A2A),
    estadoProcesado  = Color(0xFF2D5A28),
    estadoRechazado  = Color(0xFF7A2A2A),

    success          = Color(0xFF5DC97F),
    warning          = Color(0xFFFFB300),
    error            = Color(0xFFE5736E),
    scrim            = Color(0xCC000000),
)

val LocalMyMColors = staticCompositionLocalOf { myMLightColors }

val MaterialTheme.myMColors: MyMColors
    @Composable
    @ReadOnlyComposable
    get() = LocalMyMColors.current
