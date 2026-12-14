package com.duoc.x.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.x.R
import com.duoc.x.ui.components.CodigoChTopBar
import com.duoc.x.ui.theme.*

/**
 * Pantalla visual (demostrativa) de creación de usuario para Código CH.
 * Permite visualizar el formulario completo de registro estudiantil y volver al Login.
 */
@Composable
fun RegistroScreen(
    onBackClick: () -> Unit
) {
    var nombreCompleto by remember { mutableStateOf("") }
    var correoInstitucional by remember { mutableStateOf("") }
    var sedeCarrera by remember { mutableStateOf("") }
    var jornadaSeleccionada by remember { mutableStateOf("Diurno") }
    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }
    var confirmarClaveVisible by remember { mutableStateOf(false) }
    var aceptaTerminos by remember { mutableStateOf(true) }
    var mostrarAvisoDemo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CodigoChTopBar(
                subtitle = "Código CH · Acceso",
                title = "Crear usuario",
                showBackButton = true,
                showProfileButton = false,
                onBackClick = onBackClick
            )
        },
        containerColor = BgApp
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BgApp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado institucional
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PrimaryNavy
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CardWhite.copy(alpha = 0.25f)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_app),
                                contentDescription = "Logo Código CH",
                                modifier = Modifier.size(32.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nuevo perfil de estudiante",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = CardWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Completa tus datos para personalizar tu biblioteca legal, apuntes y destacados.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = CardWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Tarjeta principal con formulario visual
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
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Datos personales y académicos",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextMain
                    )

                    // Campo 1: Nombre completo
                    RegistroCampoTexto(
                        etiqueta = "Nombre completo",
                        valor = nombreCompleto,
                        onValueChange = {
                            nombreCompleto = it
                            mostrarAvisoDemo = false
                        },
                        placeholder = "Camila Valdés Rojas",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )

                    // Campo 2: Correo electrónico
                    RegistroCampoTexto(
                        etiqueta = "Correo institucional",
                        valor = correoInstitucional,
                        onValueChange = {
                            correoInstitucional = it
                            mostrarAvisoDemo = false
                        },
                        placeholder = "estudiante.derecho@duocuc.cl",
                        keyboardType = KeyboardType.Email,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )

                    // Campo 3: Sede o carrera
                    RegistroCampoTexto(
                        etiqueta = "Carrera / Sede",
                        valor = sedeCarrera,
                        onValueChange = {
                            sedeCarrera = it
                            mostrarAvisoDemo = false
                        },
                        placeholder = "Derecho · Sede Central",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Badge,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )

                    // Selector visual de Jornada
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Jornada de estudio",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMain
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("Diurno", "Vespertino").forEach { jornada ->
                                val activo = jornadaSeleccionada == jornada
                                Surface(
                                    onClick = { jornadaSeleccionada = jornada },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (activo) BadgeBlueBg else BgApp,
                                    border = BorderStroke(
                                        width = if (activo) 1.5.dp else 1.dp,
                                        color = if (activo) PrimaryNavy else BorderBeige
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = jornada,
                                            fontSize = 13.sp,
                                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                            color = if (activo) PrimaryNavy else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = BorderBeige.copy(alpha = 0.7f))

                    Text(
                        text = "Seguridad de acceso",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextMain
                    )

                    // Campo 4: Contraseña
                    RegistroCampoClave(
                        etiqueta = "Contraseña",
                        valor = clave,
                        onValueChange = {
                            clave = it
                            mostrarAvisoDemo = false
                        },
                        placeholder = "Mínimo 6 caracteres",
                        visible = claveVisible,
                        onToggleVisibility = { claveVisible = !claveVisible }
                    )

                    // Campo 5: Confirmar contraseña
                    RegistroCampoClave(
                        etiqueta = "Confirmar contraseña",
                        valor = confirmarClave,
                        onValueChange = {
                            confirmarClave = it
                            mostrarAvisoDemo = false
                        },
                        placeholder = "Repite tu contraseña",
                        visible = confirmarClaveVisible,
                        onToggleVisibility = { confirmarClaveVisible = !confirmarClaveVisible }
                    )

                    // Casilla de términos de uso académico
                    Surface(
                        onClick = { aceptaTerminos = !aceptaTerminos },
                        shape = RoundedCornerShape(10.dp),
                        color = BgApp,
                        border = BorderStroke(1.dp, BorderBeige)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = aceptaTerminos,
                                onCheckedChange = { aceptaTerminos = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = PrimaryNavy,
                                    uncheckedColor = TextMuted
                                )
                            )
                            Text(
                                text = "Acepto las condiciones de uso académico y protección de datos personales.",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Mensaje visual demostrativo si se presiona el botón de registro
            AnimatedVisibility(
                visible = mostrarAvisoDemo,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BadgeBlueBg,
                    border = BorderStroke(1.dp, PrimaryNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = PrimaryNavy
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vista previa de registro",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryNavy
                            )
                            Text(
                                text = "Pantalla demostrativa. Usa «Volver al inicio de sesión» para ingresar a la app.",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = TextMain
                            )
                        }
                    }
                }
            }

            // Botones de acción: Crear usuario (vista previa) y Volver al Login
            Button(
                onClick = { mostrarAvisoDemo = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Crear usuario",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CardWhite
                )
            }

            OutlinedButton(
                onClick = onBackClick,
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
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Volver al inicio de sesión",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RegistroCampoTexto(
    etiqueta: String,
    valor: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = etiqueta,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMain
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onValueChange,
            placeholder = {
                Text(text = placeholder, color = TextMuted, fontSize = 14.sp)
            },
            leadingIcon = leadingIcon,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextMain,
                unfocusedTextColor = TextMain,
                focusedContainerColor = BgApp.copy(alpha = 0.45f),
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = PrimaryNavy,
                unfocusedBorderColor = BorderBeige,
                cursorColor = PrimaryNavy
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RegistroCampoClave(
    etiqueta: String,
    valor: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = etiqueta,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMain
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onValueChange,
            placeholder = {
                Text(text = placeholder, color = TextMuted, fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Mostrar u ocultar contraseña",
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextMain,
                unfocusedTextColor = TextMain,
                focusedContainerColor = BgApp.copy(alpha = 0.45f),
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = PrimaryNavy,
                unfocusedBorderColor = BorderBeige,
                cursorColor = PrimaryNavy
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
