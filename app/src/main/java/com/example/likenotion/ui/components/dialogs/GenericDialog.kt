package com.example.likenotion.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.likenotion.ui.model.DialogConfig
import com.example.likenotion.ui.model.DialogType
import com.example.likenotion.ui.theme.Blue
import com.example.likenotion.ui.theme.Green
import com.example.likenotion.ui.theme.White

@Composable
fun GenericDialog(
    config: DialogConfig,
    onDismiss: () -> Unit
) {
    val (icon, iconColor, buttonColor) = when (config.type) {
        DialogType.SUCCESS -> Triple(Icons.Default.CheckCircle, Green, Green)
        DialogType.ERROR -> Triple(Icons.Default.Error, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.error)
        DialogType.WARNING -> Triple(Icons.Default.Warning, Color(0xFFFF9800), Color(0xFFFF9800))
        DialogType.INFO -> Triple(Icons.Default.Info, Blue, Blue)
        DialogType.NO_CONNECTION -> Triple(Icons.Default.NetworkCheck, MaterialTheme.colorScheme.onBackground, MaterialTheme.colorScheme.error)
        DialogType.TIMEOUT -> Triple(Icons.Default.TimerOff, MaterialTheme.colorScheme.onBackground, MaterialTheme.colorScheme.error)
    }

    AlertDialog(
        onDismissRequest = (if (config.dismissOnClickOutside) onDismiss else {}) as () -> Unit,
        icon = {
            Icon(
                modifier = Modifier.size(30.dp),
                imageVector = icon,
                contentDescription = config.title,
                tint = iconColor
            )
        },
        title = {
            Text(
                text = config.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                fontSize = if (config.type == DialogType.SUCCESS) 25.sp else 20.sp,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = config.message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    config.onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = White
                )
            ) {
                Text(
                    text = config.confirmText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        },
        dismissButton = config.cancelText?.let { cancelText ->
            {
                TextButton(
                    onClick = {
                        config.onCancel?.invoke()
                        onDismiss()
                    }
                ) {
                    Text(
                        text = cancelText,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface
    )
}
