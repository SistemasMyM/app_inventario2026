package pe.com.mympromefar.app_inventario.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pe.com.mympromefar.app_inventario.DAO.SesionDAO
import pe.com.mympromefar.app_inventario.DTO.Sesion
import pe.com.mympromefar.app_inventario.localdb.DbHelper
import pe.com.mympromefar.app_inventario.ui.navigation.AppNavHost
import pe.com.mympromefar.app_inventario.ui.navigation.NavigationIcon
import pe.com.mympromefar.app_inventario.ui.navigation.Screen
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarState
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarViewModel
import pe.com.mympromefar.app_inventario.ui.theme.AlmacenWMSTheme
import pe.com.mympromefar.app_inventario.ui.theme.MyMBarContainer
import pe.com.mympromefar.app_inventario.ui.theme.MyMBarContent
import pe.com.mympromefar.app_inventario.ui.theme.MyMBarSolid
import pe.com.mympromefar.app_inventario.ui.theme.MyMDrawerBackground
import pe.com.mympromefar.app_inventario.ui.theme.MyMDrawerHeaderEnd
import pe.com.mympromefar.app_inventario.ui.theme.MyMDrawerHeaderStart
import pe.com.mympromefar.app_inventario.ui.theme.myMColors
import androidx.compose.material.icons.filled.QrCodeScanner

