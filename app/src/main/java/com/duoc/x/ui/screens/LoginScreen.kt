package com.duoc.x.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.x.R
import com.duoc.x.ui.theme.*
import com.duoc.x.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onCrearCuentaClick: () -> Unit = {},
    onDevClick: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    // Observamos el estado reactivo desde el LoginViewModel
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgApp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Cabecera: Contenedor con el Logo oficial y textos de Código CH
        Surface(
            modifier = Modifier
                .size(88.dp)
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .clickable { onDevClick() },
            shape = RoundedCornerShape(24.dp),
            color = PrimaryNavy,
            border = BorderStroke(1.5.dp, HighlightYellow.copy(alpha = 0.7f))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_app),
                    contentDescription = "Logotipo Código CH",
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "CH",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CardWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BadgeBlueBg,
            border = BorderStroke(1.dp, PrimaryNavy.copy(alpha = 0.2f))
        ) {
            Text(
                text = "BIBLIOTECA LEGAL ACADÉMICA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = PrimaryNavy,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Código CH",
            fontFamily = FontFamily.Serif,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )

        Text(
            text = "Estudio y consulta móvil de legislación chilena actualizada",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 22.dp)
        )

        // Tarjeta contenedora del formulario de acceso
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, BorderBeige),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Acceso de estudiante",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextMain
                )
                Text(
                    text = "Ingresa con tus credenciales para sincronizar normas y apuntes.",
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                )

                // Campo 1: Correo electrónico con validación visual e ícono de error
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Correo electrónico",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMain,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = estado.correo,
                        onValueChange = viewModel::onCorreoChange,
                        placeholder = {
                            Text("estudiante.derecho@duocuc.cl", color = TextMuted, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        isError = estado.errores.correo != null,
                        trailingIcon = {
                            if (estado.errores.correo != null) {
                                Icon(
                                    imageVector = Icons.Filled.Error,
                                    contentDescription = "Error en correo",
                                    tint = DangerRed
                                )
                            }
                        },
                        supportingText = {
                            estado.errores.correo?.let { mensajeError ->
                                Text(
                                    text = mensajeError,
                                    color = DangerRed,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            errorTextColor = TextMain,
                            focusedContainerColor = BgApp.copy(alpha = 0.45f),
                            unfocusedContainerColor = CardWhite,
                            errorContainerColor = CardWhite,
                            focusedBorderColor = PrimaryNavy,
                            unfocusedBorderColor = BorderBeige,
                            errorBorderColor = DangerRed,
                            cursorColor = PrimaryNavy
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Campo 2: Contraseña con transformación visual, ícono de alerta y botón de mostrar/ocultar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Contraseña",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMain,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = estado.clave,
                        onValueChange = viewModel::onClaveChange,
                        placeholder = {
                            Text("••••••••••••", color = TextMuted, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        visualTransformation = if (estado.claveVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        isError = estado.errores.clave != null,
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                if (estado.errores.clave != null) {
                                    Icon(
                                        imageVector = Icons.Filled.Error,
                                        contentDescription = "Error en contraseña",
                                        tint = DangerRed
                                    )
                                }
                                IconButton(onClick = viewModel::alternarVisibilidadClave) {
                                    Icon(
                                        imageVector = if (estado.claveVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = "Alternar visibilidad de contraseña",
                                        tint = TextMuted
                                    )
                                }
                            }
                        },
                        supportingText = {
                            estado.errores.clave?.let { mensajeError ->
                                Text(
                                    text = mensajeError,
                                    color = DangerRed,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            errorTextColor = TextMain,
                            focusedContainerColor = BgApp.copy(alpha = 0.45f),
                            unfocusedContainerColor = CardWhite,
                            errorContainerColor = CardWhite,
                            focusedBorderColor = PrimaryNavy,
                            unfocusedBorderColor = BorderBeige,
                            errorBorderColor = DangerRed,
                            cursorColor = PrimaryNavy
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Botón principal: Iniciar sesión
                Button(
                    onClick = {
                        viewModel.validarFormulario(estado.correo, estado.clave) { esValido ->
                            if (esValido) {
                                onLoginSuccess(estado.correo)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Iniciar sesión",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CardWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Separador hacia pantalla Crear Usuario
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderBeige)
            Text(
                text = "¿Nuevo en Código CH?",
                fontSize = 12.sp,
                color = TextMuted
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderBeige)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onCrearCuentaClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, PrimaryNavy),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardWhite,
                contentColor = PrimaryNavy
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Crear usuario",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
