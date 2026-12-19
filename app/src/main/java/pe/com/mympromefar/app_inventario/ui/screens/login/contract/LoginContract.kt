package pe.com.mympromefar.app_inventario.ui.screens.login.contract

import java.util.logging.LoggingPermission

data class LoginUiState(
    val id: Int = 0,
    val usuario: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val keepSession: Boolean = false,
    val isUsuarioValid: Boolean = true,
    val isPasswordValid: Boolean = true,
    val usuarioError: String? = null,
    val passwordError: String? = null,
    val isSessionActive: Boolean = false,
    val isPasswordVisible: Boolean = false
)

sealed class LoginUiEvent {
    data class UsuarioChanged(val usuario: String) : LoginUiEvent()
    data class PasswordChanged(val password: String) : LoginUiEvent()
    data class KeepSessionChanged(val checked: Boolean) : LoginUiEvent()
    object LoginClicked : LoginUiEvent()
    object ErrorShown : LoginUiEvent()
    object CheckExistingSession : LoginUiEvent()
    object TogglePasswordVisibility : LoginUiEvent()
}

sealed class LoginEffect {
    object NavigateToHome : LoginEffect()
    object NavigateToProgramaciones : LoginEffect()
    object NavigateToSelector : LoginEffect()

    object NavigateToRecepcion : LoginEffect()
    data class ShowError(val message: String) : LoginEffect()
}
