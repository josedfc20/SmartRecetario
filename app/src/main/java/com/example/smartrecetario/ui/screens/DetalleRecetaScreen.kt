package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun DetalleRecetaScreen(
    receta: Receta,
    db: AppDatabase,
    onVolver: () -> Unit,
    onAgregarIngrediente: () -> Unit,
    onEditarIngrediente: (Ingrediente) -> Unit,
    onListaCompra: () -> Unit
) {

    val scope = rememberCoroutineScope()

    val ingredientes by db
        .ingredienteDao()
        .obtenerIngredientesPorReceta(receta.idReceta)
        .collectAsState(initial = emptyList())

    val costeCalculado = ingredientes.sumOf {
        it.precio * it.cantidad
    }

    LaunchedEffect(costeCalculado) {
        scope.launch(Dispatchers.IO) {
            db.recetaDao().actualizarCoste(receta.idReceta, costeCalculado)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text(text = receta.titulo)

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = receta.descripcion)

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = "Tiempo preparación: ${receta.tiempoPreparacion} min")

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Coste total: ${"%.2f".format(costeCalculado)} €")

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Ingredientes")

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {

            items(ingredientes) { ingrediente ->

                val costeIngrediente =
                    ingrediente.precio * ingrediente.cantidad

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {

                    // 🔹 Nombre
                    Text(text = ingrediente.nombre)

                    // 🔥 Cantidad + unidad
                    Text(text = "Cantidad: ${ingrediente.cantidad} ${ingrediente.unidad}")

                    // 🔥 Coste
                    Text(
                        text = "Coste: ${"%.2f".format(costeIngrediente)} €"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { onEditarIngrediente(ingrediente) }
                    ) {
                        Text("Editar")
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                db.ingredienteDao().eliminarIngrediente(ingrediente)
                            }
                        }
                    ) {
                        Text("Eliminar")
                    }

                }

            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onAgregarIngrediente) {
            Text("Añadir ingrediente")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onVolver) {
            Text("Volver")
        }

    }
}