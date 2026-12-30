package pe.com.mympromefar.app_inventario.registro

import android.util.Log

/** Mensajes propios de la app. En Logcat: package:mine tag:INVENTARIO */
object Registro {
    private const val TAG = "INVENTARIO"

    fun info(mensaje: String) {
        Log.i(TAG, mensaje)
    }

    fun error(mensaje: String, e: Throwable? = null) {
        Log.e(TAG, mensaje, e)
    }
}