package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartrecetario.data.local.entity.Receta

@Composable
fun IngredientesDisponiblesScreen(
    recetas: List<Receta>,
    obtenerIngredientes: (Int) -> List<String>,
    ingredientesTextoInicial: String,
    resultadosInicial: List<Pair<Receta, List<String>>>,
    onActualizarEstado: (String, List<Pair<Receta, List<String>>>) -> Unit,
    onGenerarCompra: (List<String>) -> Unit,
    onVolver: () -> Unit
) {

    var ingredientesTexto by remember { mutableStateOf(ingredientesTextoInicial) }
    var resultados by remember { mutableStateOf(resultadosInicial) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // 🔝 HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }

            Text(
                text = "¿Qué puedo cocinar?",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Escribe los ingredientes que tienes separados por comas",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CARD INPUT
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    OutlinedTextField(
                        value = ingredientesTexto,
                        onValueChange = { ingredientesTexto = it },
                        label = { Text("Ingredientes") },
                        placeholder = { Text("Ej: arroz, pollo") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {

                            val ingredientesUsuario = ingredientesTexto
                                .lowercase()
                                .split(",", " ")
                                .map { it.trim() }
                                .filter { it.isNotBlank() }

                            val nuevosResultados = recetas.mapNotNull { receta ->

                                val ingredientesReceta = obtenerIngredientes(receta.idReceta)
                                    .map { it.lowercase() }

                                val faltantes = ingredientesReceta.filter { ingrediente ->
                                    ingredientesUsuario.none { palabra ->
                                        ingrediente.contains(palabra)
                                    }
                                }

                                val coincide = ingredientesReceta.any { ingrediente ->
                                    ingredientesUsuario.any { palabra ->
                                        ingrediente.contains(palabra)
                                    }
                                }

                                if (coincide) receta to faltantes else null
                            }

                            resultados = nuevosResultados
                            onActualizarEstado(ingredientesTexto, nuevosResultados)
                        }
                    ) {
                        Text("Buscar recetas")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // MENSAJE SI NO HAY RESULTADOS
            if (resultados.isEmpty() && ingredientesTexto.isNotBlank()) {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay recetas con esos ingredientes",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            } else {

                // RESULTADOS
                resultados.forEach { (receta, faltantes) ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(
                                receta.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // PRECIO
                            Text(
                                text = "💰 ${"%.2f".format(receta.costeTotal)} €",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6D4C41)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (faltantes.isEmpty()) {
                                Text("✅ No te falta nada")
                            } else {

                                Text("Te faltan:")

                                val lista = faltantes
                                    .distinct()
                                    .sorted()

                                lista.forEach {
                                    Text("- $it")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Total: ${lista.size} ingredientes")

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        onGenerarCompra(lista)
                                    }
                                ) {
                                    Text("🛒 Compra inteligente")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}