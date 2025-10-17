package com.example.likenotion.ui.screen.login

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.net.toUri
import com.example.likenotion.R
import com.example.likenotion.config.AppConfig.POLICY_URL
import com.example.likenotion.ui.components.buttons.GradientButton
import com.example.likenotion.ui.components.dialogs.DialogConfigs
import com.example.likenotion.ui.components.dialogs.GenericDialog
import com.example.likenotion.ui.components.inputs.TransparentOutlinedTextField
import com.example.likenotion.ui.theme.Black
import com.example.likenotion.ui.theme.Color1
import com.example.likenotion.ui.theme.Color2
import com.example.likenotion.ui.theme.Color3
import com.example.likenotion.ui.theme.Transparent

@OptIn(markerClass = [ExperimentalMaterial3Api::class])
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var acceptedPolicy by remember { mutableStateOf(value = false) }
    var showPolicyDialog by remember { mutableStateOf(value = false) }

    var registerClicked by remember { mutableStateOf(value = false) }

    LaunchedEffect(key1 = uiState.loginSuccess) {
        if (uiState.loginSuccess) onLoginSuccess()
    }

    Box(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(insets = WindowInsets.systemBars)
    ) {
        Image(
            painter = painterResource(id = R.drawable.fondo_login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background),
            contentScale = ContentScale.FillBounds
        )

        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            val (logo, welcomeText, appText, loginCard, loginButton, registerButton) = createRefs()
            val topGuideline = createGuidelineFromTop(fraction = 0.05f)

            Column(
                modifier = Modifier.constrainAs(ref = logo) {
                    top.linkTo(anchor = topGuideline)
                    start.linkTo(anchor = parent.start)
                    end.linkTo(anchor = parent.end)
                    width = Dimension.wrapContent
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_minka),
                    contentDescription = "Logo Minka",
                    modifier = Modifier
                        .width(width = 300.dp)
                        .height(height = 300.dp)
                        .padding(horizontal = 10.dp)
                )
            }


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .constrainAs(ref = loginCard) {
                        bottom.linkTo(anchor = loginButton.top, margin = 48.dp)
                        start.linkTo(anchor = parent.start)
                        end.linkTo(anchor = parent.end)
                    },
                shape = RoundedCornerShape(size = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 10.dp)
                ) {
                    TransparentOutlinedTextField(
                        value = uiState.username,
                        onValueChange = viewModel::onUsernameChange,
                        placeholder = "Usuario",
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Black
                            )
                        },
                        enableSuggestions = false,
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Email
                    )

                    Spacer(modifier = Modifier.height(height = 15.dp))

                    TransparentOutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        placeholder = "Contraseña",
                        isPassword = true,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Black
                            )
                        },
                        enableSuggestions = false,
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Password
                    )

                    Spacer(modifier = Modifier.height(height = 5.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Checkbox(
                            checked = acceptedPolicy,
                            onCheckedChange = { acceptedPolicy = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color1,
                                uncheckedColor = Color.Gray,
                                checkmarkColor = White
                            ),
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.width(width = 8.dp))

                        val annotatedText = buildAnnotatedString {
                            append("Acepto la ")
                            withStyle(
                                style = SpanStyle(
                                    color = Black,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Medium
                                )
                            ) {
                                append("Política de Privacidad")
                            }
                        }

                        Text(
                            text = annotatedText,
                            fontSize = 12.sp,
                            color = Black,
                            modifier = Modifier
                                .clickable(enabled = !uiState.isLoading) {
                                    showPolicyDialog = true
                                }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.constrainAs(ref = loginButton) {
                    bottom.linkTo(anchor = registerButton.top, margin = 48.dp)
                    start.linkTo(anchor = parent.start)
                    end.linkTo(anchor = parent.end)
                },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    GradientButton(
                        text = "Ingresar",
                        textColor = Color.White,
                        onClick = {
                            if (acceptedPolicy) {
                                viewModel.login()
                            } else {
                                Toast.makeText(context, "Debe aceptar la política de privacidad", Toast.LENGTH_LONG).show()
                            }
                        },
                        gradient = Brush.horizontalGradient(colors = listOf(Color1, Color2, Color3)),
                        enabled = acceptedPolicy
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    if (!registerClicked) {
                        registerClicked = true
                        onRegisterClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 16.dp)
                    .constrainAs(registerButton) {
                        bottom.linkTo(anchor = parent.bottom)
                        start.linkTo(anchor = parent.start)
                        end.linkTo(anchor = parent.end)
                    },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Transparent
                ),
                enabled = !registerClicked,
                border = BorderStroke(width = 1.dp, color = Transparent)
            ) {
                Text(
                    text = "Registrarme",
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    if (showPolicyDialog) {
        GenericDialog(
            config = DialogConfigs.privacyPolitics(
                onConfirm = {
                    val intent = Intent(Intent.ACTION_VIEW, POLICY_URL.toUri())
                    context.startActivity(intent)
                    showPolicyDialog = false
                },
                onCancel = {
                    showPolicyDialog = false
                }
            ),
            onDismiss = { showPolicyDialog = false }
        )
    }

    if (uiState.showDialog && uiState.dialogConfig != null) {
        GenericDialog(
            config = uiState.dialogConfig!!,
            onDismiss = { viewModel.hideDialog() }
        )
    }
}
