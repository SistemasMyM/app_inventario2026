package pe.com.mympromefar.app_inventario.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ===== Paleta de marca (alineada al estilo PromefarVentas) =====
val MyMPrimary = Color(0xFF00786A)
val MyMGreenAccent = Color(0xFF558B2F)
val MyMNavbarSecondary = Color(0xFF00AF96)
val MyMPrimaryLight = Color(0xFF439889)
val MyMPrimaryDark = Color(0xFF003D33)

// ===== Cabecera flotante y menú lateral (tokens de diseño) =====
val MyMBarSolid = MyMPrimary
val MyMBarContainer = Color(0x2EFFFFFF)      // botones sobre bloque verde
val MyMBarContent = Color(0xFFFFFFFF)
val MyMDrawerBackground = Color(0xFFF1F6F4)
val MyMDrawerHeaderStart = MyMPrimary
val MyMDrawerHeaderEnd = MyMPrimaryDark
val MyMDrawerSelected = MyMPrimary

val MyMSecondary = Color(0xFF4A6FA5)
val MyMTertiary = Color(0xFF6C757D)

// ===== Fondos y superficies =====
val MyMBackground = Color(0xFFEFF6F3)      // fondo menta (estilo referencia)
val MyMScreenBackground = MyMBackground
val MyMSurface = Color(0xFFFFFFFF)
val MyMSurfaceVariant = Color(0xFFF5F5F5)
val MyMCard = Color(0xFFF8F9FA)

// ===== Texto =====
val MyMOnSurface = Color(0xFF212529)
val MyMOnSurfaceVariant = Color(0xFF6C757D)
val MyMOnPrimary = Color(0xFFFFFFFF)

// ===== Acentos / estados =====
val MyMSuccess = Color(0xFF28A745)
val MyMWarning = Color(0xFFFFC107)
val MyMError = Color(0xFFDC3545)
val MyMAmber = Color(0xFFFF8F00)
val MyMInfo = Color(0xFF17A2B8)

val MyMBlueLight = Color(0xFFE3F2FD)
val MyMGreenLight = Color(0xFFE8F5E9)
val MyMOrangeLight = Color(0xFFFFF3E0)
val MyMPurpleLight = Color(0xFFF3E5F5)

val MyMPrimarySurface = Color(0xFFE6F3F0)
val MyMPrimarySurface2 = Color(0xFFF2FAF7)
val MyMPrimaryBorder = Color(0xFFCDE6E0)

// Estados semánticos (usados por pantallas de WMS)
val EstadoDisponibleBg = Color(0xFFFFF4E5)
val EstadoDisponibleFg = Color(0xFF9A4B00)
val EstadoDisponibleBorder = Color(0xFFE8843C)
val EstadoDisponibleSurface = Color(0xFFFFFBF5)

val WarnBg = Color(0xFFFFF4E5)
val WarnFg = Color(0xFF9A4B00)

val OnSurfaceMuted = Color(0xFF5F6368)
val OnSurfaceStrong = Color(0xFF1A1A1A)
val DividerColor = Color(0xFFECEEF1)
val EstadoVencidoFg = Color(0xFFB3261E)
val EstadoVencidoBg = Color(0xFFFCE8E6)

// ===== Paleta oscura (propia de WMS, se conserva) =====
val MyMPrimaryBright = Color(0xFF3FD4BC)
val DarkBg           = Color(0xFF0F1411)
val DarkSurface      = Color(0xFF161D1B)
val DarkSurfaceElev  = Color(0xFF1E2724)
val DarkBorder       = Color(0xFF2A3431)
val DarkBorderSoft   = Color(0xFF222B28)
val DarkTextStrong   = Color(0xFFE8F1EE)
val DarkText         = Color(0xFFC7D1CE)
val DarkTextMuted    = Color(0xFF8A9794)
val DarkDanger       = Color(0xFFFF6B5E)
val DarkGreenAccent  = Color(0xFF7BB55A)

private val DarkColorScheme = darkColorScheme(
    primary = MyMNavbarSecondary,
    onPrimary = Color.White,
    primaryContainer = MyMPrimaryDark,
    onPrimaryContainer = DarkTextStrong,
    secondary = MyMPrimaryBright,
    onSecondary = Color(0xFF003D33),
    background = DarkBg,
    onBackground = DarkTextStrong,
    surface = DarkSurface,
    onSurface = DarkTextStrong,
    surfaceVariant = DarkSurfaceElev,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderSoft,
    error = DarkDanger,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = MyMPrimary,
    onPrimary = MyMOnPrimary,
    primaryContainer = MyMPrimaryLight,
    onPrimaryContainer = MyMPrimaryDark,
    secondary = MyMSecondary,
    onSecondary = MyMOnPrimary,
    secondaryContainer = MyMSecondary.copy(alpha = 0.1f),
    onSecondaryContainer = MyMSecondary,
    tertiary = MyMTertiary,
    onTertiary = MyMOnPrimary,
    tertiaryContainer = MyMTertiary.copy(alpha = 0.1f),
    onTertiaryContainer = MyMTertiary,
    background = MyMBackground,
    onBackground = MyMOnSurface,
    surface = MyMSurface,
    onSurface = MyMOnSurface,
    surfaceVariant = MyMSurfaceVariant,
    onSurfaceVariant = MyMOnSurfaceVariant,
    error = MyMError,
    onError = MyMOnPrimary,
    errorContainer = MyMError.copy(alpha = 0.1f),
    onErrorContainer = MyMError,
    outline = MyMTertiary.copy(alpha = 0.5f)
)

@Composable
fun AlmacenWMSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val myMColors = if (darkTheme) myMDarkColors else myMLightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalMyMColors provides myMColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

// Temas específicos: se unifican al tema principal para coherencia visual.
@Composable
fun ConsultaUbicacionTheme(content: @Composable () -> Unit) = AlmacenWMSTheme(content = content)

@Composable
fun ConsultaStockTheme(content: @Composable () -> Unit) = AlmacenWMSTheme(content = content)

@Composable
fun ProgramacionTheme(content: @Composable () -> Unit) = AlmacenWMSTheme(content = content)
