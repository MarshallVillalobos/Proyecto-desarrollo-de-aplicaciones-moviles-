package com.duoc.x.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.x.model.NormaItem
import com.duoc.x.navigation.Screen
import com.duoc.x.ui.components.CodigoChBottomBar
import com.duoc.x.ui.components.CodigoChTopBar
import com.duoc.x.ui.theme.*
import com.duoc.x.viewmodel.EstudioViewModel

@Composable
fun NormasScreen(
    viewModel: EstudioViewModel,
    onNormaClick: (String) -> Unit,
    onNavigateToMisEstudios: () -> Unit,
    onProfileClick: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val categorias = listOf("Todas", "Civil", "Laboral", "Constitución")

    val normasFiltradas = estado.normas.filter { norma ->
        val coincideBusqueda = norma.titulo.contains(estado.searchQuery, ignoreCase = true) ||
                norma.descripcion.contains(estado.searchQuery, ignoreCase = true)
        val coincideCategoria = estado.selectedCategoria == "Todas" ||
                norma.categoria.equals(estado.selectedCategoria, ignoreCase = true)
        coincideBusqueda && coincideCategoria
    }

    val primerNombre = estado.usuarioNombre.split(" ").firstOrNull().orEmpty().ifBlank { "Estudiante" }

    Scaffold(
        topBar = {
            CodigoChTopBar(
                subtitle = "Código CH · Catálogo",
                title = "Normas",
                showBackButton = false,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            CodigoChBottomBar(
                currentRoute = Screen.Normas.route,
                onNavigateToNormas = {},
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
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tarjeta resumen de bienvenida y estado de biblioteca
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PrimaryNavy
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hola, $primerNombre",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = CardWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${estado.normas.size} cuerpos legales · ${estado.articulos.size} artículos disponibles",
                            fontSize = 12.sp,
                            color = CardWhite.copy(alpha = 0.82f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HighlightYellow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = TextMain,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Legislación",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                    }
                }
            }

            // 1. Barra de búsqueda conectada al ViewModel con botón para limpiar
            OutlinedTextField(
                value = estado.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Buscar código, ley o materia...", color = TextMuted, fontSize = 14.sp)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = PrimaryNavy
                    )
                },
                trailingIcon = {
                    if (estado.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = TextMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain,
                    focusedBorderColor = PrimaryNavy,
                    unfocusedBorderColor = BorderBeige,
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    cursorColor = PrimaryNavy
                )
            )

            // 2. Filtros por categoría
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categorias) { cat ->
                    val isSelected = estado.selectedCategoria == cat
                    Surface(
                        onClick = { viewModel.onCategoriaSelected(cat) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) PrimaryNavy else CardWhite,
                        border = if (isSelected) null else BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) CardWhite else TextMain,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 3. Lista de Códigos de Ley
            if (normasFiltradas.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Sin normas coincidentes",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextMain
                            )
                            Text(
                                text = "Prueba con otro término de búsqueda o restablece los filtros de categoría.",
                                color = TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            if (estado.searchQuery.isNotEmpty() || estado.selectedCategoria != "Todas") {
                                TextButton(
                                    onClick = {
                                        viewModel.onSearchQueryChange("")
                                        viewModel.onCategoriaSelected("Todas")
                                    }
                                ) {
                                    Text(
                                        text = "Restablecer filtros",
                                        color = PrimaryNavy,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(normasFiltradas, key = { it.id }) { norma ->
                        val cantidadArticulos = estado.articulos.count {
                            it.normaTitulo.equals(norma.titulo, ignoreCase = true)
                        }
                        NormaCardItem(
                            norma = norma,
                            cantidadArticulos = cantidadArticulos,
                            onClick = { onNormaClick(norma.titulo) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NormaCardItem(
    norma: NormaItem,
    cantidadArticulos: Int = 0,
    onClick: () -> Unit
) {
    val iconoCategoria = when {
        norma.categoria.contains("Constitu", ignoreCase = true) -> Icons.Outlined.AccountBalance
        norma.categoria.contains("Laboral", ignoreCase = true) -> Icons.Outlined.WorkOutline
        else -> Icons.Outlined.Gavel
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderBeige),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Ícono representativo del área legal
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BadgeBlueBg,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconoCategoria,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (norma.categoria.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BadgeBlueBg
                        ) {
                            Text(
                                text = norma.categoria,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = QuoteBg
                    ) {
                        Text(
                            text = if (cantidadArticulos == 1) "1 artículo" else "$cantidadArticulos artículos",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = norma.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = TextMain
                )
                Text(
                    text = norma.descripcion,
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 17.sp
                )
            }

            Surface(
                shape = CircleShape,
                color = BgApp,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Ir a artículos",
                        tint = PrimaryNavy,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
