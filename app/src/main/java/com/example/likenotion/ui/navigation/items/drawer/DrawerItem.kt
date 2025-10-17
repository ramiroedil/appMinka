package com.example.likenotion.ui.navigation.items.drawer

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.graphics.vector.ImageVector

sealed class DrawerItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val description: String = ""
) {

    data object Help : DrawerItem(
        route = "help",
        title = "Ayuda",
        icon = Icons.AutoMirrored.Filled.Help,
        description = "Centro de ayuda"
    )

    data object Policy : DrawerItem(
        route = "about",
        title = "Política de Privacidad",
        icon = Icons.Default.Info,
        description = "Política de privacidad de la app"
    )
}

val drawerItems = listOf(
    DrawerItem.Help,
    DrawerItem.Policy
)
