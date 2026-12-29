package pe.com.mympromefar.app_inventario.ui.screens.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A-A01R01N01P01 → tipo, área, rack, nivel y posición
private val FORMATO_UBICACION = Regex("^([AM])-A(.+)R(.+)N(\\d+)P(\\d+)$")

/** false si la ubicación no tiene el formato conocido (no habría qué explicar). */
fun tieneLeyenda(ubicacion: String): Boolean = FORMATO_UBICACION.matches(ubicacion.trim())

/** Explica, parte por parte, cómo leer una ubicación. */
@Composable
fun LeyendaUbicacionDialog(ubicacion: String, nombreArea: String, onCerrar: () -> Unit) {
    val partes = FORMATO_UBICACION.find(ubicacion.trim())?.groupValues ?: return

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = Color.White,
        title = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Cómo leer la ubicación", color = Inv.TextMuted, fontSize = 14.sp)
                Text(
                    ubicacion.trim(),
                    color = Inv.PrimaryDark,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilaLeyenda(partes[1], "Tipo", if (partes[1] == "A") "Anaquel" else "Master")
                FilaLeyenda("A${partes[2]}", "Área", nombreArea.trim())
                FilaLeyenda("R${partes[3]}", "Rack", "Rack número ${partes[3]}")
                FilaLeyenda("N${partes[4]}", "Nivel", "Nivel ${partes[4].toInt()} del rack")
                FilaLeyenda("P${partes[5]}", "Posición", "Posición ${partes[5].toInt()} del nivel")
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text("Entendido", color = Inv.Primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FilaLeyenda(codigo: String, nombre: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = Inv.Accent, shape = RoundedCornerShape(8.dp)) {
            Text(
                codigo,
                color = Inv.PrimaryDark,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp).padding(vertical = 8.dp)
            )
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(nombre, color = Inv.TextStrong, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(detalle, color = Inv.TextMuted, fontSize = 13.sp)
        }
    }
}