private const val APP_VERSION = "1.0"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sesion = SesionDAO.SesionByActivaAllColumns(DbHelper(this).readableDatabase)
        if (sesion == null) {
            startActivity(
                Intent(this, LoginActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            finish()
            return
        }

        setContent {
            AlmacenWMSTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val topAppBarViewModel: TopAppBarViewModel = viewModel()
                val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

                MainActivityContent(
                    navController = navController,
                    drawerState = drawerState,
                    scope = scope,
                    sesion = sesion,
                    topAppBarViewModel = topAppBarViewModel,
                    currentRoute = currentRoute,
                    onLogout = {
                        DbHelper(this).writableDatabase.use { db ->
                            SesionDAO.clearSesionesPermanentes(db)
                            SesionDAO.clearSesionesTemporales(db)
                        }
                        startActivity(
                            Intent(this, LoginActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun MainActivityContent(
    navController: NavHostController,
    drawerState: DrawerState,
    scope: kotlinx.coroutines.CoroutineScope,
    sesion: Sesion?,
    topAppBarViewModel: TopAppBarViewModel,
    currentRoute: String?,
    onLogout: () -> Unit
) {
    val topBarState = topAppBarViewModel.state

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                sesion = sesion,
                currentRoute = currentRoute,
                onMenuItemClick = { menuId ->
                    scope.launch {
                        drawerState.close()
                        when (menuId) {
                            "inicio" -> navController.navigate(Screen.Inicio.route) {
                                popUpTo(Screen.Inicio.route) { inclusive = false }
                                launchSingleTop = true
                            }
                            "qr_escaner" -> navController.navigate(Screen.QrEscaner.route) {
                                popUpTo(Screen.Inicio.route) { inclusive = false }
                                launchSingleTop = true
                            }
                            "inventario" -> navController.navigate(Screen.Inventario.route) {
                                popUpTo(Screen.Inicio.route) { inclusive = false }
                                launchSingleTop = true
                            }
                            "cerrar_sesion" -> onLogout()
                            "__close__" -> Unit
                        }
                    }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                AppTopBar(
                    topBarState = topBarState,
                    currentRoute = currentRoute,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onBack = { navController.popBackStack() }
                )
            }
        ) { paddingValues ->
            AppNavHost(
                navController = navController,
                topAppBarViewModel = topAppBarViewModel,
                startDestination = Screen.Inicio.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .imePadding()
            )
        }
    }
}

@Composable
private fun BarCircleButton(
    icon: ImageVector,
    contentDescription: String,
    buttonColor: Color,
    elevation: Dp,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = buttonColor,
        shadowElevation = elevation,
        modifier = Modifier.size(44.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MyMBarContent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AppTopBar(
    topBarState: TopAppBarState,
    currentRoute: String?,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
) {
    val showBack = when (topBarState.navigationIcon) {
        is NavigationIcon.None -> false
        is NavigationIcon.Back -> true
        is NavigationIcon.Menu -> currentRoute != Screen.Inicio.route
    }
    val backAction = (topBarState.navigationIcon as? NavigationIcon.Back)?.onBack ?: onBack

    val backdrop by animateColorAsState(
        topBarState.backdropColor ?: MaterialTheme.colorScheme.background,
        label = "backdrop"
    )
    val buttonColor = if (topBarState.backdropColor != null) MyMBarContainer else MyMBarSolid
    val darkBackdrop = backdrop.luminance() < 0.5f

    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkBackdrop
        }
    }

    val barElevation = if (topBarState.backdropColor != null) 0.dp else 4.dp

    Column(modifier = Modifier.background(backdrop)) {
        Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (topBarState.showMenuButton) {
                BarCircleButton(Icons.AutoMirrored.Filled.Sort, "Menú", buttonColor, barElevation, onOpenDrawer)
            }
            if (showBack) {
                BarCircleButton(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", buttonColor, barElevation, backAction)
            }

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (topBarState.title.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = buttonColor,
                        shadowElevation = barElevation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = topBarState.title,
                            color = MyMBarContent,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            if (topBarState.actions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = buttonColor,
                    shadowElevation = barElevation
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        topBarState.actions.forEachIndexed { index, action ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(MyMBarContent.copy(alpha = 0.35f))
                                )
                            }
                            IconButton(onClick = action.onClick) {
                                val n = action.badgeCount ?: 0
                                if (n > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MyMBarContent,
                                                contentColor = MyMBarSolid
                                            ) {
                                                Text(
                                                    if (n > 99) "99+" else n.toString(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = action.icon,
                                            contentDescription = action.contentDescription,
                                            tint = MyMBarContent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = action.contentDescription,
                                        tint = MyMBarContent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DrawerMenuItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val route: String? = null
)

private fun getMenuItems(): List<DrawerMenuItem> = listOf(
    DrawerMenuItem("inicio", "Inicio", Icons.Default.Home, Screen.Inicio.route),
    DrawerMenuItem("inventario", "Inventario", Icons.Default.Warehouse, Screen.Inventario.route),
    // Agrega aquí más opciones a futuro
    DrawerMenuItem("cerrar_sesion", "Cerrar sesión", Icons.Default.Logout)
)

@Composable
private fun DrawerRow(
    item: DrawerMenuItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.myMColors
    val isLogout = item.id == "cerrar_sesion"
    val contentColor = when {
        selected -> Color.White
        isLogout -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val tileColor = when {
        selected -> Color.White.copy(alpha = 0.20f)
        isLogout -> MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
        else -> colors.primary.copy(alpha = 0.12f)
    }
    val iconTint = when {
        selected -> Color.White
        isLogout -> MaterialTheme.colorScheme.error
        else -> colors.primary
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.topBar else Color.Transparent,
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(start = 9.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tileColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DrawerContent(
    sesion: Sesion?,
    currentRoute: String?,
    onMenuItemClick: (String) -> Unit,
) {
    val menuItems = getMenuItems()
    val colors = MaterialTheme.myMColors
    val isDark = colors.background.luminance() < 0.5f

    ModalDrawerSheet(
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = if (isDark) colors.surface else MyMDrawerBackground,
        modifier = Modifier.fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(listOf(MyMDrawerHeaderStart, MyMDrawerHeaderEnd))
                )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "App Inventario",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sesion?.cnomusuario ?: "Usuario",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = sesion?.cnomalmacen ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.70f),
                    fontSize = 11.sp
                )
            }
            IconButton(
                onClick = { onMenuItemClick("__close__") },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .background(Color.White.copy(alpha = 0.18f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cerrar menú",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(menuItems) { item ->
                val selected = item.route != null && item.route == currentRoute
                DrawerRow(item = item, selected = selected, onClick = { onMenuItemClick(item.id) })
            }
        }

        HorizontalDivider(color = colors.divider, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Versión $APP_VERSION",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
