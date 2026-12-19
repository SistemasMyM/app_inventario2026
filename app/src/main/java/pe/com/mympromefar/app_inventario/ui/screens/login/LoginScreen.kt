package pe.com.mympromefar.app_inventario.ui.screens.login

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.com.mympromefar.app_inventario.BuildConfig
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import pe.com.mympromefar.app_inventario.parsers.ParseContent
import pe.com.mympromefar.app_inventario.ui.screens.login.contract.LoginEffect
import pe.com.mympromefar.app_inventario.ui.screens.login.contract.LoginUiEvent
import pe.com.mympromefar.app_inventario.ui.screens.login.viewmodel.LoginViewModel
import pe.com.mympromefar.app_inventario.ui.screens.login.viewmodel.LoginViewModelFactory

private val MyMPrimary     = Color(0xFF00786A)
private val MyMPrimaryDark = Color(0xFF003D33)
private val MyMNavbar2     = Color(0xFF00AF96)
private val MyMBorder      = Color(0xFFCDE6E0)
private val MyMSurface     = Color(0xFFFFFFFF)
private val MyMBg          = Color(0xFFF8F9FA)
private val MyMTextMuted   = Color(0xFF5F6368)
private val MyMTextDark    = Color(0xFF000000)

private val HeroEllipseShape: Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.934f)
            quadraticBezierTo(w / 2f, h * 1.066f, 0f, h * 0.934f)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun LoginScreen(
    activity: Activity,
    onNavigateHome: () -> Unit,
    onNavigateProgramaciones: () -> Unit,
    onNavigateToSelector: () -> Unit = {},
    onNavigateToRecepcion: () -> Unit = {},
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(
            activity = activity,
            dbHelper = DbHelper(activity),
            parseContent = ParseContent(activity)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var usuarioTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onNavigateHome()
                LoginEffect.NavigateToProgramaciones -> onNavigateProgramaciones()
                LoginEffect.NavigateToSelector -> onNavigateToSelector()
                LoginEffect.NavigateToRecepcion -> onNavigateToRecepcion()
                is LoginEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    viewModel.handleEvent(LoginUiEvent.ErrorShown)
                }
            }
        }
    }

    Scaffold(containerColor = MyMBg) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
            ) {
                // ── Hero ─────────────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(HeroEllipseShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MyMPrimary, MyMPrimaryDark),
                                start = Offset(0f, 0f),
                                end = Offset(800f, 1200f),
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .offset(x = (-40).dp, y = (-40).dp)
                            .clip(RoundedCornerShape(80.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .align(Alignment.TopEnd)
                    )
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .offset(x = (-60).dp, y = 40.dp)
                            .clip(RoundedCornerShape(90.dp))
                            .background(MyMNavbar2.copy(alpha = 0.18f))
                            .align(Alignment.BottomStart)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 40.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warehouse,
                                contentDescription = "Inventario M&M",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Inventario M&M",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Gestión de almacén farmacéutico",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.3.sp,
                        )
                    }
                }

                // ── Card formulario ───────────────────────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .offset(y = (-30).dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = MyMPrimaryDark.copy(alpha = 0.2f),
                            spotColor = MyMPrimaryDark.copy(alpha = 0.2f),
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MyMSurface),
                    elevation = CardDefaults.cardElevation(0.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                    ) {
                        Text(
                            text = "Iniciar sesión",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyMPrimaryDark,
                        )

                        Spacer(Modifier.height(18.dp))

                        // ── Campo usuario ─────────────────────────────────────
                        val showUsuarioError = usuarioTouched && uiState.usuarioError != null
                        OutlinedTextField(
                            value = uiState.usuario,
                            onValueChange = {
                                usuarioTouched = true
                                viewModel.handleEvent(LoginUiEvent.UsuarioChanged(it))
                            },
                            label = { Text("Usuario") },
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MyMPrimary)
                            },
                            singleLine = true,
                            isError = showUsuarioError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MyMTextDark,
                                unfocusedTextColor = MyMTextDark,
                                errorTextColor = MyMTextDark,
                                focusedBorderColor = MyMPrimary,
                                unfocusedBorderColor = MyMBorder,
                                focusedLabelColor = MyMPrimary,
                                unfocusedLabelColor = MyMTextMuted,
                                cursorColor = MyMPrimary,
                            ),
                        )
                        Text(
                            text = if (showUsuarioError) uiState.usuarioError!! else "Mínimo 3, máximo 20 caracteres",
                            color = if (showUsuarioError) MaterialTheme.colorScheme.error else MyMTextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                        )

                        Spacer(Modifier.height(14.dp))

                        // ── Campo contraseña ──────────────────────────────────
                        val showPasswordError = passwordTouched && uiState.passwordError != null
                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = {
                                passwordTouched = true
                                viewModel.handleEvent(LoginUiEvent.PasswordChanged(it))
                            },
                            label = { Text("Contraseña") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = MyMPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { viewModel.handleEvent(LoginUiEvent.TogglePasswordVisibility) }) {
                                    Icon(
                                        imageVector = if (uiState.isPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (uiState.isPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                        tint = MyMTextMuted,
                                    )
                                }
                            },
                            singleLine = true,
                            isError = showPasswordError,
                            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    usuarioTouched = true
                                    passwordTouched = true
                                    keyboardController?.hide()
                                    viewModel.handleEvent(LoginUiEvent.LoginClicked)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MyMTextDark,
                                unfocusedTextColor = MyMTextDark,
                                errorTextColor = MyMTextDark,
                                focusedBorderColor = MyMPrimary,
                                unfocusedBorderColor = MyMBorder,
                                focusedLabelColor = MyMPrimary,
                                unfocusedLabelColor = MyMTextMuted,
                                cursorColor = MyMPrimary,
                            ),
                        )
                        Text(
                            text = if (showPasswordError) uiState.passwordError!! else "Mínimo 3, máximo 10 caracteres",
                            color = if (showPasswordError) MaterialTheme.colorScheme.error else MyMTextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                        )

                        Spacer(Modifier.height(6.dp))

                        // ── Mantener sesión ───────────────────────────────────
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.handleEvent(LoginUiEvent.KeepSessionChanged(!uiState.keepSession)) }
                        ) {
                            Checkbox(
                                checked = uiState.keepSession,
                                onCheckedChange = { viewModel.handleEvent(LoginUiEvent.KeepSessionChanged(it)) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MyMPrimary,
                                    uncheckedColor = MyMTextMuted,
                                ),
                            )
                            Text(
                                text = "Mantener sesión",
                                fontSize = 13.sp,
                                color = MyMTextMuted,
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // ── Botón ingresar ────────────────────────────────────
                        Button(
                            onClick = {
                                usuarioTouched = true
                                passwordTouched = true
                                keyboardController?.hide()
                                viewModel.handleEvent(LoginUiEvent.LoginClicked)
                            },
                            enabled = !uiState.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .shadow(
                                    elevation = 6.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    ambientColor = MyMPrimary,
                                    spotColor = MyMPrimary,
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MyMPrimary,
                                disabledContainerColor = MyMPrimary.copy(alpha = 0.5f),
                            ),
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    "Ingresar",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(48.dp))
            }

            Text(
                text = "Versión: ${BuildConfig.VERSION_NAME}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MyMTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    }
}
