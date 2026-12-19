package pe.com.mympromefar.app_inventario.DTO

class Mensaje {
    @JvmField
    var bmensaje: Boolean = false
    @JvmField
    var nsaldo: String = "0"
    @JvmField
    var cmensaje: String = ""

    fun isBmensaje(): Boolean = bmensaje
    fun setBmensaje(value: Boolean) {
        bmensaje = value
    }
}
