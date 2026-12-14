package com.duoc.x.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.x.ui.components.CodigoChTopBar
import com.duoc.x.ui.theme.*
import com.duoc.x.viewmodel.DevViewModel

@Composable
fun DevScreen(
    viewModel: DevViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            CodigoChTopBar(
                subtitle = "Endpoints REST · Xano",
                title = "Panel Desarrollo",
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
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (estado.cargando) {
                LinearProgressIndicator(
                    color = PrimaryNavy,
                    trackColor = BadgeBlueBg,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Banner de confirmación / error
            estado.mensajeFeedback?.let { mensaje ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (estado.esError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    border = BorderStroke(
                        1.dp,
                        if (estado.esError) DangerRed.copy(alpha = 0.5f) else Color(0xFF2E7D32).copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mensaje,
                        color = if (estado.esError) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // =========================================================
            // SECCIÓN 1: BORRAR USUARIOS (DELETE loginrequest/{id})
            // =========================================================
            DevSectionCard(titulo = "1. Usuarios en Xano (DELETE)") {
                if (estado.usuarios.isEmpty()) {
                    Text("No hay usuarios cargados.", fontSize = 13.sp, color = TextMuted)
                } else {
                    estado.usuarios.forEach { usuario ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "#${usuario.id ?: "?"} · ${usuario.correo}",
                                fontSize = 14.sp,
                                color = TextMain,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { usuario.id?.let { viewModel.eliminarUsuario(it) } },
                                enabled = usuario.id != null
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar usuario",
                                    tint = DangerRed
                                )
                            }
                        }
                        HorizontalDivider(color = BorderBeige.copy(alpha = 0.7f))
                    }
                }
            }

            // =========================================================
            // SECCIÓN 2: AÑADIR ARTÍCULO (POST articulo)
            // =========================================================
            DevSectionCard(titulo = "2. Añadir Artículo (POST)") {
                DevTextField(
                    value = estado.nuevoCodigoId,
                    onValueChange = viewModel::onNuevoCodigoIdChange,
                    label = "Código ID (ej: cc_art10)",
                    singleLine = true
                )
                DevTextField(
                    value = estado.nuevaNormaTitulo,
                    onValueChange = viewModel::onNuevaNormaChange,
                    label = "Norma (ej: Código Civil)",
                    singleLine = true
                )
                DevTextField(
                    value = estado.nuevoNumero,
                    onValueChange = viewModel::onNuevoNumeroChange,
                    label = "Número (ej: Art. 10)",
                    singleLine = true
                )
                DevTextField(
                    value = estado.nuevoExtracto,
                    onValueChange = viewModel::onNuevoExtractoChange,
                    label = "Extracto"
                )
                DevTextField(
                    value = estado.nuevoContenido,
                    onValueChange = viewModel::onNuevoContenidoChange,
                    label = "Contenido completo"
                )

                Button(
                    onClick = viewModel::crearArticulo,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Guardar Artículo en Xano", fontWeight = FontWeight.SemiBold)
                }
            }

            // =========================================================
            // SECCIÓN 3: MODIFICAR ARTÍCULO (PUT articulo/{id})
            // =========================================================
            DevSectionCard(titulo = "3. Modificar Artículo (PUT)") {
                Text(
                    text = "Toca el ícono de lápiz de un artículo para cargarlo en el editor:",
                    fontSize = 13.sp,
                    color = TextMuted
                )

                if (estado.articulos.isEmpty()) {
                    Text("Sin artículos disponibles para editar.", fontSize = 13.sp, color = TextMuted)
                } else {
                    estado.articulos.forEach { art ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "#${art.xanoId ?: "?"} | ${art.normaTitulo} · ${art.numero}",
                                fontSize = 13.sp,
                                color = TextMain,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.seleccionarArticuloParaEditar(art) }) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Editar artículo",
                                    tint = PrimaryNavy
                                )
                            }
                        }
                        HorizontalDivider(color = BorderBeige.copy(alpha = 0.7f))
                    }
                }

                if (estado.articuloEditandoXanoId != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BadgeBlueBg
                    ) {
                        Text(
                            text = "Editando registro Xano #${estado.articuloEditandoXanoId}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    DevTextField(
                        value = estado.editNormaTitulo,
                        onValueChange = viewModel::onEditNormaChange,
                        label = "Norma",
                        singleLine = true
                    )
                    DevTextField(
                        value = estado.editNumero,
                        onValueChange = viewModel::onEditNumeroChange,
                        label = "Número",
                        singleLine = true
                    )
                    DevTextField(
                        value = estado.editExtracto,
                        onValueChange = viewModel::onEditExtractoChange,
                        label = "Extracto"
                    )
                    DevTextField(
                        value = estado.editContenido,
                        onValueChange = viewModel::onEditContenidoChange,
                        label = "Contenido"
                    )
                    Button(
                        onClick = viewModel::guardarCambiosArticulo,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Actualizar Artículo en Xano", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // =========================================================
            // SECCIÓN 4: LISTAR Y ELIMINAR ARTÍCULOS (GET / DELETE)
            // =========================================================
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderBeige),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "4. Artículos en Xano (${estado.articulos.size})",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryNavy
                        )
                        IconButton(onClick = viewModel::consultarArticulos) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Recargar artículos",
                                tint = PrimaryNavy
                            )
                        }
                    }

                    if (estado.articulos.isEmpty()) {
                        Text("No hay artículos registrados en Xano.", fontSize = 13.sp, color = TextMuted)
                    } else {
                        estado.articulos.forEach { art ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "#${art.xanoId ?: "?"} | ${art.normaTitulo} - ${art.numero} (${art.id})",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = PrimaryNavy
                                    )
                                    Text(
                                        text = art.extracto.ifBlank { art.contenido },
                                        fontSize = 13.sp,
                                        color = TextMuted
                                    )
                                }
                                IconButton(
                                    onClick = { art.xanoId?.let { viewModel.eliminarArticulo(it) } },
                                    enabled = art.xanoId != null
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar artículo",
                                        tint = DangerRed
                                    )
                                }
                            }
                            HorizontalDivider(color = BorderBeige.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevSectionCard(
    titulo: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderBeige),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = titulo,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PrimaryNavy
            )
            content()
        }
    }
}

@Composable
private fun DevTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        singleLine = singleLine,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextMain,
            unfocusedTextColor = TextMain,
            focusedContainerColor = BgApp.copy(alpha = 0.4f),
            unfocusedContainerColor = CardWhite,
            focusedBorderColor = PrimaryNavy,
            unfocusedBorderColor = BorderBeige,
            focusedLabelColor = PrimaryNavy,
            unfocusedLabelColor = TextMuted
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
