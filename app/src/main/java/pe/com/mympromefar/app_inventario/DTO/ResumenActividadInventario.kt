package pe.com.mympromefar.app_inventario.DTO

data class ResumenActividadInventario (
    val idactividad: Int,
    val cnombre: String,
    val estado: String,
    val idestado: Int,
    val fecha: String,
    val fechaInicio: String?,
    val almacen: String,
    val totalItems: Int,
    val revisados: Int,
    val progreso: Int
)