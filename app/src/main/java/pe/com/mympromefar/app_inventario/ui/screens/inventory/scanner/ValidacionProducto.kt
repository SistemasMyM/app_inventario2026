package pe.com.mympromefar.app_inventario.ui.screens.inventory.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.com.mympromefar.app_inventario.DTO.DetalleInventarioItem
import pe.com.mympromefar.app_inventario.ui.screens.inventory.Inv

private enum class Etapa {
    LEER_UBICACION, LEER_PRODUCTO,
    PRODUCTO_DISTINTO, LISTO
}

/** Guía a la persona: ubicación → producto → a contar. */
@Composable
fun ValidacionProducto(
    item: DetalleInventarioItem,
    onValidado: () -> Unit,
    onReportar: () -> Unit,
    onCancelar: () -> Unit
) {
    val codigoUbicacion = item.ccodigoubicacion.orEmpty().trim()
    // Las soluciones no tienen lugar fijo: solo se verifica el producto
    val pideUbicacion = !item.bsolucion && codigoUbicacion.isNotEmpty()

    val codigoBarra = item.ccodigobarra.orEmpty().trim()
    // Vale cualquiera de los dos: código de barras o código del producto
    val codigosValidos = listOf(codigoBarra, item.idproducto.trim()).filter { it.isNotEmpty() }

    val pasos = if (pideUbicacion) listOf("Ubicación", "Producto") else listOf("Producto")

    var etapa by remember {
        mutableStateOf(if (pideUbicacion) Etapa.LEER_UBICACION else Etapa.LEER_PRODUCTO)
    }
    var error by remember { mutableStateOf<String?>(null) }
    var avisoEtiqueta by remember { mutableStateOf<String?>(null) }
    var confirmarSalida by remember { mutableStateOf(false) }
    var etiquetaLeida by remember { mutableStateOf("") }

    fun salir() {
        if (etiquetaLeida.isNotEmpty()) confirmarSalida = true else onCancelar()
    }

    fun revisarUbicacion(leido: String) {
        if (etapa != Etapa.LEER_UBICACION) return
        // La etiqueta del estante trae: ubicación|lote|producto
        val partes = leido.split("|").map { it.trim() }
        if (!partes[0].equals(codigoUbicacion, ignoreCase = true)) {
            error = "Esta no es la ubicación. Busca la etiqueta ${item.cubicacion.trim()}"
            return
        }
        avisoEtiqueta = when {
            partes.size < 3 -> null
            partes[2] != item.idproducto.trim() ->
                "La etiqueta del estante es de otro producto. Revisa bien la caja."
            partes[1] != item.idlote.toString() ->
                "La etiqueta del estante es de otro lote. Revisa el lote de la caja."
            else -> null
        }
        error = null
        etiquetaLeida = leido
        etapa = Etapa.LEER_PRODUCTO
    }

    fun revisarProducto(leido: String) {
        if (etapa != Etapa.LEER_PRODUCTO || confirmarSalida) return
        // La cámara sigue abierta y puede volver a leer el estante: se ignora
        if (leido == etiquetaLeida) return
        if (leido.contains("|")) {
            error = "Esa es la etiqueta del estante. Escanea el código de la caja."
            return
        }
        error = null
        val coincide = codigosValidos.any {
            it.trimStart('0').equals(leido.trimStart('0'), ignoreCase = true)
        }
        etapa = if (coincide) Etapa.LISTO else Etapa.PRODUCTO_DISTINTO
    }

    when (etapa) {
       /*Etapa.AVISO_UBICACION -> Aviso(
            icono = Icons.Default.Place,
            paso = "PASO 1 DE 2",
            titulo = "Escanea la etiqueta del estante",
            destacado = item.cubicacion.trim(),
            boton = "Abrir cámara",
            onBoton = { etapa = Etapa.LEER_UBICACION },
            onCerrar = onCancelar
        )

        Etapa.LEER_UBICACION -> LectorCodigoBarras(
            pasos = pasos,
            pasoActual = 0,
            instruccion = "Escanea la etiqueta del estante",
            busca = item.cubicacion.trim(),
            mensajeError = error,
            onCodigoLeido = { revisarUbicacion(it) },
            onCancelar = onCancelar
        )

        Etapa.AVISO_PRODUCTO -> Aviso(
            icono = Icons.Default.Inventory2,
            paso = if (pideUbicacion) "UBICACIÓN CORRECTA · PASO 2 DE 2" else "PASO ÚNICO",
            titulo = "Ahora escanea la caja del producto",
            destacado = item.cnomproducto.trim(),
            advertencia = avisoEtiqueta ?: when {
                !item.bsolucion && codigoUbicacion.isEmpty() ->
                    "Este producto no tiene código de ubicación: solo se revisará el producto."
                codigoBarra.isEmpty() ->
                    "No tiene código de barras registrado: escribe el código del producto."
                else -> null
            },
            boton = "Abrir cámara",
            onBoton = { etapa = Etapa.LEER_PRODUCTO },
            onCerrar = onCancelar
        )

        Etapa.LEER_PRODUCTO -> LectorCodigoBarras(
            pasos = pasos,
            pasoActual = pasos.lastIndex,
            instruccion = "Escanea la caja del producto",
            busca = item.cnomproducto.trim(),
            mensajeError = error,
            onCodigoLeido = { revisarProducto(it) },
            onCancelar = onCancelar
        )*/
        Etapa.LEER_UBICACION, Etapa.LEER_PRODUCTO -> {
            val enUbicacion = etapa == Etapa.LEER_UBICACION
            LectorCodigoBarras(
                pasos = pasos,
                pasoActual = if (enUbicacion) 0 else pasos.lastIndex,
                instruccion = when {
                    enUbicacion -> "Escanea la etiqueta del estante"
                    codigoBarra.isEmpty() -> "Sin código de barras: toca Escribir y pon el código del producto"
                    else -> "Escanea la caja. Si no tiene código de barras, toca Escribir"
                },
                busca = if (enUbicacion) item.cubicacion.trim() else item.cnomproducto.trim(),
                mensajeError = error,
                etiquetaEscribir = if (enUbicacion) "Código de la ubicación"
                else "Código de barras o código del producto",
                onCodigoLeido = { if (enUbicacion) revisarUbicacion(it) else revisarProducto(it) },
                onCancelar = { salir() }
            )
        }

        Etapa.PRODUCTO_DISTINTO -> Aviso(
            icono = Icons.Default.Close,
            colorIcono = Inv.Danger,
            paso = "NO COINCIDE",
            titulo = "Ese no es el producto",
            destacado = item.cnomproducto.trim(),
            boton = "Escanear otra vez",
            onBoton = { etapa = Etapa.LEER_PRODUCTO },
            botonSecundario = "Reportar incidencia",
            onSecundario = onReportar,
            onCerrar = { salir() }
        )

        Etapa.LISTO -> Aviso(
            icono = Icons.Default.Check,
            colorIcono = Inv.Ok,
            paso = "PRODUCTO CORRECTO",
            titulo = "Cuenta las unidades y escribe la cantidad",
            destacado = "Lote ${item.clote.trim()}",
            advertencia = avisoEtiqueta
                ?: if (!item.bsolucion && codigoUbicacion.isEmpty())
                    "Este producto no tiene código de ubicación: solo se revisó el producto."
                else null,
            boton = "Contar",
            onBoton = onValidado,
            onCerrar = onValidado,
            mostrarCerrar = false
        )
    }
    if (confirmarSalida) {
        Aviso(
            icono = Icons.Default.Warning,
            colorIcono = Color(0xFFF57F17),
            paso = "UBICACIÓN YA ESCANEADA",
            titulo = "¿Seguro que quieres salir?",
            //destacado = item.cnomproducto.trim(),
            destacado = "",
            advertencia = "Si sales, tendrás que escanear la ubicación otra vez.",
            boton = "Seguir escaneando",
            onBoton = { confirmarSalida = false },
            botonSecundario = "Salir",
            onSecundario = onCancelar,
            onCerrar = { confirmarSalida = false },
            mostrarCerrar = false
        )
    }
}

