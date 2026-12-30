package pe.com.mympromefar.app_inventario.ui.screens.inventory.viewmodel
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import pe.com.mympromefar.app_inventario.DAO.SesionDAO
import pe.com.mympromefar.app_inventario.DTO.DetalleInventarioItem
import pe.com.mympromefar.app_inventario.DTO.ResumenActividadInventario
import pe.com.mympromefar.app_inventario.DTO.Sesion
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import pe.com.mympromefar.app_inventario.conexion.Ctts
import pe.com.mympromefar.app_inventario.conexion.HttpRequest
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import java.util.concurrent.TimeUnit
import pe.com.mympromefar.app_inventario.parsers.ParseDetalleInventario
import pe.com.mympromefar.app_inventario.parsers.ParseMensaje
import pe.com.mympromefar.app_inventario.parsers.ParseResumenInventario
import java.net.ProtocolException
import android.content.SharedPreferences
import pe.com.mympromefar.app_inventario.registro.Registro

class InventoryViewModel : ViewModel() {
    private var dbHelper: DbHelper? = null
    private var sesion: Sesion? = null
    private var prefs: SharedPreferences? = null
    private val loadMutex= Mutex()
    private val okClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
    private var lastLoadTime = 0L
    private var idActividadPendienteQr: Int? = null
    private val CACHE_TTL_MS = 30_000L

    private val _actividades = MutableStateFlow<List<ResumenActividadInventario>>(emptyList())
    val actividades: StateFlow<List<ResumenActividadInventario>> = _actividades.asStateFlow()

    private val _detalle = MutableStateFlow<List<DetalleInventarioItem>>(emptyList())
    val detalle: StateFlow<List<DetalleInventarioItem>> = _detalle.asStateFlow()

    private val _actividadSeleccionada = MutableStateFlow<ResumenActividadInventario?>(null)
    val actividadSeleccionada: StateFlow<ResumenActividadInventario?> = _actividadSeleccionada.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?> = _errorMsg.asStateFlow()

    private val _cnomusuario = MutableStateFlow("Operario")
    val cnomusuario: StateFlow<String> = _cnomusuario.asStateFlow()
    private val _terminando = MutableStateFlow(false)
    val terminando: StateFlow<Boolean> = _terminando.asStateFlow()

    // ── Estado de la pantalla de detalle ──────────────────────────────────────
    // Vive aquí y no en un remember del composable para que sobreviva a la
    // recreación de la Activity (rotación, ahorro de batería, teclado del
    // escáner…): de lo contrario se perdían las cantidades tecleadas.

    private val _fisicos = MutableStateFlow<Map<Int, String>>(emptyMap())   // iddetalle -> cantidad tecleada
    val fisicos: StateFlow<Map<Int, String>> = _fisicos.asStateFlow()

    private val _nivelesColapsados = MutableStateFlow<Set<Int>>(emptySet())
    val nivelesColapsados: StateFlow<Set<Int>> = _nivelesColapsados.asStateFlow()

    private val _observacion = MutableStateFlow("")
    val observacion: StateFlow<String> = _observacion.asStateFlow()

    /** Inicializa las cantidades de los ítems que aún no tienen valor tecleado. */
    fun sincronizarFisicos(items: List<DetalleInventarioItem>) {
        val actual = _fisicos.value
        val nuevos = items
            .filter { it.iddetalle !in actual }
            .associate { it.iddetalle to if (it.brevisado) it.ncantidad.toString() else "0" }
        if (nuevos.isNotEmpty()) _fisicos.value = actual + nuevos
    }

    fun setFisico(iddetalle: Int, valor: String) {
        _fisicos.value = _fisicos.value + (iddetalle to valor)
    }

    fun toggleNivel(nivel: Int) {
        val actual = _nivelesColapsados.value
        _nivelesColapsados.value = if (nivel in actual) actual - nivel else actual + nivel
    }

    fun setObservacion(texto: String) { _observacion.value = texto }

    // Ítems cuya ubicación y producto ya se escanearon (o tienen incidencia)
    private val _validados = MutableStateFlow<Set<Int>>(emptySet())
    val validados: StateFlow<Set<Int>> = _validados.asStateFlow()
    private fun claveValidados(idactividad: Int) =
        "validados_${sesion?.idusuario}_$idactividad"
    fun marcarValidado(iddetalle: Int) {
        Registro.info("Detalle $iddetalle VALIDADO")
        _validados.value = _validados.value + iddetalle
        val actividad = _actividadSeleccionada.value ?: return
        prefs?.edit()
            ?.putStringSet(
                claveValidados(actividad.idactividad),
                _validados.value.map { it.toString() }.toSet()
            )
            ?.apply()
    }

