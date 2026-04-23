package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ResultadoReceta(
    val titulo: String,
    val descripcion: String,
    val costeTotal: Double,
    val ingredientesFaltantes: List<String>
)

@Composable
fun IngredientesDisponiblesScreen(
    onBuscar: (String) -> List<ResultadoReceta>,
    onGenerarCompra: (List<String>) -> Unit,
    onVolver: () -> Unit
) {

    var ingredientesTexto by remember {
        mutableStateOf("")
    }

    var resultados by remember {
        mutableStateOf<List<ResultadoReceta>>(emptyList())
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text("¿Qué puedo cocinar con lo que tengo?")

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = ingredientesTexto,
            onValueChange = {
                ingredientesTexto = it
            },
            label = {
                Text("Ejemplo: arroz, pollo, tomate")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                resultados = onBuscar(ingredientesTexto)
            }
        ) {
            Text("Buscar recetas")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {

            items(resultados) { receta ->

                Column(
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {

                    Text(text = receta.titulo)

                    Text(text = receta.descripcion)

                    Text(
                        text = "Coste: ${"%.2f".format(receta.costeTotal)} €"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (receta.ingredientesFaltantes.isEmpty()) {

                        Text(
                            text = "✅ Tienes todos los ingredientes"
                        )

                    } else {

                        Text(
                            text = "Te faltan:"
                        )

                        receta.ingredientesFaltantes.forEach {
                            Text(text = "- $it")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                onGenerarCompra(
                                    receta.ingredientesFaltantes
                                )
                            }
                        ) {
                            Text("Generar compra inteligente")
                        }

                    }

                }

            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onVolver()
            }
        ) {
            Text("Volver")
        }

    }

}