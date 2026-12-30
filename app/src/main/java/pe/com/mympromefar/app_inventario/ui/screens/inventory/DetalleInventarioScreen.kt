package pe.com.mympromefar.app_inventario.ui.screens.inventory

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.com.mympromefar.app_inventario.DTO.DetalleInventarioItem
import pe.com.mympromefar.app_inventario.DTO.ResumenActividadInventario
import pe.com.mympromefar.app_inventario.ui.components.BaseScreen
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarViewModel
import pe.com.mympromefar.app_inventario.ui.screens.inventory.scanner.ValidacionProducto
import pe.com.mympromefar.app_inventario.ui.screens.inventory.viewmodel.InventoryViewModel
import java.util.Calendar
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.LocalPinnableContainer


// "INVENTARIO ANUAL MASTER_MR_52-52 NIVEL 1 [FACIL]" → "MASTER MR 52 NIVEL 1"
private fun tituloCorto(cnombre: String): String =
    cnombre.substringBefore(" [")
        .replace(Regex("^INVENTARIO ANUAL\\s+", RegexOption.IGNORE_CASE), "")
        .replace(Regex("_([^_\\s]+)-\\1(?=\\s|$)"), "_$1")   // 52-52 → 52
        .replace('_', ' ')
        .trim()

// ── Pantalla de detalle ──

