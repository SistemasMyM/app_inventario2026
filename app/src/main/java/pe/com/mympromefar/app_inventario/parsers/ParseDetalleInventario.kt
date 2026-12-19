package pe.com.mympromefar.app_inventario.parsers

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import pe.com.mympromefar.app_inventario.DTO.DetalleInventarioItem

object ParseDetalleInventario {
    private val gson = Gson()
    private val listType = object : TypeToken<List<DetalleInventarioItem>>() {}.type

    fun listFromJSON(json: String): List<DetalleInventarioItem> =
        gson.fromJson(json, listType) ?: emptyList()
}