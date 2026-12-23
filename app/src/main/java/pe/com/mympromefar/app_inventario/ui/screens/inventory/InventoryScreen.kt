package pe.com.mympromefar.app_inventario.ui.screens.inventory

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.com.mympromefar.app_inventario.DTO.ResumenActividadInventario
import pe.com.mympromefar.app_inventario.ui.components.BaseScreen
import pe.com.mympromefar.app_inventario.ui.navigation.ActionButton
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarViewModel
import pe.com.mympromefar.app_inventario.ui.screens.inventory.viewmodel.InventoryViewModel

// ── Dificultad ────────────────────────────────────────────────────────────────

private fun difColor(d: String) = when (d) {
    "FÁCIL" -> Color(0xFF2E7D32)
    "MEDIO" -> Color(0xFFE65100)
    else    -> Color(0xFFC62828)
}

private fun difBg(d: String) = when (d) {
    "FÁCIL" -> Color(0xFFE8F5E9)
    "MEDIO" -> Color(0xFFFFF3E0)
    else    -> Color(0xFFFFEBEE)
}

private data class CnombreInfo(
    val nombre: String,
    val dificultad: String?
)

private fun parseCnombre(cnombre: String): CnombreInfo {
    val match = Regex(
        """\s*\[\s*(FACIL|FÁCIL|MEDIO|DIFICIL|DIFÍCIL)\s*]\s*$""",
        RegexOption.IGNORE_CASE
    ).find(cnombre)
    val dificultad = match?.groupValues?.get(1)?.uppercase()?.let {
        when (it) {
            "FACIL", "FÁCIL" -> "FÁCIL"
            "MEDIO" -> "MEDIO"
            else -> "DIFÍCIL"
        }
    }
    val nombre = cnombre
        .removeSuffix(match?.value.orEmpty())
        .replace('_', ' ')
        .trim()
        .replace(Regex("\\s+"), " ")

    return CnombreInfo(
        nombre = nombre.ifBlank { "?" },
        dificultad = dificultad
    )
}

private fun estadoFromId(id: Int) = when (id) {
    1    -> EstadoTarea.PENDIENTE
    2    -> EstadoTarea.EN_PROGRESO
    3    -> EstadoTarea.COMPLETADO
    else -> EstadoTarea.CON_DIFERENCIAS
}

// ── Filtros ───────────────────────────────────────────────────────────────────

private val FILTROS = listOf("Todas", "Pendientes", "En progreso", "Completadas")

private fun coincide(a: ResumenActividadInventario, f: String) = when (f) {
    "Pendientes"  -> a.idestado == 1
    "En progreso" -> a.idestado == 2
    "Completadas" -> a.idestado >= 3
    else          -> true
}

// ── Pantalla ──────────────────────────────────────────────────────────────────

@Composable
fun InventoryScreen(
    topAppBarViewModel: TopAppBarViewModel,
    inventoryViewModel: InventoryViewModel = viewModel(),
    idActividadQr: Int? = null,
    onIdActividadQrUsado: () -> Unit = {}
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val actividades          by inventoryViewModel.actividades.collectAsState()
    val isLoading            by inventoryViewModel.isLoading.collectAsState()
    val errorMsg             by inventoryViewModel.errorMsg.collectAsState()
    val cnomusuario          by inventoryViewModel.cnomusuario.collectAsState()
    val actividadSeleccionada by inventoryViewModel.actividadSeleccionada.collectAsState()

    // Si hay actividad seleccionada → pantalla de detalle
    if (actividadSeleccionada != null) {
        DetalleInventarioScreen(
            topAppBarViewModel  = topAppBarViewModel,
            inventoryViewModel  = inventoryViewModel,
            actividad           = actividadSeleccionada!!,
            onBack              = { inventoryViewModel.limpiarSeleccion() }
        )
        return
    }

    LaunchedEffect(idActividadQr) {
        val id = idActividadQr ?: return@LaunchedEffect
        inventoryViewModel.init(context)
        inventoryViewModel.abrirActividadPorQr(id)
        onIdActividadQrUsado()
    }

    // — Pantalla de lista ——————————————————————————————————————————————
    LaunchedEffect(Unit) {
        inventoryViewModel.init(context)
        inventoryViewModel.cargarActividades()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) inventoryViewModel.cargarActividades()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    errorMsg?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            inventoryViewModel.clearError()
        }
    }

    BaseScreen(
        topAppBarViewModel = topAppBarViewModel,
        title = "Inventario",
        showBackButton = false,
        actions = listOf(
            ActionButton(
                icon = Icons.Default.Refresh,
                contentDescription = "Recargar",
                onClick = { inventoryViewModel.cargarActividades(forceRefresh = true) }
            )
        )
    ) {
        InventoryListContent(
            actividades      = actividades,
            isLoading        = isLoading,
            cnomusuario      = cnomusuario,
            onAbrirActividad = { inventoryViewModel.seleccionarActividad(it) }
        )
    }
}

