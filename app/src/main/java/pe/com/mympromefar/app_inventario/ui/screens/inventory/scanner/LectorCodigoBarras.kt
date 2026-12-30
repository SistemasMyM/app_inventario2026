package pe.com.mympromefar.app_inventario.ui.screens.inventory.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.View
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.camera.CenterCropStrategy
import pe.com.mympromefar.app_inventario.ui.screens.inventory.Inv
import com.journeyapps.barcodescanner.Size as TamanoLector
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import kotlinx.coroutines.delay

// Solo los formatos que usamos: los demás (UPC-E, ITF, CODABAR) a veces
// "inventan" un número al ver un trozo de un código largo
private val FORMATOS = listOf(
    BarcodeFormat.CODE_128,
    BarcodeFormat.CODE_39,
    BarcodeFormat.EAN_13,
    BarcodeFormat.EAN_8,
    BarcodeFormat.UPC_A
)

private val ALTO_VENTANA = 170.dp
private val MARGEN_VENTANA = 24.dp
private val ROJO_ERROR = Color(0xFFFF6B6B)

/** Lector a pantalla completa. Devuelve el texto leído (o escrito a mano). */
@Composable
fun LectorCodigoBarras(
    pasos: List<String>,
    pasoActual: Int,
    instruccion: String,
    busca: String,
    mensajeError: String? = null,
    colorPaso: Color = Inv.Mint,
    resaltarEscribir: Boolean = false,
    etiquetaEscribir: String = "Número debajo de las barras",
    onCodigoLeido: (String) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current
    var linterna by remember { mutableStateOf(false) }
    var escribir by remember { mutableStateOf(false) }
    // Al pasar de ubicación a producto sale un check. No bloquea: la cámara sigue leyendo
    val pasoInicial = remember { pasoActual }
    var mostrarCheck by remember { mutableStateOf(false) }
    LaunchedEffect(pasoActual) {
        if (pasoActual != pasoInicial) {
            mostrarCheck = true
            delay(900)
            mostrarCheck = false
        }
    }
    val colorMarco by animateColorAsState(
        if (mensajeError != null) ROJO_ERROR else colorPaso,
        label = "colorMarco"
    )

    var conPermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { conPermiso = it }
    LaunchedEffect(Unit) { if (!conPermiso) pedirPermiso.launch(Manifest.permission.CAMERA) }

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            val anchoVentana = maxWidth - MARGEN_VENTANA * 2

            if (conPermiso) {
                VistaCamara(linterna, anchoVentana) { if (!escribir) onCodigoLeido(it) }
                MarcoEscaneo(
                    ancho = anchoVentana,
                    color = colorMarco
                )
                AnimatedVisibility(
                    visible = mostrarCheck,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        Modifier.size(110.dp).background(Inv.Ok, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check, null,
                            tint = Color.White,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = Inv.Primary),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text("Permitir usar la cámara")
                }
            }

            // ── Arriba: en qué paso va y qué debe buscar ──
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onCancelar,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
                    }
                    IndicadorPasos(pasos, pasoActual, colorPaso, Modifier.align(Alignment.Center))
                }
                Spacer(Modifier.height(14.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "BUSCA",
                            color = Inv.Primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            busca,
                            color = Inv.TextStrong,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // ── Abajo: qué hacer (o el error), y botones ──
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (mensajeError != null) {
                    Surface(
                        color = Inv.Danger,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, null, tint = Color.White)
                            Spacer(Modifier.width(12.dp))
                            Text(mensajeError, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    if (pasos.size > 1) LineaDeTiempo(pasos, pasoActual, colorPaso)
                    Text(
                        instruccion,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                    BotonRedondo(
                        icono = if (linterna) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        texto = "Linterna",
                        activo = linterna,
                        onClick = { linterna = !linterna }
                    )
                    BotonRedondo(
                        icono = Icons.Default.Keyboard,
                        texto = "Escribir código",
                        activo = resaltarEscribir,
                        colorActivo = colorPaso,
                        onClick = { escribir = true }
                    )
                }
            }
        }

        if (escribir) {
            EscribirCodigoDialog(
                etiqueta = etiquetaEscribir,
                onAceptar = { escribir = false; onCodigoLeido(it) },
                onCerrar = { escribir = false }
            )
        }
    }
}

