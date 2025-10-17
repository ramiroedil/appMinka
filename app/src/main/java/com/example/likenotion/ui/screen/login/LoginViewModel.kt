package com.example.likenotion.ui.screen.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.likenotion.data.repositories.UserRepository
import com.example.likenotion.ui.components.dialogs.DialogConfigs
import com.example.likenotion.ui.model.LoginUIState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    private var clearErrorJob: Job? = null

    fun onUsernameChange(newUsername: String) {
        if (_uiState.value.username != newUsername) {
            _uiState.value = _uiState.value.copy(
                username = newUsername,
                errorMessage = null,
                showDialog = false,
                dialogConfig = null
            )
        }
    }

    fun onPasswordChange(newPassword: String) {
        if (_uiState.value.password != newPassword) {
            _uiState.value = _uiState.value.copy(
                password = newPassword,
                errorMessage = null,
                showDialog = false,
                dialogConfig = null
            )
        }
    }

    fun loginTest(){
        _uiState.value = _uiState.value.copy(
            loginSuccess = true,
            isLoading = false,
            errorMessage = null
        )
    }

    fun login() {
        clearErrorJob?.cancel()

        val currentState = _uiState.value
        val username = currentState.username.trim()
        val password = currentState.password.trim()

        if (username.isEmpty() || password.isEmpty()) {
            showErrorDialog("Ingrese usuario y contraseña")
            return
        }

        if (currentState.isLoading) return

        _uiState.value = currentState.copy(
            isLoading = true,
            errorMessage = null,
            showDialog = false,
            dialogConfig = null
        )

        viewModelScope.launch {
            try {
                val result = userRepository.login(username, password)
                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            loginSuccess = true,
                            isLoading = false,
                            errorMessage = null
                        )
                    },
                    onFailure = { exception ->
                        Log.e("LoginViewModel", "Error al iniciar sesión", exception)
                        val errorMessage = when {
                            exception.message?.contains("404") == true -> "Credenciales inválidas"
                            exception.message?.contains("timeout") == true -> "Tiempo de espera agotado"
                            exception.message?.contains("network") == true -> "Sin conexión"
                            else -> exception.message ?: "Error interno"
                        }

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            loginSuccess = false
                        )

                        showErrorDialog(errorMessage)
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loginSuccess = false
                )
                showErrorDialog("Error interno")
            }
        }
    }

    private fun showErrorDialog(message: String) {
        val config = when (message) {
            "Credenciales inválidas" -> DialogConfigs.credentialsWrongDialog { hideDialog() }
            "Tiempo de espera agotado" -> DialogConfigs.timeoutDialog { hideDialog() }
            "Sin conexión" -> DialogConfigs.noConnectionDialog { hideDialog() }
            "Error interno" -> DialogConfigs.internalErrorDialog { hideDialog() }
            else -> DialogConfigs.genericErrorDialog(message) { hideDialog() }
        }

        _uiState.value = _uiState.value.copy(
            showDialog = true,
            dialogConfig = config
        )
    }

    fun hideDialog() {
        _uiState.value = _uiState.value.copy(
            showDialog = false,
            dialogConfig = null
        )
    }

    fun clearError() {
        clearErrorJob?.cancel()
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            showDialog = false,
            dialogConfig = null
        )
    }

    override fun onCleared() {
        super.onCleared()
        clearErrorJob?.cancel()
    }
}
