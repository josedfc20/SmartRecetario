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

@Composable
fun RecomendacionInteligenteScreen(
    onBuscar: (Double, String) -> List<ResultadoReceta>,
    onVolver: () -> Unit
) {

    var presupuesto by remember {
        mutableStateOf("")
    }

    var ingredientes by remember {
        mutableStateOf("")
    }

    var resultados by remember {
        mutableStateOf<List<ResultadoReceta>>(emptyList())
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text("Recomendación inteligente")

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = presupuesto,
            onValueChange = {
                presupuesto = it
            },
            label = {
                Text("Presupuesto máximo (€)")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = ingredientes,
            onValueChange = {
                ingredientes = it
            },
            label = {
                Text("Ejemplo: arroz, pollo")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                val valor = presupuesto.toDoubleOrNull() ?: 0.0

                resultados = onBuscar(
                    valor,
                    ingredientes
                )
            }
        ) {
            Text("Buscar recomendación")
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

                    if (receta.ingredientesFaltantes.isEmpty()) {

                        Text(
                            text = "✅ Tienes todos los ingredientes"
                        )

                    } else {

                        Text("Te faltan:")

                        receta.ingredientesFaltantes.forEach {
                            Text(text = "- $it")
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