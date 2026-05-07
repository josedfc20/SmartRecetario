package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartrecetario.data.local.entity.Receta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaRecetaScreen(
    recetaExistente: Receta? = null,
    onGuardar: (Receta) -> Unit,
    onVolver: () -> Unit
) {

    var titulo by remember { mutableStateOf(recetaExistente?.titulo ?: "") }
    var descripcion by remember { mutableStateOf(recetaExistente?.descripcion ?: "") }
    var tiempo by remember { mutableStateOf(recetaExistente?.tiempoPreparacion?.toString() ?: "") }
    var precio by remember { mutableStateOf(recetaExistente?.costeTotal?.toString() ?: "") }
    var imagenUrl by remember { mutableStateOf(recetaExistente?.imagenUrl ?: "") }
    var videoUrl by remember { mutableStateOf(recetaExistente?.videoUrl ?: "") }
    val categorias = listOf(
        "General", "Pasta", "Carne", "Pescado",
        "Postres", "Vegetariano", "Mixto"
    )

    // 🔥 FIX IMPORTANTE (NUNCA NULL)
    var categoriaSeleccionada by remember {
        mutableStateOf(
            categorias.getOrElse(
                (recetaExistente?.idCategoria ?: 1) - 1
            ) { categorias[0] }
        )
    }

    var expanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // HEADER
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }

                Text(
                    text = if (recetaExistente == null)
                        "Nueva receta"
                    else
                        "Editar receta",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        // FORMULARIO
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tiempo,
                        onValueChange = { tiempo = it },
                        label = { Text("Tiempo (min)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (€)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {

                        OutlinedTextField(
                            value = categoriaSeleccionada,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría") },
                            leadingIcon = {
                                Icon(Icons.Default.Category, null)
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
                                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                    enabled = true
                                )
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categorias.forEach { categoria ->
                                DropdownMenuItem(
                                    text = { Text(categoria) },
                                    onClick = {
                                        categoriaSeleccionada = categoria
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = imagenUrl,
                        onValueChange = { imagenUrl = it },
                        label = { Text("URL imagen") },
                        leadingIcon = {
                            Icon(Icons.Default.Image, null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it },
                        label = { Text("URL vídeo") },
                        leadingIcon = {
                            Icon(Icons.Default.PlayCircle, null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // BOTONES
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                TextButton(onClick = onVolver) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {

                        val idCategoria =
                            categorias.indexOf(categoriaSeleccionada) + 1

                        val receta = Receta(
                            idReceta = recetaExistente?.idReceta ?: 0,
                            titulo = titulo,
                            descripcion = descripcion,
                            tiempoPreparacion = tiempo.toIntOrNull() ?: 0,
                            costeTotal = precio.toDoubleOrNull() ?: 0.0,
                            imagenUrl = imagenUrl,
                            esFavorita = recetaExistente?.esFavorita ?: false,
                            videoUrl = videoUrl,
                            idCategoria = idCategoria
                        )

                        onGuardar(receta)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Guardar")
                }
            }
        }
    }
}