package pe.com.mympromefar.app_inventario.DTO

data class DetalleInventarioItem(
    val iddetalle: Int,
    val idmovimiento: Int,
    val idproducto: String,
    val cnomproducto: String,
    val ccodigobarra: String,
    val idrack: Int,
    val cnomrack: String,
    val ccodigorack: String,
    val nnivel: Int,
    val nposicion: Int,
    val idubicacion: Int,
    val cubicacion: String,
    val idlote: Int,
    val clote: String,
    val cfecven: String,
    val ncantidad: Int,
    val noriginal: Int,
    val brevisado: Boolean,
    val bdiferencia: Boolean,
    val nfila: Int,
    val idarea: Int,
    val cnomarea: String,
    val ncontado: Int = 0,
    // Gson instancia el DTO sin pasar por el constructor, así que los valores por
    // defecto de Kotlin NO se aplican: un campo que el servicio manda como null
    // (o que no manda) queda en null aunque esté declarado no-nulo. creporte solo
    // trae dato cuando hay incidencia, por eso va como nullable.
    val creporte: String? = null,
    // Código de la etiqueta de la ubicación (ej. "0212501").
    // Nullable: un servidor sin actualizar no lo manda.
    val ccodigoubicacion: String? = null,
    // true = producto de soluciones: solo se pide el código del producto
    val bsolucion: Boolean = false
)