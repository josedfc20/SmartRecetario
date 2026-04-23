package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CompraInteligenteScreen(
    ingredientesFaltantes: List<String>,
    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text("Compra inteligente")

        Spacer(modifier = Modifier.height(16.dp))

        if (ingredientesFaltantes.isEmpty()) {

            Text(
                text = "✅ No faltan ingredientes"
            )

        } else {

            Text(
                text = "Ingredientes que necesitas comprar:"
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {

                items(ingredientesFaltantes) { ingrediente ->

                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "- $ingrediente"
                        )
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