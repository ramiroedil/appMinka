package com.example.likenotion.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.likenotion.data.local.DatabaseProvider
import com.example.likenotion.data.repositories.impl.RegisterRepositoryImpl
import com.example.likenotion.data.repositories.impl.UserRepositoryImpl
import com.example.likenotion.ui.model.Repositories
import com.example.likenotion.ui.navigation.AppNavigationScreen
import com.example.likenotion.ui.screen.loading.LoadingScreen
import com.example.likenotion.ui.theme.LikeNotionTheme
import com.example.likenotion.utils.ApiServiceUtil
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //bora lla bd en caso de hacer cambio en esta borrarla o cambiar de version
        //deleteDatabase("like_notion_db")
        setContent {
            LikeNotionTheme {
                var repositories by remember { mutableStateOf<Repositories?>(value = null) }
                var retryCount by remember { mutableStateOf(value = 0) }
                var isInitializing by remember { mutableStateOf(value = true) }

                LaunchedEffect(key1 = retryCount) {
                    if (repositories == null && isInitializing) {
                        try {
                            repositories = initializeDependencies()
                            isInitializing = false
                        } catch (e: Exception) {
                            Log.e("MainActivity", "Error al inicializar (intento ${retryCount + 1}): ${e.message}", e)

                            if (retryCount < 3) {
                                delay(timeMillis = 2000)
                                retryCount++
                            } else {
                                isInitializing = false
                                Log.e("MainActivity", "No se pudo inicializar después de 3 intentos")
                            }
                        }
                    }
                }

                when {
                    repositories != null -> {
                        AppNavigationScreen(
                            userRepository = repositories!!.userRepository,
                            registerRepository = repositories!!.registerRepository
                        )
                    }
                    isInitializing -> {
                        LoadingScreen()
                    }
                    else -> {
                        LoadingScreen()

                        LaunchedEffect(key1 = Unit) {
                            delay(timeMillis = 10000)
                            retryCount = 0
                            isInitializing = true
                        }
                    }
                }
            }
        }
    }
    private suspend fun initializeDependencies(): Repositories {
        return try {
            val database = DatabaseProvider.getDatabase(this@MainActivity.applicationContext)
            val userDao = database.userDao()

            val apiService = ApiServiceUtil.getApiService()

            Repositories(
                userRepository = UserRepositoryImpl(apiService, userDao),
                registerRepository = RegisterRepositoryImpl(apiService)
            )
        } catch (e: Exception) {
            Log.e("MainActivity", "Error al crear repositorios en initializeDependencies", e)
            throw e
        }
    }
}