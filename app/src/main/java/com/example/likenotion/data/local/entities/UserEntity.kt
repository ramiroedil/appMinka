package com.example.likenotion.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val firstLastName: String,
    val secondLastName: String,
    val userName: String, //or email
    val phone: String,
    val hasAccess: Boolean,
)