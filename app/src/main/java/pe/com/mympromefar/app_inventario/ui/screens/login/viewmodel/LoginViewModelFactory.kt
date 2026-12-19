package pe.com.mympromefar.app_inventario.ui.screens.login.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import pe.com.mympromefar.app_inventario.parsers.ParseContent

class LoginViewModelFactory(
    private val activity: Activity,
    private val dbHelper: DbHelper,
    private val parseContent: ParseContent
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(
                context = activity,
                dbHelper = dbHelper,
                parseContent = parseContent
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
