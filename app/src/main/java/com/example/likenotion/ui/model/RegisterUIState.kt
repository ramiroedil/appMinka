package com.example.likenotion.ui.model

import retrofit2.HttpException


data class RegisterUIState(
    val isLoading: Boolean = false,
    val firstLastName: String = "",
    val secondLastName: String = "",
    val name: String = "",
    val phone: String = "",
    val username: String = "", //or email
    val password: String = "",
    val confirmPassword: String = "",
    val showDialog: Boolean = false,
    val dialogConfig: DialogConfig? = null,
    val isRegistrationSuccessful: Boolean = false,
    val exception: HttpException? = null
)