    private fun leerValidados(idactividad: Int): Set<Int> =
        prefs?.getStringSet(claveValidados(idactividad), null)
            .orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    private fun borrarValidados(idactividad: Int) {
        prefs?.edit()?.remove(claveValidados(idactividad))?.apply()
    }

    private fun limpiarEstadoDetalle() {
        _detalle.value = emptyList()
        _savingItems.value = emptySet()
        _savedItems.value = emptySet()
        _fisicos.value = emptyMap()
        _nivelesColapsados.value = emptySet()
        _observacion.value = ""
        _validados.value = emptySet()
    }

    fun init(context: Context) {
        if (dbHelper == null) dbHelper = DbHelper(context.applicationContext)
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences("inventario", Context.MODE_PRIVATE)
        }
        if (sesion == null) {
            sesion = SesionDAO.SesionByActivaAllColumns(dbHelper!!.readableDatabase)
            _cnomusuario.value = sesion?.cnomusuario?.takeIf { it.isNotBlank() } ?: "Operario"
        }
    }

    fun cargarActividades(forceRefresh: Boolean = false) {
        val s = sesion ?: return
        if (!forceRefresh
            && _actividades.value.isNotEmpty()
            && System.currentTimeMillis() - lastLoadTime < CACHE_TTL_MS
        ) return
        if (!loadMutex.tryLock()) return
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMsg.value = null
                val result = withContext(Dispatchers.IO) {
                    retryOnStaleConnection {
                        val params = hashMapOf("IDUSUARIO" to (s.idusuario ?: 0).toString())
                        val resp = HttpRequest(Ctts.Serv.LISTADO_INVENTARIO_POR_USUARIO)
                            .prepare(HttpRequest.Method.POST)
                            .withData(params)
                            .sendAndReadString()
                        ParseResumenInventario.listFromJSON(resp)
                    }
                }
                _actividades.value = result
                if (result.isEmpty()) _errorMsg.value = "No hay actividades de inventario."
                else lastLoadTime = System.currentTimeMillis()
            } catch (e: Exception) {
                idActividadPendienteQr = null
                _errorMsg.value = "Error de conexión: ${e.message}"
            } finally {
                _isLoading.value = false
                loadMutex.unlock()
            }
            abrirPendienteQr()
        }
    }

    fun abrirActividadPorQr(idactividad: Int) {
        idActividadPendienteQr = idactividad
        cargarActividades(forceRefresh = true)
    }
    private fun abrirPendienteQr() {
        val id = idActividadPendienteQr ?: return
        idActividadPendienteQr = null
        val actividad = _actividades.value.find { it.idactividad == id }
        if (actividad != null) seleccionarActividad(actividad)
        else _errorMsg.value = "La actividad $id no está asignada a tu usuario."
    }
    fun seleccionarActividad(actividad: ResumenActividadInventario) {
        _actividadSeleccionada.value = actividad
        limpiarEstadoDetalle()
        _validados.value = leerValidados(actividad.idactividad)
        cargarDetalle(actividad.idactividad)
    }

    private val _savingItems = MutableStateFlow<Set<Int>>(emptySet())   // iddetalle
    val savingItems: StateFlow<Set<Int>> = _savingItems.asStateFlow()

    private val _savedItems = MutableStateFlow<Set<Int>>(emptySet())    // iddetalle
    val savedItems: StateFlow<Set<Int>> = _savedItems.asStateFlow()

    fun limpiarSeleccion() {
        _actividadSeleccionada.value = null
        limpiarEstadoDetalle()
    }

    private fun cargarDetalle(idactividad: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMsg.value = null
                val result = withContext(Dispatchers.IO) {
                    val body = FormBody.Builder()
                        .add("IDACTIVIDAD", idactividad.toString())
                        .build()
                    val request = Request.Builder()
                        .url(Ctts.Serv.DETALLE_INVENTARIO_POR_ACTIVIDAD)
                        .post(body)
                        .build()
                    val json = okClient.newCall(request).execute().use { it.body?.string() ?: "[]" }
                    ParseDetalleInventario.listFromJSON(json)
                }
                _detalle.value = result
                if (result.isEmpty()) _errorMsg.value = "Sin ítems en esta actividad."
            } catch (e: Exception) {
                _errorMsg.value = "Error al cargar detalle: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun guardarItemInventario(
        iddetalle: Int,
        idlote: String,
        ncontado: Int
    ) {
        val s = sesion ?: return
        viewModelScope.launch {
            _savingItems.value = _savingItems.value + iddetalle

            try {
                val resp = withContext(Dispatchers.IO) {
                    retryOnStaleConnection {
                        val params = hashMapOf(
                            "IDDETALLE" to iddetalle.toString(),
                            "BREVISADO" to true.toString(),
                            "NCANTIDAD" to ncontado.toString(),
                            "IDLOTE"    to idlote,
                            "IDUSUARIO" to (s.idusuario ?: 0).toString()
                        )

                        HttpRequest(
                            Ctts.Serv.REGISTRAR_DETALLE_ACTIVIDAD_BY_IDDETALLE_BREVISADO_NCANTIDAD_DFECFISICO_IDLOTE
                        )
                            .prepare(HttpRequest.Method.POST)
                            .withData(params)
                            .sendAndReadString()
                    }
                }

                val msg = ParseMensaje.fromJSON(resp)

                if (msg.isBmensaje()) {
                    _savedItems.value = _savedItems.value + iddetalle
                    _fisicos.value = _fisicos.value + (iddetalle to ncontado.toString())
                } else {
                    _errorMsg.value =
                        msg.cmensaje.ifBlank { "Error al guardar ítem." }
                }

            } catch (e: Exception) {
                _errorMsg.value = "Error al guardar: ${e.message}"
                Registro.error("Falló guardar el detalle $iddetalle", e)
            } finally {
                _savingItems.value = _savingItems.value - iddetalle
            }
        }
    }
    fun terminarActividad(
        idactividad: Int,
        observacion: String = "",
        onTerminada: () -> Unit ={}
    ) {
        if (_terminando.value) return
        val s = sesion ?: return
        _terminando.value = true
        viewModelScope.launch {
            try {
                val resp = withContext(Dispatchers.IO) {
                    retryOnStaleConnection {
                        val params = hashMapOf(
                            "IDACTIVIDAD"  to idactividad.toString(),
                            "COBSERVACION" to observacion,
                            "IDUSUARIO"    to (s.idusuario ?: 0).toString()
                        )
                        HttpRequest(Ctts.Serv.REGISTRAR_ACTIVIDAD_BY_IDACTIVIDAD_COBSERVACION_IDUSUARIO)
                            .prepare(HttpRequest.Method.POST)
                            .withData(params)
                            .sendAndReadString()
                    }
                }
                val msg = ParseMensaje.fromJSON(resp)
                if (msg.isBmensaje()) {
                    borrarValidados(idactividad)
                    _errorMsg.value = msg.cmensaje.ifBlank { "Tarea terminada." }
                    onTerminada()   // p. ej. volver atrás
                } else {
                    _errorMsg.value = msg.cmensaje.ifBlank { "No se pudo terminar la tarea." }
                }
            } catch (e: Exception) {
                _errorMsg.value = "Error al terminar: ${e.message}"
            } finally {
                _terminando.value = false
            }
        }
    }

    fun reportarIncidencia(
        iddetalle: Int,
        creporte: String,
        ) {
        val s = sesion ?: return
        viewModelScope.launch {
            _terminando.value = true
            try {
                val resp = withContext(Dispatchers.IO) {
                    retryOnStaleConnection {
                        val params = hashMapOf(
                            "IDDETALLE"  to iddetalle.toString(),
                            "CREPORTE" to creporte,
                        )
                        HttpRequest(Ctts.Serv.REPORTE_DETALLE_INVENTARIO)
                            .prepare(HttpRequest.Method.POST)
                            .withData(params)
                            .sendAndReadString()
                    }
                }
                val msg = ParseMensaje.fromJSON(resp)
                if (msg.isBmensaje()) {
                    _errorMsg.value = msg.cmensaje.ifBlank { "Reporte realizado." }
                } else {
                    _errorMsg.value = msg.cmensaje.ifBlank { "No se pudo realizar reporte" }
                }
            } catch (e: Exception) {
                _errorMsg.value = "Error al terminar: ${e.message}"
            } finally {
                _terminando.value = false
            }
        }
    }

    fun clearError() { _errorMsg.value = null }

    private suspend fun <T> retryOnStaleConnection(maxRetries: Int = 5, block: suspend () -> T): T {
        var lastException: Exception? = null
        for (attempt in 0..maxRetries) {
            try {
                return block()
            } catch (e: ProtocolException) {
                if (e.message?.contains("unexpected end of stream") == true) {
                    lastException = e
                    if (attempt < maxRetries) delay(200)
                } else throw e
            }
        }
        throw lastException!!
    }
}