@Composable
private fun Aviso(
    icono: ImageVector,
    paso: String,
    titulo: String,
    destacado: String,
    boton: String,
    onBoton: () -> Unit,
    onCerrar: () -> Unit,
    colorIcono: Color = Inv.Primary,
    advertencia: String? = null,
    botonSecundario: String? = null,
    onSecundario: () -> Unit = {},
    mostrarCerrar: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = Color.White,
        icon = {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(colorIcono.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, null, tint = colorIcono, modifier = Modifier.size(38.dp))
            }
        },
        title = {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(paso, color = colorIcono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    titulo,
                    color = Inv.TextStrong,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Inv.Accent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    /*Text(
                        destacado,
                        color = Inv.PrimaryDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )*/
                }
                if (advertencia != null) {
                    Surface(
                        color = Color(0xFFFFF8E1),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            advertencia,
                            color = Color(0xFF8A4B00),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onBoton,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Inv.Primary),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(boton, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                if (botonSecundario != null) {
                    TextButton(onClick = onSecundario) {
                        Text(botonSecundario, color = Inv.Danger, fontWeight = FontWeight.Bold)
                    }
                }
                if (mostrarCerrar) {
                    TextButton(onClick = onCerrar) {
                        Text("Cerrar", color = Inv.TextMuted)
                    }
                }
            }
        }
    )
}
