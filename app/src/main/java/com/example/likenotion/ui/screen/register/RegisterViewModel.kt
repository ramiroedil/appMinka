package com.example.likenotion.ui.screen.register

import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.likenotion.data.remote.dto.request.UserRegisterRequest
import com.example.likenotion.data.repositories.RegisterRepository
import com.example.likenotion.ui.components.dialogs.DialogConfigs
import com.example.likenotion.ui.model.DialogConfig
import com.example.likenotion.ui.model.RegisterUIState
import com.example.likenotion.utils.isConnected
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response

class RegisterViewModel(private val registerRepository: RegisterRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUIState())
    val uiState: StateFlow<RegisterUIState> = _uiState.asStateFlow()

    fun onFirstLastNameChanged(value: String) {
        _uiState.update { it.copy(firstLastName = value.uppercase()) }
    }

    fun onSecondLastNameChanged(value: String) {
        _uiState.update { it.copy(secondLastName = value.uppercase()) }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value.uppercase()) }
    }

    fun onCellPhoneChanged(value: String) {
        val cleanValue = value.filter { it.isDigit() }
        _uiState.update { it.copy(phone = cleanValue) }
    }

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value) }
    }

    fun register(context: Context) {
        if (!validateFields()) return

        if (!isConnected(context)) {
            showDialog(DialogConfigs.noConnectionDialog(::hideDialog))
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val result = registerRepository.register(createRegisterRequest())

                when (result) {
                    true -> {
                        Log.d("RegisterVM", "Registro exitoso")
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRegistrationSuccessful = true
                            )
                        }
                        showDialog(DialogConfigs.successRegistedDialog {
                            hideDialog()
                        })
                    }

                    false -> {
                        _uiState.update { it.copy(isLoading = false) }
                        val exception = _uiState.value.exception!!
                        handleRegistrationError(exception)
                    }
                }
            } catch (e: HttpException) {
                _uiState.update { it.copy(isLoading = false) }
                handleRegistrationError(e)
            }
        }
    }

    private fun handleRegistrationError(exception: HttpException) {
        when (exception.code()) {
            404 -> showDialog(DialogConfigs.userNoValid(::hideDialog))
            409 -> showDialog(DialogConfigs.alreadyRegisted(::hideDialog))
            500 -> showDialog(DialogConfigs.timeoutDialog(::hideDialog))
            else -> showDialog(
                DialogConfigs.genericErrorDialog(
                    "Error de conexión, por favor intente más tarde",
                    ::hideDialog
                )
            )

        }
    }

    private fun validateFields(): Boolean {
        val state = _uiState.value

        if (state.password != state.confirmPassword) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "Las contraseñas no coinciden",
                    ::hideDialog
                )
            )
            return false
        }

        if (state.password.length < 8) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña debe tener al menos 8 caracteres",
                    ::hideDialog
                )
            )
            return false
        }

        if (state.password.length > 16) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña no puede tener más de 16 caracteres",
                    ::hideDialog
                )
            )
            return false
        }

        if (!state.password.any { it.isDigit() }) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña debe contener al menos un número",
                    ::hideDialog
                )
            )
            return false
        }

        if (!state.password.any { it.isUpperCase() }) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña debe contener al menos una letra mayúscula",
                    ::hideDialog
                )
            )
            return false
        }

        if (!state.password.any { it.isLowerCase() }) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña debe contener al menos una letra minúscula",
                    ::hideDialog
                )
            )
            return false
        }

        if (!state.password.any { !it.isLetterOrDigit() }) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña debe contener al menos un carácter especial",
                    ::hideDialog
                )
            )
            return false
        }

        if (state.password.contains(" ")) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "La contraseña no puede contener espacios",
                    ::hideDialog
                )
            )
            return false
        }

        if (state.firstLastName.trim().isBlank() || state.secondLastName.trim().isBlank() ||
            state.name.trim().isBlank() || state.username.trim().isBlank() ||
            state.phone.trim().isBlank() || state.password.trim().isBlank() ||
            state.confirmPassword.trim().isBlank()
        ) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "Complete todos los campos requeridos",
                    ::hideDialog
                )
            )
            return false
        }

        if (!isValidEmail(state.username)) {
            showDialog(
                DialogConfigs.genericErrorDialog(
                    "Ingrese un correo válido",
                    ::hideDialog
                )
            )
            return false
        }

        return true
    }


    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches() && email.contains("@")
    }

    private fun clearForm() {
        _uiState.update { RegisterUIState() }
    }

    fun onSuccessfulRegistration() {
        clearForm()
    }

    private fun createRegisterRequest(): UserRegisterRequest {
        val state = _uiState.value
        return UserRegisterRequest(
            paterno = state.firstLastName,
            materno = state.secondLastName,
            nombre = state.name,
            telefono = state.phone,
            email = state.username,
            password = state.password
        )
    }
    private fun showDialog(config: DialogConfig) {
        _uiState.update {
            it.copy(
                showDialog = true,
                dialogConfig = config
            )
        }
    }

    fun hideDialog() {
        _uiState.update {
            it.copy(
                showDialog = false,
                dialogConfig = null
            )
        }
    }
}
