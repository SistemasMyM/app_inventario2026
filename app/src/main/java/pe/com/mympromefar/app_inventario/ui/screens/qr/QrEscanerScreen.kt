package pe.com.mympromefar.app_inventario.ui.screens.qr

import android.Manifest
import android.content.pm.PackageManager
import android.view.View
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.camera.CenterCropStrategy
import pe.com.mympromefar.app_inventario.ui.navigation.NavigationIcon
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarViewModel


@Composable
fun QrEscanerScreen(
    navController: NavController,
    topAppBarViewModel: TopAppBarViewModel,
    onQrLeido: (idActividad: Int) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        topAppBarViewModel.setScreenConfig(
            title = "ESCANEAR QR",
            navigationIcon = NavigationIcon.Back(onBack = { navController.popBackStack() })
        )
    }

    // Permiso de cámara
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasPermission = it }
    LaunchedEffect(Unit) { if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA) }

    // Evita procesar el mismo QR varias veces
    var procesado by remember { mutableStateOf(false) }

    fun procesar(contenido: String) {
        if (procesado) return
        procesado = true
        val idActividad = contenido.trim().toIntOrNull()
        if (idActividad != null) {
            onQrLeido(idActividad)
        } else {
            Toast.makeText(context, "QR no reconocido: $contenido", Toast.LENGTH_LONG).show()
            procesado = false
        }
    }

    val scannerView = remember {
        DecoratedBarcodeView(context).apply {
            barcodeView.decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
            barcodeView.previewScalingStrategy = CenterCropStrategy() // llena el recuadro sin deformar
            viewFinder.visibility = View.GONE   // ocultamos el visor por defecto
            setStatusText("")                   // sin texto por defecto
            decodeContinuous { result -> result.text?.let { procesar(it) } }
        }
    }

    // Ciclo de vida de la cámara
    DisposableEffect(lifecycleOwner, hasPermission) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (hasPermission) scannerView.resume()
                Lifecycle.Event.ON_PAUSE -> scannerView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (hasPermission) scannerView.resume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            scannerView.pause()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(300.dp)
                .drawBehind { dibujarEsquinas(Color(0xFF1E3FAE)) }
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasPermission) {
                AndroidView(factory = { scannerView }, modifier = Modifier.fillMaxSize())
            } else {
                Text("Se necesita permiso de cámara")
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Coloca el código QR dentro del marco", color = Color.Gray)

        // Aquí puedes reutilizar tu campo "O escribe el código manualmente"
    }
}

private fun DrawScope.dibujarEsquinas(color: Color) {
    val largo = 40.dp.toPx()
    val grosor = 4.dp.toPx()
    val w = size.width
    val h = size.height
    fun l(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(color, Offset(x1, y1), Offset(x2, y2), grosor, StrokeCap.Square)
    // superior izquierda
    l(0f, 0f, largo, 0f); l(0f, 0f, 0f, largo)
    // superior derecha
    l(w, 0f, w - largo, 0f); l(w, 0f, w, largo)
    // inferior izquierda
    l(0f, h, largo, h); l(0f, h, 0f, h - largo)
    // inferior derecha
    l(w, h, w - largo, h); l(w, h, w, h - largo)
}