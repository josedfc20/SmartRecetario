package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.smartrecetario.data.local.entity.Receta

@Composable
fun ListaRecetasScreen(
    recetas: List<Receta>,

    textoBusqueda: String,
    onBusquedaChange: (String) -> Unit,

    categoriaFiltro: Int?,
    onCategoriaChange: (Int?) -> Unit,

    mapaCategorias: Map<Int, String>,

    onRecetaClick: (Receta) -> Unit,
    onEditarReceta: (Receta) -> Unit,
    onEliminarReceta: (Receta) -> Unit,
    onToggleFavorito: (Receta) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // 🔍 BUSCADOR
        TextField(
            value = textoBusqueda,
            onValueChange = onBusquedaChange,
            placeholder = { Text("Buscar recetas...") },
            shape = RoundedCornerShape(30.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        // FILTROS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = categoriaFiltro == null,
                onClick = { onCategoriaChange(null) },
                label = { Text("Todas") }
            )

            mapaCategorias.forEach { (id, nombre) ->
                FilterChip(
                    selected = categoriaFiltro == id,
                    onClick = { onCategoriaChange(id) },
                    label = { Text(nombre) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // SI NO HAY RECETAS → MENSAJE
        if (recetas.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay recetas para este filtro",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

        } else {

            // GRID NORMAL
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {

                items(recetas) { receta ->

                    val nombreCategoria =
                        mapaCategorias[receta.idCategoria] ?: "General"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRecetaClick(receta) },
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {

                        Column {

                            // 🖼 IMAGEN
                            if (receta.imagenUrl.isNotBlank()) {

                                Box {

                                    AsyncImage(
                                        model = receta.imagenUrl,
                                        contentDescription = receta.titulo,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 20.dp,
                                                    topEnd = 20.dp
                                                )
                                            )
                                    )

                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color.Black.copy(alpha = 0.25f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                // TÍTULO + FAVORITO
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = receta.titulo,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontSize = 23.sp
                                    )

                                    IconButton(
                                        onClick = { onToggleFavorito(receta) }
                                    ) {
                                        Icon(
                                            imageVector =
                                                if (receta.esFavorita)
                                                    Icons.Filled.Favorite
                                                else
                                                    Icons.Outlined.FavoriteBorder,
                                            tint =
                                                if (receta.esFavorita)
                                                    MaterialTheme.colorScheme.secondary
                                                else MaterialTheme.colorScheme.outline,
                                            contentDescription = null
                                        )
                                    }
                                }

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = nombreCategoria,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    text = "⏱ ${receta.tiempoPreparacion} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 17.sp,
                                )

                                Text(
                                    text = "💰 ${"%.2f".format(receta.costeTotal)} €",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6D4C41),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Button(
                                        onClick = { onEditarReceta(receta) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        )
                                    ) {
                                        Text("Editar", color = Color.Black)
                                    }

                                    Button(
                                        onClick = { onEliminarReceta(receta) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        )
                                    ) {
                                        Text("Eliminar", color = Color.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}