package pe.com.mympromefar.app_inventario.parsers

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import pe.com.mympromefar.app_inventario.DTO.ResumenActividadInventario

object ParseResumenInventario {
    private val gson = Gson()
    private val listType = object : TypeToken<List<ResumenActividadInventario>>() {}.type

    fun listFromJSON(json: String): List<ResumenActividadInventario> =
        gson.fromJson(json, listType) ?: emptyList()
}