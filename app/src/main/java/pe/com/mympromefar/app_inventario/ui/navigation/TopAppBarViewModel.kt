package pe.com.mympromefar.app_inventario.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel

class TopAppBarViewModel : ViewModel() {

    var state by mutableStateOf(
        TopAppBarState(
            title = "",
            navigationIcon = NavigationIcon.Menu,
            actions = emptyList()
        )
    )
        private set

    fun setScreenConfig(
        title: String = "",
        navigationIcon: NavigationIcon = NavigationIcon.Menu,
        actions: List<ActionButton> = emptyList(),
        showMenuButton: Boolean = true,
        backdropColor: Color? = null
    ) {
        state = TopAppBarState(
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
            showMenuButton = showMenuButton,
            backdropColor = backdropColor
        )
    }

    fun resetToDefault() {
        state = TopAppBarState(
            title = "",
            navigationIcon = NavigationIcon.Menu,
            actions = emptyList()
        )
    }
}

data class TopAppBarState(
    val title: String = "",
    val navigationIcon: NavigationIcon = NavigationIcon.Menu,
    val actions: List<ActionButton> = emptyList(),
    val showMenuButton: Boolean = true,
    val backdropColor: Color? = null
)

sealed class NavigationIcon {
    object Menu : NavigationIcon()
    object None : NavigationIcon()
    data class Back(val onBack: () -> Unit) : NavigationIcon()
}

data class ActionButton(
    val icon: ImageVector,
    val contentDescription: String,
    val badgeCount: Int? = null,
    val onClick: () -> Unit
)
