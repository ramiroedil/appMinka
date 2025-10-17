package com.example.likenotion.ui.model

data class LoginUIState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false,
    val errorMessage: String? = null,
    val showDialog: Boolean = false,
    val dialogConfig: DialogConfig? = null
)
