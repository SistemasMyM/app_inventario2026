package pe.com.mympromefar.app_inventario.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import pe.com.mympromefar.app_inventario.ui.navigation.ActionButton
import pe.com.mympromefar.app_inventario.ui.navigation.NavigationIcon
import pe.com.mympromefar.app_inventario.ui.navigation.TopAppBarViewModel

@Composable
fun BaseScreen(
    topAppBarViewModel: TopAppBarViewModel,
    title: String,
    showBackButton: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: List<ActionButton> = emptyList(),
    showMenuButton: Boolean = true,
    headerColor: Color? = null,
    content: @Composable (Modifier) -> Unit
) {
    val navigationIcon = when {
        !showBackButton -> NavigationIcon.None
        onBack != null -> NavigationIcon.Back(onBack)
        else -> NavigationIcon.Menu
    }

    LaunchedEffect(title, showBackButton, actions, onBack, showMenuButton, headerColor) {
        topAppBarViewModel.setScreenConfig(
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
            showMenuButton = showMenuButton,
            backdropColor = headerColor
        )
    }

    val currentTitle by rememberUpdatedState(title)
    val currentNavigationIcon by rememberUpdatedState(navigationIcon)
    val currentActions by rememberUpdatedState(actions)
    val currentShowMenuButton by rememberUpdatedState(showMenuButton)
    val currentHeaderColor by rememberUpdatedState(headerColor)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                topAppBarViewModel.setScreenConfig(
                    title = currentTitle,
                    navigationIcon = currentNavigationIcon,
                    actions = currentActions,
                    showMenuButton = currentShowMenuButton,
                    backdropColor = currentHeaderColor
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            topAppBarViewModel.resetToDefault()
        }
    }

    content(Modifier)
}
