package com.example.likenotion.ui.navigation

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.likenotion.config.AppConfig.POLICY_URL
import com.example.likenotion.data.local.entities.UserEntity
import com.example.likenotion.data.repositories.UserRepository
import com.example.likenotion.ui.components.dialogs.DialogConfigs
import com.example.likenotion.ui.components.dialogs.GenericDialog
import com.example.likenotion.ui.model.MainInitState
import com.example.likenotion.ui.navigation.items.bottom.BottomItem
import com.example.likenotion.ui.navigation.items.bottom.bottomNavigationItems
import com.example.likenotion.ui.navigation.items.drawer.DrawerItem
import com.example.likenotion.ui.screen.home.HomeScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainNavigationScreen(
    userRepository: UserRepository,
    onLogout: () -> Unit,
    onNavigateToParticipants: (Int) -> Unit
) {
    var user by remember { mutableStateOf<UserEntity?>(null) }
    var pendingSyncCount by remember { mutableStateOf(0) }
    var initializationState by remember { mutableStateOf(MainInitState.Loading) }

    LaunchedEffect(Unit) {
        initializationState = MainInitState.Loading
        try {
            val loadedUser = getUser(userRepository)

            user = loadedUser

            initializationState = MainInitState.Ready
        } catch (e: Exception) {
            Log.e("MainNav", "Error en inicialización", e)
            initializationState = MainInitState.Error
            onLogout()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (initializationState) {
            MainInitState.Loading -> {
                //LoadingAppScreen(message = "Preparando aplicación...")
            }

            MainInitState.Error -> {
                //LoadingAppScreen(message = "Verificando conexión...")
            }

            MainInitState.Ready -> {
                MainContent(
                    user = user!!,
                    userRepository = userRepository,
                    onLogout = onLogout,
                    onNavigateToParticipants = onNavigateToParticipants,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(
    user: UserEntity,
    userRepository: UserRepository,
    onLogout: () -> Unit,
    onNavigateToParticipants: (Int) -> Unit,
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            NavigationDrawerContent(
                user = user,
                onItemClick = { route ->
                    scope.launch {
                        drawerState.close()
                    }
                },
                onClose = {
                    scope.launch {
                        drawerState.close()
                    }
                },
                onLogout = {
                    onLogout()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = getScreenTitle(currentDestination?.route),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) {
                                        drawerState.open()
                                    } else {
                                        drawerState.close()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    bottomNavigationItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.badgeCount != null) {
                                            Badge {
                                                Text(text = item.badgeCount.toString())
                                            }
                                        } else if (item.hasNews) {
                                            Badge()
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentDestination?.hierarchy?.any { it.route == item.route } == true) {
                                            item.selectedIcon
                                        } else {
                                            item.unselectedIcon
                                        },
                                        contentDescription = item.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 12.sp
                                )
                            },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            MainNavigation(
                navController = navController,
                modifier = Modifier.padding(paddingValues),
                userRepository = userRepository,
                user = user,
            )
        }
    }
}

@Composable
private fun MainNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    userRepository: UserRepository,
    user: UserEntity,
) {
    val context = LocalContext.current
    var showPolicyDialog by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = BottomItem.Home.route,
        modifier = modifier
    ) {
        composable(
            BottomItem.Home.route,
            enterTransition = NavigationAnimations.fadeIn(),
            exitTransition = NavigationAnimations.fadeOut()
        ) {
            HomeScreen()
        }

        composable(
            BottomItem.Activities.route,
            enterTransition = NavigationAnimations.fadeIn(),
            exitTransition = NavigationAnimations.fadeOut()
        ) {
            //Activities screen
        }

        composable(
            BottomItem.Profile.route,
            enterTransition = NavigationAnimations.fadeIn(),
            exitTransition = NavigationAnimations.fadeOut()
        ) {
            //User Screen
        }

        composable(
            DrawerItem.Help.route,
            enterTransition = NavigationAnimations.fadeIn(),
            exitTransition = NavigationAnimations.fadeOut()
        ) {
            //HelpScreen
        }

        composable(
            DrawerItem.Policy.route,
            enterTransition = NavigationAnimations.fadeIn(),
            exitTransition = NavigationAnimations.fadeOut()
        ) {
            LaunchedEffect(Unit) {
                showPolicyDialog = true
                navController.popBackStack()
            }
            Box {}
        }
    }

    if (showPolicyDialog) {
        GenericDialog(
            config = DialogConfigs.privacyPolitics(
                onConfirm = {
                    val intent = Intent(Intent.ACTION_VIEW, POLICY_URL.toUri())
                    context.startActivity(intent)
                    showPolicyDialog = false
                },
                onCancel = {
                    showPolicyDialog = false
                }
            ),
            onDismiss = { showPolicyDialog = false }
        )
    }
}

private suspend fun getUser(userRepository: UserRepository): UserEntity {
    return withContext(Dispatchers.IO) {
        userRepository.getLoggedUser() ?: throw Exception("Usuario no encontrado")
    }
}
private fun getScreenTitle(route: String?): String {
    return when (route) {
        BottomItem.Home.route -> "Inicio"
        BottomItem.Activities.route -> "Actividades"
        BottomItem.Profile.route -> "Mi Perfil"
        DrawerItem.Help.route -> "Ayuda"
        DrawerItem.Policy.route -> "Política de Privacidad"
        else -> "EDUEVENTOS ADMIN"
    }
}