@Composable
private fun IndicadorPasos(pasos: List<String>, pasoActual: Int, colorPaso: Color, modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pasos.forEachIndexed { i, nombre ->
            val actual = i == pasoActual
            Surface(
                color = if (actual) colorPaso else Color.White.copy(alpha = 0.18f),
                contentColor = if (actual) Inv.PrimaryDark else Color.White,
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (i < pasoActual) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                    } else {
                        Text("${i + 1}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(nombre, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private val CIRCULO_PASO = 34.dp
private val LARGO_LINEA = 100.dp

/** Pasos unidos por una línea: hecho = verde con check, actual = color del paso, pendiente = gris. */
@Composable
private fun LineaDeTiempo(pasos: List<String>, pasoActual: Int, colorPaso: Color) {
    val pendiente = Color(0xFF4A4A4A)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            pasos.forEachIndexed { i, _ ->
                if (i > 0) {
                    val colorLinea by animateColorAsState(
                        if (i <= pasoActual) Inv.Mint else pendiente,
                        label = "colorLinea"
                    )
                    Box(Modifier.width(LARGO_LINEA).height(4.dp).background(colorLinea))
                }
                val colorCirculo by animateColorAsState(
                    when {
                        i < pasoActual -> Inv.Mint
                        i == pasoActual -> colorPaso
                        else -> pendiente
                    },
                    label = "colorCirculo"
                )
                Box(
                    Modifier.size(CIRCULO_PASO).background(colorCirculo, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (i < pasoActual) {
                        Icon(
                            Icons.Default.Check, null,
                            tint = Inv.PrimaryDark,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            "${i + 1}",
                            color = if (i == pasoActual) Inv.PrimaryDark else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // Cada nombre mide círculo + línea: así queda centrado bajo su círculo
        Row {
            pasos.forEachIndexed { i, nombre ->
                Text(
                    nombre,
                    color = if (i == pasoActual) colorPaso else Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(CIRCULO_PASO + LARGO_LINEA)
                )
            }
        }
    }
}

/** Oscurece todo menos la ventana central, con esquinas y una línea que se mueve. */
@Composable
private fun MarcoEscaneo(ancho: Dp, color: Color) {
    val avance by rememberInfiniteTransition(label = "linea").animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "avance"
    )

    Canvas(Modifier.fillMaxSize()) {
        val w = ancho.toPx()
        val h = ALTO_VENTANA.toPx()
        val izq = (size.width - w) / 2
        val arriba = (size.height - h) / 2
        val radio = CornerRadius(20.dp.toPx())

        val fondo = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addRoundRect(RoundRect(Rect(Offset(izq, arriba), Size(w, h)), radio))
        }
        drawPath(fondo, Color.Black.copy(alpha = 0.65f))

        val grosor = 5.dp.toPx()
        val esquina = 34.dp.toPx()
        for (x in listOf(izq, izq + w - esquina)) {
            for (y in listOf(arriba, arriba + h - esquina)) {
                clipRect(x - grosor, y - grosor, x + esquina + grosor, y + esquina + grosor) {
                    drawRoundRect(color, Offset(izq, arriba), Size(w, h), radio, Stroke(grosor))
                }
            }
        }

        drawLine(
            color = color,
            start = Offset(izq + 16.dp.toPx(), arriba + h * avance),
            end = Offset(izq + w - 16.dp.toPx(), arriba + h * avance),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun BotonRedondo(
    icono: ImageVector,
    texto: String,
    activo: Boolean,
    colorActivo: Color = Color.White,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (activo) colorActivo else Color.White.copy(alpha = 0.18f),
            contentColor = if (activo) Inv.PrimaryDark else Color.White,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icono, contentDescription = texto, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(texto, color = Color.White, fontSize = 13.sp)
    }
}

/** Para cuando la etiqueta está rota o no se deja leer. */
@Composable
private fun EscribirCodigoDialog(
    etiqueta: String,
    onAceptar: (String) -> Unit,
    onCerrar: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    fun aceptar() {
        if (texto.isNotBlank()) onAceptar(texto.trim())
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Escribir el código") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text(etiqueta) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { aceptar() }),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { aceptar() },
                enabled = texto.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Inv.Primary)
            ) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Volver", color = Inv.Primary) }
        }
    )
}

@Composable
private fun VistaCamara(linterna: Boolean, anchoVentana: Dp, onLeido: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val alLeer by rememberUpdatedState(onLeido)
    // Solo se lee lo que está dentro de la ventana
    val ventana = with(LocalDensity.current) {
        TamanoLector(anchoVentana.roundToPx(), ALTO_VENTANA.roundToPx())
    }

    val scannerView = remember {
        var ultimoCodigo = ""
        var ultimaLectura = 0L
        DecoratedBarcodeView(context).apply {
            barcodeView.decoderFactory = DefaultDecoderFactory(FORMATOS)
            barcodeView.previewScalingStrategy = CenterCropStrategy()
            barcodeView.framingRectSize = ventana
            viewFinder.visibility = View.GONE
            setStatusText("")
            decodeContinuous { result ->
                val codigo = result.text?.trim().orEmpty()
                val ahora = SystemClock.elapsedRealtime()
                // La cámara lee varias veces por segundo: el mismo código se ignora 3 s
                if (codigo.isNotEmpty() &&
                    (codigo != ultimoCodigo || ahora - ultimaLectura > 3000)
                ) {
                    ultimoCodigo = codigo
                    ultimaLectura = ahora
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    alLeer(codigo)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> scannerView.resume()
                Lifecycle.Event.ON_PAUSE -> scannerView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        scannerView.resume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            scannerView.pause()
        }
    }

    LaunchedEffect(linterna) {
        if (linterna) scannerView.setTorchOn() else scannerView.setTorchOff()
    }

    AndroidView(factory = { scannerView }, modifier = Modifier.fillMaxSize())
}
