package pe.com.mympromefar.app_inventario.ui.screens.login.viewmodel

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import pe.com.mympromefar.app_inventario.DAO.SesionDAO
import pe.com.mympromefar.app_inventario.conexion.Ctts
import pe.com.mympromefar.app_inventario.conexion.HttpRequest
import pe.com.mympromefar.app_inventario.localdb.Cntrct
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import pe.com.mympromefar.app_inventario.parsers.ParseContent
import pe.com.mympromefar.app_inventario.ui.screens.login.contract.LoginEffect
import pe.com.mympromefar.app_inventario.ui.screens.login.contract.LoginUiEvent
import pe.com.mympromefar.app_inventario.ui.screens.login.contract.LoginUiState
import pe.com.mympromefar.app_inventario.util.Dia
import pe.com.mympromefar.app_inventario.util.Fechas
import java.util.Date

class LoginViewModel(
    private val context: Context,
    private val dbHelper: DbHelper,
    private val parseContent: ParseContent
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    init {
        handleEvent(LoginUiEvent.CheckExistingSession)
    }

    fun handleEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.UsuarioChanged -> onUsuarioChange(event.usuario)
            is LoginUiEvent.PasswordChanged -> onPasswordChange(event.password)
            is LoginUiEvent.KeepSessionChanged -> onKeepSessionChange(event.checked)
            LoginUiEvent.LoginClicked -> attemptLogin()
            LoginUiEvent.ErrorShown -> clearError()
            LoginUiEvent.CheckExistingSession -> checkExistingSession()
            LoginUiEvent.TogglePasswordVisibility -> togglePasswordVisibility()
        }
    }

    private fun onUsuarioChange(usuario: String) {
        val limited = if (usuario.length > 20) usuario.substring(0, 20) else usuario
        _uiState.update {
            it.copy(
                usuario = limited,
                isUsuarioValid = limited.length in 3..20,
                usuarioError = when {
                    limited.isBlank() -> "El campo usuario es requerido"
                    limited.length < 3 -> "El usuario debe tener mínimo 3 caracteres"
                    else -> null
                }
            )
        }
    }

    private fun onPasswordChange(password: String) {
        val limited = if (password.length > 10) password.substring(0, 10) else password
        _uiState.update {
            it.copy(
                password = limited,
                isPasswordValid = limited.length in 3..10,
                passwordError = when {
                    limited.isBlank() -> "El campo contraseña es requerido"
                    limited.length < 3 -> "La contraseña debe tener mínimo 3 caracteres"
                    else -> null
                }
            )
        }
    }

    private fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun onKeepSessionChange(checked: Boolean) {
        _uiState.update { it.copy(keepSession = checked) }
    }

    private fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun checkExistingSession() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                SesionDAO.SesionesAllColumns(dbHelper.readableDatabase)
            } catch (ex: Exception) {
                try { dbHelper.onDelete(dbHelper.readableDatabase) } catch (e: Exception) { e.printStackTrace() }
            }
            try {
                val nSesiones = SesionDAO.SesionesByActivaAllColumns(dbHelper.readableDatabase)
                Log.d("LoginViewModel", "Sesiones activas: $nSesiones")
                when {
                    nSesiones == 1 -> _effect.emit(LoginEffect.NavigateToHome)
                    nSesiones > 1 -> {
                        SesionDAO.clearSesionesPermanentes(dbHelper.writableDatabase)
                        SesionDAO.clearSesionesTemporales(dbHelper.writableDatabase)
                    }
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Error al verificar sesión", e)
            }
        }
    }

    private fun attemptLogin() {
        val state = _uiState.value

        if (state.usuario.isBlank()) {
            _uiState.update { it.copy(isUsuarioValid = false, usuarioError = "El campo usuario es requerido") }
            return
        }
        if (state.usuario.length < 3) {
            _uiState.update { it.copy(isUsuarioValid = false, usuarioError = "El usuario debe tener mínimo 3 caracteres") }
            return
        }
        if (state.password.isBlank()) {
            _uiState.update { it.copy(isPasswordValid = false, passwordError = "El campo contraseña es requerido") }
            return
        }
        if (state.password.length < 3) {
            _uiState.update { it.copy(isPasswordValid = false, passwordError = "La contraseña debe tener mínimo 3 caracteres") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = doLogin(state.usuario, state.password)
            _uiState.update { it.copy(isLoading = false) }

            if (result.success && parseContent.isSuccess(result.response)) {
                saveSession(result.response, state.usuario)
                _effect.emit(LoginEffect.NavigateToHome)
                // Navegación por tipo de usuario (idtipo) — deshabilitada por ahora
                // val idtipo = try {
                //     org.json.JSONObject(result.response).optInt("idtipo", 0)
                // } catch (e: Exception) {
                //     0
                // }
                // when (idtipo) {
                //     5 -> _effect.emit(LoginEffect.NavigateToProgramaciones)
                //
                //     2, 3, 4, 6 -> _effect.emit(LoginEffect.NavigateToHome)
                //
                //     1 -> _effect.emit(LoginEffect.ShowError("Usuario sin acceso"))
                //
                //     else -> _effect.emit(LoginEffect.ShowError("Tipo de usuario desconocido"))
                // }

            } else {
                val msg = when {
                    !result.success -> "Error de conexión"
                    else -> parseContent.getErrorMessage(result.response)
                        .takeIf { it.isNotBlank() } ?: "Usuario o contraseña incorrectos"
                }
                _effect.emit(LoginEffect.ShowError(msg))
            }
        }
    }

    private suspend fun doLogin(usuario: String, password: String): LoginResult =
        withContext(Dispatchers.IO) {
            val map = HashMap<String, String>().apply {
                put(Ctts.Param.USERNAME, usuario)
                put(Ctts.Param.PASSWORD, password)
            }
            return@withContext try {
                val req = HttpRequest(Ctts.Serv.LOGIN)
                val response = req.prepare(HttpRequest.Method.POST).withData(map).sendAndReadString()
                Log.d("LoginViewModel", "Respuesta: $response")
                LoginResult(success = true, response = response)
            } catch (e: Exception) {
                e.printStackTrace()
                LoginResult(success = false, errorMessage = e.message)
            }
        }

    @SuppressLint("HardwareIds")
    private fun saveSession(response: String, usuarioLogin: String) {
        parseContent.saveInfo(response)
        val idtipo = try {
            JSONObject(response).optInt("idtipo", 0)
        } catch (e: Exception) {
            0
        }
        val actual = Date()
        val dactual = Fechas.toString(actual)
        val db = dbHelper.writableDatabase
        val prefs = parseContent.getPreferenceHelper()

        val values = ContentValues().apply {
            put(Cntrct.Sesion.COL_LOGI, prefs.getName())
            put(Cntrct.Sesion.COL_TIPO, idtipo)
            put(Cntrct.Sesion.COL_UNI,  prefs.getUnidad())
            put(Cntrct.Sesion.COL_ALM,  prefs.getAlmacen())
            put(Cntrct.Sesion.COL_CNL,  prefs.getCanal())
            put(Cntrct.Sesion.COL_ZON,  prefs.getZona())
            put(Cntrct.Sesion.COL_VEN,  prefs.getVendedor())
            put(Cntrct.Sesion.COL_NIGV, prefs.getNigv())
            put(Cntrct.Sesion.COL_USU,  prefs.getUsuario())
            put(Cntrct.Sesion.COL_BEDI, if (prefs.getBedita()) 1 else 0)
            put(Cntrct.Sesion.COL_DEV,  Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID))
            put(Cntrct.Sesion.COL_FINI, dactual)
            if (_uiState.value.keepSession) {
                put(Cntrct.Sesion.COL_FFIN, "")
                put(Cntrct.Sesion.COL_BSES, 1)
                Log.d("LoginViewModel", "Sesión PERMANENTE")
            } else {
                put(Cntrct.Sesion.COL_FFIN, Fechas.toString(Dia.sumarDias(actual, Ctts.Misc.SES_DIAS)))
                put(Cntrct.Sesion.COL_BSES, 0)
                Log.d("LoginViewModel", "Sesión TEMPORAL")
            }
            put(Cntrct.Sesion.COL_CUSR, usuarioLogin)
            put(Cntrct.Sesion.COL_BCAM, 1)
        }
        db.insert(Cntrct.Sesion.TBL_NAME, null, values)
        db.close()
        Log.d("LoginViewModel", "Sesión guardada para: $usuarioLogin")
    }

    data class LoginResult(
        val success: Boolean,
        val response: String = "",
        val errorMessage: String? = null
    )
}