@Composable
fun DetalleInventarioScreen(
    topAppBarViewModel: TopAppBarViewModel,
    inventoryViewModel: InventoryViewModel,
    actividad: ResumenActividadInventario,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val detalle     by inventoryViewModel.detalle.collectAsState()
    val isLoading   by inventoryViewModel.isLoading.collectAsState()
    val savingItems by inventoryViewModel.savingItems.collectAsState()
    val savedItems  by inventoryViewModel.savedItems.collectAsState()
    val errorMsg    by inventoryViewModel.errorMsg.collectAsState()

    errorMsg?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            inventoryViewModel.clearError()
        }
    }

    val fisicos by inventoryViewModel.fisicos.collectAsState()
    val validados by inventoryViewModel.validados.collectAsState()
    LaunchedEffect(detalle) {
        inventoryViewModel.sincronizarFisicos(detalle)
    }

    val collapsed by inventoryViewModel.nivelesColapsados.collectAsState()

    val esActividadRack = remember(actividad.cnombre) {
        actividad.cnombre.trim().startsWith("RACK_", ignoreCase = true) ||
                actividad.cnombre.trim().startsWith("MASTER_", ignoreCase = true)
    }

    /*val groupedByNivel = remember(detalle) {
        detalle.groupBy { it.nnivel }.toSortedMap()
    }*/
    val groupedByNivel = remember(detalle) {
        detalle.sortedBy { it.nposicion }
            .groupBy { it.nnivel }
            .toSortedMap()
    }
    /*val groupedByUbicacion = remember(detalle) {
        detalle.groupBy { it.cubicacion.trim().ifBlank { "Ubicación no especificada" } }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }*/

    val groupedByUbicacion = remember(detalle) {
        detalle.sortedWith(
            compareBy({ it.cnomproducto.lowercase() }, { it.clote.lowercase() }, { it.iddetalle })
        )
            .groupBy { it.cubicacion.trim().ifBlank { "Ubicación no especificada" } }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }

    val titulo = remember(actividad.cnombre) { tituloCorto(actividad.cnombre) }

    val totalItems     = detalle.size
    val revisadosTotal = detalle.count { it.brevisado || it.iddetalle in savedItems }
    val terminado by inventoryViewModel.terminando.collectAsState()
    val observacion by inventoryViewModel.observacion.collectAsState()

    BaseScreen(
        topAppBarViewModel = topAppBarViewModel,
        title = titulo,
        showBackButton = true,
        showMenuButton = false,
        onBack = onBack
    ) {
        val isCompleted = revisadosTotal == totalItems && totalItems > 0

        Box(Modifier.fillMaxSize()) {
            Column(Modifier
                .fillMaxSize()
                .background(Inv.BgLight)) {

                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Inv.HeaderTop, Inv.HeaderBot)))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                actividad.almacen,
                                color = Inv.MintText, fontSize = 11.sp, fontWeight = FontWeight.Medium
                            )
                            Text(
                                detalle.firstOrNull()?.cnomarea ?: "",
                                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            "$revisadosTotal / $totalItems revisados",
                            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    ProgressTrack(
                        value = if (totalItems > 0) revisadosTotal.toFloat() / totalItems else 0f,
                        color = Inv.Mint,
                        track = Color.White.copy(alpha = 0.2f),
                        height = 5.dp
                    )
                    // Por rack no hay cabeceras de ubicación: la leyenda se abre desde aquí
                    val ejemplo = detalle.firstOrNull()
                    if (esActividadRack && ejemplo != null && tieneLeyenda(ejemplo.cubicacion)) {
                        var verLeyenda by remember { mutableStateOf(false) }
                        TextButton(onClick = { verLeyenda = true }) {
                            Icon(
                                Icons.Default.Info, null,
                                tint = Color.White, modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Cómo leer la ubicación", color = Color.White, fontSize = 13.sp)
                        }
                        if (verLeyenda) {
                            LeyendaUbicacionDialog(
                                ejemplo.cubicacion, ejemplo.cnomarea,
                                onCerrar = { verLeyenda = false }
                            )
                        }
                    }
                }

                // Racks se recorren por nivel/posición; las demás actividades,
                // por la ubicación física que debe encontrar el operario.
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(10.dp, 8.dp, 10.dp, if (isCompleted) 100.dp else 24.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (esActividadRack) {
                        groupedByNivel.forEach { (nivel, itemsNivel) ->
                            val isExpanded = nivel !in collapsed
                            val revisadosNivel = itemsNivel.count {
                                it.brevisado || it.iddetalle in savedItems
                            }

                            item(key = "hdr_nivel_$nivel") {
                                NivelHeader(
                                    nivel = nivel,
                                    total = itemsNivel.size,
                                    revisados = revisadosNivel,
                                    expanded = isExpanded,
                                    onToggle = { inventoryViewModel.toggleNivel(nivel) }
                                )
                            }

                            if (isExpanded) {
                                items(
                                    key = { it.iddetalle },
                                    items = itemsNivel
                                ) { item ->
                                    ItemCard(
                                        item = item,
                                        fisico = fisicos[item.iddetalle]
                                            ?: (if (item.brevisado) item.ncantidad.toString() else "0"),
                                        isSaving = item.iddetalle in savingItems,
                                        isSaved = item.iddetalle in savedItems || item.brevisado,
                                        mostrarUbicacion = true,
                                        mostrarPosicion = true,
                                        validado = item.iddetalle in validados,
                                        onValidado = { inventoryViewModel.marcarValidado(item.iddetalle) },
                                        onChange = { inventoryViewModel.setFisico(item.iddetalle, it) },
                                        onGuardar = {
                                            inventoryViewModel.guardarItemInventario(
                                                iddetalle = item.iddetalle,
                                                idlote = item.idlote.toString(),
                                                ncontado = fisicos[item.iddetalle]?.toIntOrNull()
                                                    ?: item.ncantidad
                                            )
                                        },
                                        onCorregir = { nueva ->
                                            inventoryViewModel.guardarItemInventario(
                                                iddetalle = item.iddetalle,
                                                idlote = item.idlote.toString(),
                                                ncontado = nueva
                                            )
                                        },
                                        onReportar = { texto ->
                                            inventoryViewModel.reportarIncidencia(item.iddetalle, texto)
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        groupedByUbicacion.forEach { (ubicacion, itemsUbicacion) ->
                            val revisadosUbicacion = itemsUbicacion.count {
                                it.brevisado || it.iddetalle in savedItems
                            }

                            item(key = "hdr_ubicacion_$ubicacion") {
                                UbicacionHeader(
                                    ubicacion = ubicacion,
                                    nombreArea = itemsUbicacion.first().cnomarea,
                                    total = itemsUbicacion.size,
                                    revisados = revisadosUbicacion
                                )
                            }
                            items(
                                items = itemsUbicacion,
                                key = { it.iddetalle }
                            ) { item ->
                                ItemCard(
                                    item = item,
                                    fisico = fisicos[item.iddetalle]
                                        ?: (if (item.brevisado) item.ncantidad.toString() else "0"),
                                    isSaving = item.iddetalle in savingItems,
                                    isSaved = item.iddetalle in savedItems || item.brevisado,
                                    mostrarUbicacion = false,
                                    mostrarPosicion = false,
                                    validado = item.iddetalle in validados,
                                    onValidado = { inventoryViewModel.marcarValidado(item.iddetalle) },
                                    onChange = { inventoryViewModel.setFisico(item.iddetalle, it) },
                                    onGuardar = {
                                        inventoryViewModel.guardarItemInventario(
                                            iddetalle = item.iddetalle,
                                            idlote = item.idlote.toString(),
                                            ncontado = fisicos[item.iddetalle]?.toIntOrNull()
                                                ?: item.ncantidad
                                        )
                                    },
                                    onCorregir = { nueva ->
                                        inventoryViewModel.guardarItemInventario(
                                            iddetalle = item.iddetalle,
                                            idlote = item.idlote.toString(),
                                            ncontado = nueva
                                        )
                                    },
                                    onReportar = { texto ->
                                        inventoryViewModel.reportarIncidencia(item.iddetalle, texto)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isCompleted) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = observacion,
                        onValueChange = { inventoryViewModel.setObservacion(it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !terminado,
                        placeholder = { Text("Observación (opcional)") },
                        label = { Text("Observación") },
                        minLines = 1,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Inv.Primary,
                            focusedLabelColor  = Inv.Primary,
                            cursorColor        = Inv.Primary
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            inventoryViewModel.terminarActividad(
                                idactividad = actividad.idactividad,
                                observacion = observacion.trim()
                            ) {
                                onBack()   // vuelve al listado al terminar con éxito
                            }
                        },
                        enabled = !terminado && savingItems.isEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Inv.Ok
                        )
                    ) {
                        if (terminado) {
                            CircularProgressIndicator(
                                Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Terminar tarea",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Spinner central solo mientras carga la primera vez
            if (isLoading && detalle.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Inv.Primary) }
            }
        }
    }
}

@Composable
private fun UbicacionHeader(
    ubicacion: String,
    nombreArea: String,
    total: Int,
    revisados: Int
) {
    val done = revisados == total && total > 0
    val color = if (done) Inv.Ok else Inv.Primary
    val conLeyenda = tieneLeyenda(ubicacion)
    var verLeyenda by remember { mutableStateOf(false) }

    if (verLeyenda) {
        LeyendaUbicacionDialog(ubicacion, nombreArea, onCerrar = { verLeyenda = false })
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (done) Color(0xFFF0FBF9) else Inv.Surface)
            .clickable(enabled = conLeyenda) { verLeyenda = true }
            .border(1.dp, if (done) Color(0xFFB2DFDB) else Inv.Hairline, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (done) Color(0xFFE0F2F1) else Inv.Accent
        ) {
            Icon(
                Icons.Default.Place,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .padding(7.dp)
                    .size(18.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ubicacion,
                    color = Inv.TextStrong,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (conLeyenda) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Cómo leer la ubicación",
                        tint = Inv.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                if (total == 1) "1 ítem en esta ubicación" else "$total ítems en esta ubicación",
                color = Inv.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "$revisados/$total",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// ── Cabecera de nivel ─────────────────────────────────────────────────────────

@Composable
private fun NivelHeader(
    nivel: Int,
    total: Int,
    revisados: Int,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val done  = revisados == total && total > 0
    val color = if (done) Inv.Ok else Inv.Primary
    val pct   = if (total > 0) revisados.toFloat() / total else 0f

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (done) Color(0xFFF0FBF9) else Inv.Surface)
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Nivel badge
        Surface(shape = RoundedCornerShape(7.dp), color = if (done) Color(0xFFE0F2F1) else Inv.Accent) {
            Text(
                "N$nivel",
                color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.width(10.dp))

        // Barra de progreso + label
        Column(Modifier.weight(1f)) {
            Text(
                "Nivel $nivel  ·  $total productos",
                color = Inv.TextStrong, fontSize = 13.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            ProgressTrack(pct, color = color, track = Color(0xFFEAF0EE), height = 4.dp)
        }
        Spacer(Modifier.width(8.dp))

        Text(
            "$revisados/$total",
            color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowUp
            else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = Inv.TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

// ── Card de ítem (compacta) ───────────────────────────────────────────────────

// Agrupa los 4 colores que definen el aspecto de la tarjeta según su estado.
private data class VencColorSet(
    val border: Color,
    val bg: Color,
    val badgeBg: Color,
    val badgeFg: Color
)

// cfecven llega como "yyyy-MM" (año-mes). Devuelve los meses de calendario que
// faltan hasta ese mes: 0 = vence este mes, negativo = ya vencido, null = sin fecha.
private fun mesesParaVencer(fecven: String?): Int? {
    if (fecven.isNullOrBlank()) return null
    val parts = fecven.trim().split("-")
    if (parts.size < 2) return null
    val anioVen = parts[0].toIntOrNull() ?: return null
    val mesVen  = parts[1].toIntOrNull() ?: return null
    val hoy = Calendar.getInstance()
    val anioHoy = hoy.get(Calendar.YEAR)
    val mesHoy  = hoy.get(Calendar.MONTH) + 1  // Calendar.MONTH es 0-based
    return (anioVen - anioHoy) * 12 + (mesVen - mesHoy)
}

@Composable
private fun ItemCard(
    item: DetalleInventarioItem,
    fisico: String,
    isSaving: Boolean,
    isSaved: Boolean,
    mostrarUbicacion: Boolean,
    mostrarPosicion: Boolean,
    validado: Boolean,
    onValidado: () -> Unit,
    onChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCorregir: (Int) -> Unit,
    onReportar: (String) -> Unit
) {
    val mesesVen = mesesParaVencer(item.cfecven)
    val colorSet = when {
        isSaved -> VencColorSet(Inv.Ok, Color(-0x371937), Inv.Ok, Color.White)
        mesesVen != null && mesesVen <= 3 -> VencColorSet(Color(0xFFEF9A9A), Color(0xFFFDECEA), Color(0xFFF9DEDC), Color(0xFFC62828))
        mesesVen != null && mesesVen <= 6 -> VencColorSet(Color(0xFFFFE082), Color(0xFFFFF8E1), Color(0xFFFFECB3), Color(0xFFF57F17))
        else                              -> VencColorSet(Inv.Hairline, Inv.Surface, Inv.Accent, Inv.Primary)
    }
    val borderColor = colorSet.border
    val bgColor     = colorSet.bg
    val badgeBg     = colorSet.badgeBg
    val badgeFg     = colorSet.badgeFg

    // Un toque en OK abre una confirmación, para evitar registros accidentales.
    var confirmarGuardado by remember { mutableStateOf(false) }
    var showIncidencia by remember { mutableStateOf(false) }
    var validando by remember { mutableStateOf(false) }
    var corrigiendo by remember { mutableStateOf(false) }
    // Con una ventana abierta, la lista no debe eliminar esta tarjeta
    // aunque el teclado la deje fuera de la pantalla
    val hayVentana = validando || confirmarGuardado || corrigiendo || showIncidencia
    val contenedor = LocalPinnableContainer.current
    DisposableEffect(hayVentana, contenedor) {
        val fijada = if (hayVentana) contenedor?.pin() else null
        onDispose { fijada?.release() }
    }
    // Al escribir la cantidad, sube la tarjeta completa por encima del teclado
    val traerCard = remember { BringIntoViewRequester() }
    var escribiendo by remember { mutableStateOf(false) }
    LaunchedEffect(escribiendo) {
        if (escribiendo) {
            delay(350)   // espera a que el teclado termine de subir
            traerCard.bringIntoView()
        }
    }

    Surface(
        modifier = Modifier
            .bringIntoViewRequester(traerCard)
            .onFocusChanged { escribiendo = it.hasFocus },
        shape = RoundedCornerShape(11.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                //.clickable(enabled = !isSaved && !validado) { validando = true },
                .clickable(enabled = !isSaved && !validado) { validando = true },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mostrarPosicion) {
                Box(
                    Modifier
                        .width(34.dp)
                        .defaultMinSize(minHeight = 1.dp)
                        .fillMaxHeight()
                        .background(
                            badgeBg,
                            RoundedCornerShape(topStart = 11.dp, bottomStart = 11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "P%02d".format(item.nposicion),
                        color = badgeFg, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )
                }
            }

            Column(
                Modifier
                    .weight(1f)
                    .padding(
                        start = if (mostrarPosicion) 9.dp else 12.dp,
                        end = 10.dp,
                        top = 7.dp,
                        bottom = 7.dp
                    )
            ) {
                Text(
                    "${item.idproducto}-${item.cnomproducto}",
                    color = Inv.TextStrong,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (mostrarUbicacion) MiniChip(item.cubicacion)
                    MiniChip("L:${item.clote}")
                    MiniChip(item.cfecven.trim())
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "CONTADO", color = Inv.Primary,
                            fontSize = 8.sp, fontWeight = FontWeight.Bold
                        )
                        CantidadInput(
                            value    = fisico,
                            enabled  = validado && !isSaved && !isSaving,
                            onChange = onChange
                        )
                    }

                    if (!validado && !isSaved) {
                        Text(
                            "Toca para escanear" ,
                            color = Inv.Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    } else if (isSaved) {
                        Text(
                            "✓ Contado",
                            color = Inv.Ok,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }

                    IconButton(
                        onClick = { showIncidencia = true},
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.PriorityHigh,
                            contentDescription = "Reportar incidencia",
                            tint = Color(0xFFF57F17),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (isSaved) {
                        Button(
                            onClick = { corrigiendo = true },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Inv.Ok),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Edit, null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (isSaving) "Guardando" else "Corregir",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick  = { confirmarGuardado = true },
                            enabled  = validado && !isSaving && fisico.isNotEmpty(),
                            shape    = RoundedCornerShape(8.dp),
                            colors   = ButtonDefaults.buttonColors(
                                containerColor         = Inv.Primary,
                                disabledContainerColor = Color(0xFF9AACA7)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    Modifier.size(13.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.Save, null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "OK",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (validando) {
        ValidacionProducto(
            item = item,
            onValidado = { validando = false; onValidado() },
            onReportar = { validando = false; showIncidencia = true },
            onCancelar = { validando = false }
        )
    }
    if (confirmarGuardado) {
        ConfirmarGuardadoDialog(
            producto  = "${item.idproducto}-${item.cnomproducto}",
            lote      = item.clote,
            cantidad  = fisico,
            onDismiss = { confirmarGuardado = false },
            onConfirm = {
                confirmarGuardado = false
                onGuardar()
            }
        )
    }
    if (corrigiendo) {
        CorregirConteoDialog(
            producto = "${item.idproducto}-${item.cnomproducto}",
            lote = item.clote,
            cantidadActual = fisico,
            onDismiss = { corrigiendo = false },
            onConfirm = { nueva ->
                corrigiendo = false
                onCorregir(nueva)
            }
        )
    }
    if (showIncidencia) {
        IncidenciaDialog(
            producto  = "${item.idproducto}-${item.cnomproducto}",
            onDismiss = { showIncidencia = false },
            onConfirm = { texto ->
                onReportar(texto)
                onValidado()   // con incidencia se puede contar (o poner 0)
                showIncidencia = false
            }
        )
    }
}

// ── Entrada de cantidad (compacta) ────────────────────────────────────────────

@Composable
private fun CantidadInput(
    value: String,
    enabled: Boolean,
    onChange: (String) -> Unit
) {
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    if (field.text != value) {
        field = TextFieldValue(value, TextRange(value.length))
    }

    Box(
        Modifier
            .width(64.dp)
            .height(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (enabled) Color(0xFFF0F4F3) else Color(0xFFE8EDEB))
            .border(
                1.dp,
                if (enabled) Inv.Hairline else Color.Transparent,
                RoundedCornerShape(7.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = field,
            onValueChange = { nuevo ->
                val txt = nuevo.text
                if (!enabled || !txt.all { it.isDigit() }) return@BasicTextField

                val anterior = field.text
                val cursor   = nuevo.selection.start
                val limpio: String
                val nuevoCursor: Int

                if (anterior == "0" && txt.length == 2) {
                    limpio      = txt.removeRange(if (cursor == 1) 1 else 0, if (cursor == 1) 2 else 1)
                    nuevoCursor = limpio.length
                } else {
                    limpio      = if (txt.length > 1) txt.trimStart('0').ifEmpty { "0" } else txt
                    nuevoCursor = (cursor - (txt.length - limpio.length)).coerceIn(0, limpio.length)
                }

                field = TextFieldValue(limpio, TextRange(nuevoCursor))
                onChange(limpio)
            },
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = if (enabled) Inv.TextStrong else Inv.TextMuted
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(Inv.Primary),
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (field.text.isEmpty()) {
                        Text(
                            "0",
                            color = Inv.TextFaint,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    inner()
                }
            }
        )
    }
}

// ── Chip de metadato ──────────────────────────────────────────────────────────

@Composable
private fun MiniChip(text: String) {
    Surface(shape = RoundedCornerShape(5.dp), color = Color(0xFFF1F5F4)) {
        Text(
            text,
            color = Inv.TextMuted,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

// ── Confirmación antes de guardar ─────────────────────────────────────────────

@Composable
private fun ConfirmarGuardadoDialog(
    producto: String,
    lote: String,
    cantidad: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val unidades = if (cantidad == "1") "1 unidad" else "$cantidad unidades"

    AlertDialog(
        onDismissRequest = onDismiss,
        icon  = { Icon(Icons.Default.Save, null, tint = Inv.Primary) },
        title = {
            Text(
                "¿Guardar $unidades?",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(producto, color = Inv.TextStrong, fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text("Lote $lote", color = Inv.TextMuted, fontSize = 14.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Inv.Primary)
            ) { Text("Sí, guardar", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Corregir", color = Inv.TextMuted, fontSize = 15.sp)
            }
        }
    )
}

@Composable
private fun CorregirConteoDialog(
    producto: String,
    lote: String,
    cantidadActual: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var texto by remember { mutableStateOf("") }
    val nueva = texto.toIntOrNull()   // null si está vacío

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Edit, null, tint = Inv.Primary) },
        title = {
            Text(
                "Corregir conteo",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        },
        text = {
            Column {
                Text(producto, color = Inv.TextStrong, fontSize = 15.sp)
                Text("Lote $lote", color = Inv.TextMuted, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Guardaste: $cantidadActual",
                    color = Inv.Primary, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = texto,
                    onValueChange = { nuevo -> if (nuevo.all { it.isDigit() }) texto = nuevo },
                    label = { Text("Nueva cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { nueva?.let(onConfirm) },
                enabled = nueva != null,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Inv.Primary)
            ) { Text("Guardar", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Inv.TextMuted, fontSize = 15.sp)
            }
        }
    )
}

@Composable
private fun IncidenciaDialog(
    producto: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var texto by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon  = { Icon(Icons.Default.PriorityHigh, null, tint =
            Color(0xFFF57F17)) },
        title = {
            Text("Reportar incidencia", fontWeight = FontWeight.Bold,
                fontSize = 16.sp)
        },
        text = {
            Column {
                Text(
                    producto,
                    color = Inv.TextMuted, fontSize = 12.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Describe la incidencia…") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Inv.Primary,
                        cursorColor        = Inv.Primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(texto.trim()) },
                enabled = texto.isNotBlank()
            ) { Text("Enviar", color = Inv.Primary, fontWeight =
                FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color =
                Inv.TextMuted) }
        }
    )
}
