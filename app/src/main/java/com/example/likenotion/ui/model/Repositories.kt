package com.example.likenotion.ui.model

import com.example.likenotion.data.repositories.RegisterRepository
import com.example.likenotion.data.repositories.UserRepository

data class Repositories(
    val userRepository: UserRepository,
    val registerRepository: RegisterRepository
)