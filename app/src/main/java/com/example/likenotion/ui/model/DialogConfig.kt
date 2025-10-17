package com.example.likenotion.ui.model

data class DialogConfig(
    val type: DialogType,
    val title: String,
    val message: String,
    val confirmText: String = "Cerrar",
    val onConfirm: () -> Unit = {},
    val cancelText: String? = null,
    val onCancel: (() -> Unit)? = null,
    val dismissOnClickOutside: Boolean = true
)