// ── Lista ─────────────────────────────────────────────────────────────────────

@Composable
private fun InventoryListContent(
    actividades: List<ResumenActividadInventario>,
    isLoading: Boolean,
    cnomusuario: String,
    onAbrirActividad: (ResumenActividadInventario) -> Unit
) {
    var filtro by remember { mutableStateOf("Todas") }
    val visibles = actividades.filter { coincide(it, filtro) }

    val totalItems     = actividades.sumOf { it.totalItems }
    val revisadosTotal = actividades.sumOf { it.revisados }
    val pctGlobal      = if (totalItems > 0) revisadosTotal.toFloat() / totalItems else 0f

    val iniciales = remember(cnomusuario) {
        cnomusuario.trim().split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercase() }.ifBlank { "OP" }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Inv.BgLight)) {
            /*
            // ── Header ───────────────────────────────────────────────────
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Inv.HeaderTop, Inv.HeaderBot)))
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 20.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        "Mis tareas de hoy",
                        color = Color(0xFFCFE6DF), fontSize = 13.sp, fontWeight = FontWeight.Medium
                    )
                    Text(
                        "$revisadosTotal / $totalItems ítems",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                ProgressTrack(pctGlobal, color = Inv.Mint, track = Color.White.copy(alpha = .18f), height = 9.dp)
            }

            // ── Chips de filtro ──────────────────────────────────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FILTROS.forEach { f ->
                    val on = f == filtro
                    Surface(
                        onClick = { filtro = f },
                        shape = RoundedCornerShape(999.dp),
                        color = if (on) Inv.Primary else Inv.Surface,
                        shadowElevation = if (on) 6.dp else 1.dp
                    ) {
                        Text(
                            f,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (on) Color.White else Inv.TextMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

             */

            // ── Lista de actividades ─────────────────────────────────────
            if (visibles.isEmpty() && !isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory2, null,
                            tint = Inv.TextFaint, modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No hay actividades para mostrar.", color = Inv.TextMuted, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibles, key = { it.idactividad }) { a ->
                        ActividadInventarioCard(a) { onAbrirActividad(a) }
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Inv.Primary)
            }
        }
    }
}

// ── Card de actividad ─────────────────────────────────────────────────────────

@Composable
private fun ActividadInventarioCard(
    a: ResumenActividadInventario,
    onClick: () -> Unit
) {
    val info    = remember(a.cnombre) { parseCnombre(a.cnombre) }
    val estado  = estadoFromId(a.idestado)
    val sEstado = estadoStyle(estado)
    val pct     = if (a.totalItems > 0) a.revisados.toFloat() / a.totalItems else 0f

    Surface(
        onClick  = onClick,
        shape    = RoundedCornerShape(16.dp),
        color    = Inv.Surface,
        border   = BorderStroke(1.dp, Inv.Hairline),
        shadowElevation = 2.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ){
                Text(
                    info.nombre,
                    modifier = Modifier.weight(1f),
                    color = Inv.Primary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(5.dp))

            // Fila 2: almacén, dificultad opcional y estado
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    a.almacen,
                    color = Inv.TextFaint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                info.dificultad?.let { dificultad ->
                    Spacer(Modifier.width(6.dp))
                    val dColor = difColor(dificultad)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = difBg(dificultad)
                    ) {
                        Text(
                            dificultad,
                            color = dColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                EstadoChip(estado, small = true)
            }
            Spacer(Modifier.height(8.dp))

            // Fila 3: fecha y progreso
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.CalendarMonth, null,
                        tint = Inv.TextFaint, modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        a.fecha.takeLast(5),
                        color = Inv.TextFaint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Box(Modifier.weight(1f)) {
                    ProgressTrack(
                        pct,
                        color = sEstado.dot,
                        track = Color(0xFFEAF0EE),
                        height = 6.dp
                    )
                }
                Text(
                    "${a.revisados}/${a.totalItems} ítems",
                    color = sEstado.dot,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
