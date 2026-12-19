package pe.com.mympromefar.app_inventario.DTO

class Parametro {
    @JvmField
    var id: Int? = null
    @JvmField
    var idsesion: Int? = null
    @JvmField
    var form: String? = null
    @JvmField
    var alias: String? = null
    @JvmField
    var cvalue: String? = null
    @JvmField
    var nvalue: Int? = null
    @JvmField
    var dvalue: Float? = null
    @JvmField
    var bactivo: Boolean? = null

    override fun toString(): String {
        return "$id:$cvalue: n$nvalue:$bactivo: alias$alias"
    }
}
