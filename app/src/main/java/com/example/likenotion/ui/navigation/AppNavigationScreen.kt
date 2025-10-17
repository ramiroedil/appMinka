package com.example.likenotion.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.likenotion.data.repositories.RegisterRepository
import com.example.likenotion.data.repositories.UserRepository
import com.example.likenotion.ui.screen.login.LoginScreen
import com.example.likenotion.ui.screen.login.LoginViewModel
import com.example.likenotion.ui.screen.login.LoginViewModelFactory
import com.example.likenotion.ui.screen.register.RegisterScreen
import com.example.likenotion.ui.screen.register.RegisterViewModel
import com.example.likenotion.ui.screen.register.RegisterViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppNavigationScreen(
    userRepository: UserRepository,
    registerRepository: RegisterRepository
) {
    var isLoggedIn by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()

    LaunchedEffect(Unit) {
        isLoggedIn = true
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isLoggedIn == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Surface
        }

        NavHost(
            navController = nav,
            startDestination = if (isLoggedIn == true) "main" else "login"
        ) {
            composable(
                "login",
                enterTransition = NavigationAnimations.slideHorizontal(),
                exitTransition = NavigationAnimations.slideHorizontalExit(),
                popEnterTransition = NavigationAnimations.slideHorizontalPop(),
                popExitTransition = NavigationAnimations.slideHorizontalPopExit()
            ) {
                val viewModel: LoginViewModel = viewModel(factory = remember {
                    LoginViewModelFactory(
                        userRepository
                    )
                })

                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        scope.launch {
                            delay(500)
                            isLoggedIn = true
                            nav.navigate("main") {
                                popUpTo("login") { inclusive = true }
                            }
                            delay(300)
                        }
                    },
                    onRegisterClick = {
                        nav.navigate(route = "register")
                    }
                )
            }

            composable(
                route = "register",
                enterTransition = NavigationAnimations.slideVertical(),
                exitTransition = NavigationAnimations.slideVerticalExit(),
                popEnterTransition = NavigationAnimations.slideHorizontalPop(),
                popExitTransition = NavigationAnimations.slideVerticalExit()
            ) {
                val viewModel: RegisterViewModel = viewModel(
                    factory = remember { RegisterViewModelFactory(registerRepository) }
                )

                RegisterScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        nav.popBackStack()
                    },
                    onRegisterSuccess = {
                        nav.navigate(route = "login") {
                            popUpTo(route = "register") { inclusive = true }
                        }
                    }
                )
            }

            composable(
                "main",
                enterTransition = NavigationAnimations.slideHorizontal(),
                exitTransition = NavigationAnimations.slideHorizontalExit(),
                popEnterTransition = NavigationAnimations.slideHorizontalPop(),
                popExitTransition = NavigationAnimations.slideHorizontalPopExit()
            ) {
                MainNavigationScreen(
                    userRepository = userRepository,
                    onLogout = {
                        scope.launch {
                            userRepository.clearUser()

                            delay(300)

                            isLoggedIn = false
                            nav.navigate("login") {
                                popUpTo("main") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToParticipants = { eventId ->
                        nav.navigate("participants/$eventId")
                    }
                )
            }
        }
    }
}
