package com.example.likenotion.ui.screen.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.likenotion.ui.theme.Transparent

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(Transparent),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}