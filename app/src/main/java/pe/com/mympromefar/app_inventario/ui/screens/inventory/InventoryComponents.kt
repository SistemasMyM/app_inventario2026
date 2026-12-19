package pe.com.mympromefar.app_inventario.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------- Barra de progreso ---------- */
@Composable
fun ProgressTrack(value: Float, color: Color, track: Color, height: Dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(value.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(color)
        )
    }
}

/* ---------- Chip de estado ---------- */
@Composable
fun EstadoChip(estado: EstadoTarea, small: Boolean = false) {
    val s = estadoStyle(estado)
    val icon = when (estado) {
        EstadoTarea.PENDIENTE       -> Icons.Default.Schedule
        EstadoTarea.EN_PROGRESO     -> Icons.Default.PlayArrow
        EstadoTarea.COMPLETADO      -> Icons.Default.Check
        EstadoTarea.CON_DIFERENCIAS -> Icons.Default.WarningAmber
    }
    Surface(shape = RoundedCornerShape(999.dp), color = s.bg) {
        Row(
            Modifier.padding(horizontal = if (small) 8.dp else 10.dp, vertical = if (small) 3.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = s.fg, modifier = Modifier.size(if (small) 11.dp else 12.dp))
            Spacer(Modifier.width(5.dp))
            Text(estado.label, color = s.fg, fontSize = if (small) 10.5.sp else 11.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/* ---------- Helpers visuales ---------- */
@Composable
fun MetaText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Inv.TextMuted, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = Inv.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Dot() = Box(Modifier.size(3.dp).clip(RoundedCornerShape(50)).background(Color(0xFFCBD5D1)))

@Composable
fun FlowRowMeta(items: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { txt ->
            Surface(shape = RoundedCornerShape(7.dp), color = Color(0xFFF1F5F4)) {
                Text(
                    txt, color = Inv.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun StepBtn(icon: ImageVector, primary: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(9.dp),
        color = if (primary) Inv.Primary else Color.White,
        shadowElevation = if (primary) 0.dp else 1.dp
    ) {
        Icon(icon, null, tint = if (primary) Color.White else Inv.Primary, modifier = Modifier.padding(10.dp).size(17.dp))
    }
}

@Composable
fun BasicCantInput(value: Int?, color: Color, onChange: (Int?) -> Unit) {
    BasicTextField(
        value = value?.toString() ?: "",
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }
            onChange(if (digits.isEmpty()) null else digits.toInt())
        },
        textStyle = TextStyle(color = color, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        decorationBox = { inner ->
            Box(Modifier.width(52.dp), contentAlignment = Alignment.Center) {
                if (value == null) Text("0", color = Color(0xFFBCCCC7), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                inner()
            }
        }
    )
}

@Composable
fun Badge2(fg: Color, bg: Color, text: String, icon: ImageVector) {
    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(4.dp))
            Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
