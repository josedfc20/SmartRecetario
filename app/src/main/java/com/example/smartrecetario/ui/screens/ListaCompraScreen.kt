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
import com.example.smartrecetario.data.local.entity.Ingrediente

@Composable
fun ListaCompraScreen(
    ingredientes: List<Ingrediente>,
    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text("Lista de compra automática")

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {

            items(ingredientes) { ingrediente ->

                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {

                    Text(
                        text = ingrediente.nombre
                    )

                    Text(
                        text = "Cantidad: ${ingrediente.cantidad} ${ingrediente.unidad}"
                    )

                    Text(
                        text = "Coste estimado: ${"%.2f".format(ingrediente.precio)} €"
                    )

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