package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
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
fun FavoritosScreen(
    recetasFavoritas: List<Receta>,
    onQuitarFavorito: (Receta) -> Unit,
    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text(
            text = "Mis recetas favoritas ❤️"
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (recetasFavoritas.isEmpty()) {

            Text(
                text = "No tienes recetas favoritas todavía"
            )

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(recetasFavoritas) { receta ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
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

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        IconButton(
                            onClick = {
                                onQuitarFavorito(receta)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Quitar favorito"
                            )
                        }

                    }

                }

            }

        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = {
                onVolver()
            }
        ) {
            Text("Volver")
        }

    }

}