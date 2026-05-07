package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartrecetario.data.local.entity.Receta

@Composable
fun FavoritosScreen(
    recetasFavoritas: List<Receta>,

    onRecetaClick: (Receta) -> Unit,
    onEditarReceta: (Receta) -> Unit,
    onEliminarReceta: (Receta) -> Unit,
    onToggleFavorito: (Receta) -> Unit,

    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // 🔥 HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Mis favoritos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // ESTADO VACÍO
        if (recetasFavoritas.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "💔",
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "No tienes recetas favoritas",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Marca recetas con ❤️ para guardarlas aquí",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }

        } else {

            // REUTILIZAMOS EL GRID
            ListaRecetasScreen(

                recetas = recetasFavoritas,

                textoBusqueda = "",
                onBusquedaChange = {},

                categoriaFiltro = null,
                onCategoriaChange = {},

                mapaCategorias = mapOf(
                    1 to "General",
                    2 to "Pasta",
                    3 to "Carne",
                    4 to "Pescado",
                    5 to "Postre",
                    6 to "Vegetariano",
                    7 to "Mixto"
                ),

                onRecetaClick = onRecetaClick,
                onEditarReceta = onEditarReceta,

                onEliminarReceta = onEliminarReceta,

                onToggleFavorito = onToggleFavorito
            )
        }
    }
}