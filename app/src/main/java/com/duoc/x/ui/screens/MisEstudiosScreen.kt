package com.duoc.x.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.x.model.ArticuloItem
import com.duoc.x.navigation.Screen
import com.duoc.x.ui.components.CodigoChBottomBar
import com.duoc.x.ui.components.CodigoChTopBar
import com.duoc.x.ui.theme.*
import com.duoc.x.viewmodel.EstudioViewModel

@Composable
fun MisEstudiosScreen(
    viewModel: EstudioViewModel,
    onArticuloClick: (String, String) -> Unit,
    onNavigateToNormas: () -> Unit,
    onProfileClick: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    // Estado para alternar entre los chips "Notas" y "Destacados"
    var tabSeleccionado by remember { mutableStateOf("Notas") }

    // Estado para controlar el Modal de confirmación al eliminar una nota
    var articuloAEliminar by remember { mutableStateOf<ArticuloItem?>(null) }

    val listaNotas = estado.articulos.filter { it.tieneNota }
    val listaDestacados = estado.articulos.filter { it.esDestacado }

    val listaMostrada = if (tabSeleccionado == "Notas") {
        listaNotas
    } else {
        listaDestacados
    }

    // Modal (AlertDialog) para confirmar la eliminación de una nota
    articuloAEliminar?.let { articulo ->
        AlertDialog(
            onDismissRequest = { articuloAEliminar = null },
            containerColor = CardWhite,
            title = {
                Text(
                    text = "Eliminar nota",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar tu nota de ${articulo.normaTitulo} (${articulo.numero})?",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarNota(articulo.id)
                        articuloAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Eliminar", color = CardWhite)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { articuloAEliminar = null },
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
                subtitle = "Código CH · Cuaderno",
                title = "Mis estudios",
                showBackButton = false,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            CodigoChBottomBar(
                currentRoute = Screen.MisEstudios.route,
                onNavigateToNormas = onNavigateToNormas,
                onNavigateToMisEstudios = {}
            )
        },
        containerColor = BgApp
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BgApp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Fila de pestañas con contador en tiempo real: "Notas" y "Destacados"
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    "Notas" to listaNotas.size,
                    "Destacados" to listaDestacados.size
                ).forEach { (tab, cantidad) ->
                    val activo = tabSeleccionado == tab
                    Surface(
                        onClick = { tabSeleccionado = tab },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activo) PrimaryNavy else CardWhite,
                        border = BorderStroke(1.dp, if (activo) PrimaryNavy else BorderBeige),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = tab,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (activo) CardWhite else TextMain
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (activo) CardWhite.copy(alpha = 0.2f) else BadgeBlueBg
                            ) {
                                Text(
                                    text = cantidad.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (activo) CardWhite else PrimaryNavy,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (listaMostrada.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (tabSeleccionado == "Notas") {
                                    Icons.Outlined.NoteAlt
                                } else {
                                    Icons.Outlined.BookmarkBorder
                                },
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = if (tabSeleccionado == "Notas") {
                                    "Aún no tienes notas guardadas"
                                } else {
                                    "Aún no tienes artículos destacados"
                                },
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = TextMain,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (tabSeleccionado == "Notas") {
                                    "Abre cualquier artículo legal y presiona «Agregar nota» para registrar tus apuntes de estudio."
                                } else {
                                    "Marca artículos importantes con «Destacar» durante tu lectura para repasarlos aquí."
                                },
                                color = TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                            OutlinedButton(
                                onClick = onNavigateToNormas,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryNavy)
                            ) {
                                Text(
                                    text = "Explorar normas",
                                    color = PrimaryNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(listaMostrada, key = { it.id }) { articulo ->
                        EstudioCardItem(
                            articulo = articulo,
                            mostrarEnModoNota = tabSeleccionado == "Notas",
                            onClick = { onArticuloClick(articulo.normaTitulo, articulo.numero) },
                            onShareClick = {
                                // Recurso Nativo 2: Compartir/Exportar apunte legal con Intent nativo
                                val textoCompartir = buildString {
                                    append("📘 ${articulo.normaTitulo} - ${articulo.numero}\n\n")
                                    append("\"${articulo.extracto}\"\n\n")
                                    if (articulo.tieneNota) {
                                        append("📝 Mi nota de estudio:\n${articulo.nota}")
                                    }
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${articulo.normaTitulo} - ${articulo.numero}")
                                    putExtra(Intent.EXTRA_TEXT, textoCompartir)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Compartir apunte legal")
                                )
                            },
                            onDeleteNoteClick = if (articulo.tieneNota) {
                                { articuloAEliminar = articulo }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EstudioCardItem(
    articulo: ArticuloItem,
    mostrarEnModoNota: Boolean = true,
    onClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteNoteClick: (() -> Unit)?
) {
    val ambosActivos = articulo.tieneNota && articulo.esDestacado
    val textoInsignia = when {
        ambosActivos -> "Nota + destacado"
        articulo.tieneNota -> "Nota de estudio"
        else -> "Destacado"
    }
    val fondoInsignia = if (ambosActivos || !articulo.tieneNota) HighlightYellow else BadgeBlueBg
    val colorTextoInsignia = if (ambosActivos || !articulo.tieneNota) TextMain else PrimaryNavy

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderBeige),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = articulo.normaTitulo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryNavy
                    )
                    Text(
                        text = articulo.numero,
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                }

                // Acciones: Compartir (Recurso Nativo) y Eliminar Nota (Modal)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartir o exportar apunte",
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (onDeleteNoteClick != null) {
                        IconButton(
                            onClick = onDeleteNoteClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Eliminar nota",
                                tint = DangerRed,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            if (articulo.extracto.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = QuoteBg.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${articulo.extracto}\"",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        color = TextMuted,
                        maxLines = if (mostrarEnModoNota && articulo.tieneNota) 2 else 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (articulo.tieneNota) {
                Text(
                    text = articulo.nota,
                    fontSize = 14.sp,
                    color = TextMain,
                    lineHeight = 20.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = fondoInsignia
                ) {
                    Text(
                        text = textoInsignia,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorTextoInsignia,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Abrir artículo →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryNavy
                )
            }
        }
    }
}
