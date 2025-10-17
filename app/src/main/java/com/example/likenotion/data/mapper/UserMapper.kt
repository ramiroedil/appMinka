package com.example.likenotion.data.mapper

import com.example.likenotion.data.local.entities.UserEntity
import com.example.likenotion.data.remote.dto.response.UserData

fun UserData.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        firstLastName = fLastName,
        secondLastName = sLastName,
        userName = userName,
        hasAccess = hasAccess,
        phone = phone,
    )
}

fun UserEntity.toDto(): UserData {
    return UserData(
        id = id,
        name = name,
        fLastName = firstLastName,
        sLastName = secondLastName,
        userName = userName,
        hasAccess = hasAccess,
        phone = phone,
    )
}
