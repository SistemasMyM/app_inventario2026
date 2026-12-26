package pe.com.mympromefar.app_inventario.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pe.com.mympromefar.app_inventario.DAO.SesionDAO
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import pe.com.mympromefar.app_inventario.ui.screens.login.LoginScreen
import pe.com.mympromefar.app_inventario.ui.theme.AlmacenWMSTheme

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Si ya hay una sesión guardada, entra directo sin mostrar el login
        val sesion = runCatching {
            DbHelper(this).readableDatabase.use { SesionDAO.SesionByActivaAllColumns(it) }
        }.getOrNull()
        if (sesion != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContent {
            AlmacenWMSTheme {
                LoginScreen(
                    activity = this@LoginActivity,
                    onNavigateHome = {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    },
                    onNavigateProgramaciones = {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    },
                    onNavigateToSelector = {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    },
                    onNavigateToRecepcion = {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}