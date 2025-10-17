package com.example.likenotion.ui.screen.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.likenotion.R
import com.example.likenotion.ui.components.buttons.GradientButton
import com.example.likenotion.ui.components.dialogs.GenericDialog
import com.example.likenotion.ui.components.inputs.RegisterTextField
import com.example.likenotion.ui.model.RegisterUIState
import com.example.likenotion.ui.theme.Color1
import com.example.likenotion.ui.theme.Color2
import com.example.likenotion.ui.theme.Color3

@OptIn(markerClass = [ExperimentalMaterial3Api::class])
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onBackClick: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val buttonGradient = remember {
        Brush.horizontalGradient(colors = listOf(Color1, Color2, Color3))
    }

    Box(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(insets = WindowInsets.systemBars)
    ) {
        BackgroundImage()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 50.dp)
        ) {
            HeaderSection(onBackClick = onBackClick)

            FormContent(
                uiState = uiState,
                viewModel = viewModel,
                scrollState = scrollState,
                buttonGradient = buttonGradient,
                context = context
            )
        }
    }

    if (uiState.showDialog && uiState.dialogConfig != null) {
        if (uiState.isRegistrationSuccessful) {
            GenericDialog(
                config = uiState.dialogConfig!!,
                onDismiss = onRegisterSuccess,
            )
        } else {
            GenericDialog(
                config = uiState.dialogConfig!!,
                onDismiss = viewModel::hideDialog,
            )
        }
    }
}

@Composable
private fun BackgroundImage() {
    Image(
        painter = painterResource(id = R.drawable.fondo_login),
        contentDescription = null,
        modifier = Modifier.fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background),
        contentScale = ContentScale.FillBounds
    )
}

@Composable
private fun HeaderSection(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .clip(shape = RoundedCornerShape(size = 8.dp))
                .background(color = MaterialTheme.colorScheme.onSurface)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Regresar",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.width(width = 16.dp))

        Text(
            text = "Registro",
            fontSize = 35.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(weight = 1f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.width(width = 56.dp))
    }
}

@Composable
private fun FormContent(
    uiState: RegisterUIState,
    viewModel: RegisterViewModel,
    scrollState: androidx.compose.foundation.ScrollState,
    buttonGradient: Brush,
    context: android.content.Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(size = 10.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 16.dp)
            ) {
                RegisterTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChanged,
                    placeholder = "Nombre",
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Nombre") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.firstLastName,
                    onValueChange = viewModel::onFirstLastNameChanged,
                    placeholder = "Apellido Paterno",
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Apellido Paterno") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.secondLastName,
                    onValueChange = viewModel::onSecondLastNameChanged,
                    placeholder = "Apellido Materno",
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Apellido Materno") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.phone,
                    onValueChange = viewModel::onCellPhoneChanged,
                    placeholder = "Celular",
                    leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = "Teléfono") },
                    keyboardType = KeyboardType.Phone
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.username,
                    onValueChange = viewModel::onUsernameChanged,
                    placeholder = "Correo electrónico",
                    leadingIcon = { Icon(imageVector = Icons.Default.Mail, contentDescription = "Correo") },
                    keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChanged,
                    placeholder = "Contraseña",
                    isPassword = true,
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Contraseña") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RegisterTextField(
                    value = uiState.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChanged,
                    placeholder = "Confirmar Contraseña",
                    isPassword = true,
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Confirmar Contraseña") },
                    imeAction = ImeAction.Done,
                    onDone = { viewModel.register(context) }
                )
            }
        }

        Spacer(modifier = Modifier.height(height = 24.dp))

        ActionSection(
            isLoading = uiState.isLoading,
            buttonGradient = buttonGradient,
            onRegisterClick = { viewModel.register(context) }
        )

        Spacer(modifier = Modifier.height(height = 16.dp))
    }
}


@Composable
private fun ActionSection(
    isLoading: Boolean,
    buttonGradient: Brush,
    onRegisterClick: () -> Unit
) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        GradientButton(
            text = "Registrarse",
            textColor = Color.White,
            onClick = onRegisterClick,
            gradient = buttonGradient
        )
    }
}