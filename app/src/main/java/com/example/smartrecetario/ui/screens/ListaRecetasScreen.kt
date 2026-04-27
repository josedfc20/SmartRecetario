package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.smartrecetario.data.local.entity.Receta

@Composable
fun ListaRecetasScreen(
    recetas: List<Receta>,
    onRecetaClick: (Receta) -> Unit,
    onEditarReceta: (Receta) -> Unit,
    onNuevaReceta: () -> Unit,
    onFiltrar: () -> Unit,
    onEliminarReceta: (Receta) -> Unit,
    onIngredientesDisponibles: () -> Unit,
    onRecomendacionInteligente: () -> Unit,
    onVerFavoritos: () -> Unit,
    onToggleFavorito: (Receta) -> Unit
) {

    Column {

        Button(
            onClick = { onNuevaReceta() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Nueva receta")
        }

        Button(
            onClick = { onFiltrar() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Filtrar por presupuesto")
        }

        Button(
            onClick = { onIngredientesDisponibles() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("¿Qué puedo cocinar?")
        }

        Button(
            onClick = { onRecomendacionInteligente() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Recomendación inteligente")
        }

        Button(
            onClick = { onVerFavoritos() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("❤️ Ver favoritos")
        }

        LazyColumn {

            items(recetas) { receta ->

                Column(
                    modifier = Modifier
                        .padding(16.dp)
                ) {

                    Column(
                        modifier = Modifier.clickable {
                            onRecetaClick(receta)
                        }
                    ) {

                        if (receta.imagenUrl.isNotBlank()) {

                            AsyncImage(
                                model = receta.imagenUrl,
                                contentDescription = receta.titulo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )
                        }

                        Text(
                            text = receta.titulo
                        )

                        Text(
                            text = receta.descripcion
                        )

                        Text(
                            text = "Tiempo: ${receta.tiempoPreparacion} min"
                        )

                        Text(
                            text = "Precio: ${"%.2f".format(receta.costeTotal)} €"
                        )
                    }

                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            onClick = {
                                onEliminarReceta(receta)
                            }
                        ) {
                            Text("Eliminar")
                        }

                        Button(
                            onClick = {
                                onEditarReceta(receta)
                            }
                        ) {
                            Text("Editar")
                        }

                        IconButton(
                            onClick = {
                                onToggleFavorito(receta)
                            }
                        ) {

                            if (receta.esFavorita) {

                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Favorita"
                                )

                            } else {

                                Icon(
                                    imageVector = Icons.Outlined.FavoriteBorder,
                                    contentDescription = "No favorita"
                                )

                            }

                        }

                    }

                }

            }

        }

    }

}