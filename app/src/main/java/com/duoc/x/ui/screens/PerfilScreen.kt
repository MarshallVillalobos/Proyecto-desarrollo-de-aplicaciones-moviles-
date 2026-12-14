package com.duoc.x.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.duoc.x.R
import com.duoc.x.navigation.Screen
import com.duoc.x.ui.components.CodigoChBottomBar
import com.duoc.x.ui.components.CodigoChTopBar
import com.duoc.x.ui.theme.*
import com.duoc.x.viewmodel.EstudioViewModel
import kotlin.math.roundToInt

@Composable
fun PerfilScreen(
    viewModel: EstudioViewModel,
    onBackClick: () -> Unit,
    onNavigateToNormas: () -> Unit,
    onNavigateToMisEstudios: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    // Estado para mostrar u ocultar el Modal de confirmación al cerrar sesión
    var mostrarModalCerrarSesion by remember { mutableStateOf(false) }

    val totalNotas = estado.articulos.count { it.tieneNota }
    val totalDestacados = estado.articulos.count { it.esDestacado }

    // Lanzador de permisos en tiempo de ejecución para Notificaciones (Android 13+)
    val permisoNotificacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            enviarNotificacionRecordatorio(context)
        } else {
            Toast.makeText(
                context,
                "Permiso de notificaciones denegado por el usuario",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Modal emergente (AlertDialog) para confirmar el cierre de sesión
    if (mostrarModalCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarModalCerrarSesion = false },
            containerColor = CardWhite,
            title = {
                Text(
                    text = "Cerrar sesión",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de cerrar sesión en Código CH?",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarModalCerrarSesion = false
                        viewModel.cerrarSesion()
                        onLogoutSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Sí, cerrar sesión", color = CardWhite)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { mostrarModalCerrarSesion = false },
                    border = BorderStroke(1.dp, BorderBeige)
                ) {
                    Text("Cancelar", color = TextMain)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CodigoChTopBar(
                subtitle = "Código CH · Cuenta",
                title = "Perfil",
                showBackButton = true,
                isProfileScreen = true,
                onBackClick = onBackClick,
                onProfileClick = {}
            )
        },
        bottomBar = {
            CodigoChBottomBar(
                currentRoute = Screen.Perfil.route,
                onNavigateToNormas = onNavigateToNormas,
                onNavigateToMisEstudios = onNavigateToMisEstudios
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Tarjeta de Avatar, Datos del Estudiante y Resumen de Estudio
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderBeige),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar circular con iniciales
                    val iniciales = estado.usuarioNombre
                        .split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .joinToString("")
                        .ifEmpty { "CV" }

                    Surface(
                        shape = CircleShape,
                        color = PrimaryNavy,
                        border = BorderStroke(2.dp, HighlightYellow),
                        modifier = Modifier.size(78.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = iniciales,
                                fontFamily = FontFamily.Serif,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = CardWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = estado.usuarioNombre,
                        fontFamily = FontFamily.Serif,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = estado.usuarioCorreo,
                        fontSize = 13.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BadgeBlueBg
                    ) {
                        Text(
                            text = "Estudiante de Derecho",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderBeige.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Indicadores rápidos de actividad de estudio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PerfilEstadisticaItem(valor = estado.normas.size.toString(), etiqueta = "Normas")
                        PerfilEstadisticaItem(valor = totalNotas.toString(), etiqueta = "Notas")
                        PerfilEstadisticaItem(valor = totalDestacados.toString(), etiqueta = "Destacados")
                    }
                }
            }

            // 2. Tarjeta de Preferencia de lectura con deslizador (A- / A+) y vista previa
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderBeige),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val etiquetaTamano = when {
                        estado.fontSizeSp <= 14 -> "Pequeño"
                        estado.fontSizeSp <= 18 -> "Mediano"
                        else -> "Grande"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Preferencia de lectura",
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BadgeBlueBg
                        ) {
                            Text(
                                text = "$etiquetaTamano · ${estado.fontSizeSp} sp",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Tamaño de letra predeterminado para la lectura de artículos",
                        fontSize = 13.sp,
                        color = TextMuted
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BgApp.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = viewModel::disminuirFuente,
                                enabled = estado.fontSizeSp > 12,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BorderBeige),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Text("A−", fontWeight = FontWeight.Bold, color = TextMain, fontSize = 14.sp)
                            }

                            Slider(
                                value = estado.fontSizeSp.toFloat(),
                                onValueChange = { nuevoValor ->
                                    viewModel.cambiarFuenteDirecto(nuevoValor.roundToInt())
                                },
                                valueRange = 12f..28f,
                                steps = 7,
                                colors = SliderDefaults.colors(
                                    thumbColor = PrimaryNavy,
                                    activeTrackColor = PrimaryNavy,
                                    inactiveTrackColor = BorderBeige
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedButton(
                                onClick = viewModel::aumentarFuente,
                                enabled = estado.fontSizeSp < 28,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BorderBeige),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Text("A+", fontWeight = FontWeight.Bold, color = TextMain, fontSize = 16.sp)
                            }
                        }
                    }

                    // Muestra tipográfica en vivo
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = QuoteBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Art. 1. La ley es una declaración de la voluntad soberana...",
                            fontFamily = FontFamily.Serif,
                            fontSize = estado.fontSizeSp.sp,
                            lineHeight = (estado.fontSizeSp + 7).sp,
                            color = TextMain,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // 3. Tarjeta de Recurso Nativo : Recordatorio de estudio
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderBeige),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Recordatorio de estudio",
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "Recibe una notificación en tu dispositivo para repasar tus apuntes y artículos destacados.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val tienePermiso = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED

                                if (tienePermiso) {
                                    enviarNotificacionRecordatorio(context)
                                } else {
                                    permisoNotificacionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                enviarNotificacionRecordatorio(context)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "Activar recordatorio",
                            tint = CardWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Programar recordatorio diario",
                            color = CardWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 4. Botón inferior: Cerrar sesión (Abre el Modal de confirmación)
            OutlinedButton(
                onClick = { mostrarModalCerrarSesion = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, DangerRed),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardWhite,
                    contentColor = DangerRed
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Cerrar sesión",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DangerRed
                )
            }
        }
    }
}

@Composable
private fun PerfilEstadisticaItem(
    valor: String,
    etiqueta: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = PrimaryNavy
        )
        Text(
            text = etiqueta,
            fontSize = 12.sp,
            color = TextMuted
        )
    }
}

/**
 * Recurso Nativo: Construye y emite una notificación local en el dispositivo móvil.
 */
private fun enviarNotificacionRecordatorio(context: Context) {
    val channelId = "codigo_ch_estudio_channel"
    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Recordatorios de Estudio Legal",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Canal para recordatorios de lectura y apuntes en Código CH"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.logo_app)
        .setContentTitle("📘 Código CH · Recordatorio de estudio")
        .setContentText("Es hora de repasar tus artículos destacados y notas legales.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(1001, notification)
    Toast.makeText(
        context,
        "Recordatorio activado: Revisa tu barra de notificaciones",
        Toast.LENGTH_SHORT
    ).show()
}
