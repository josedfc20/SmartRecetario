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
import coil.compose.AsyncImage
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.smartrecetario.utils.generarPdfReceta
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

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

    val context = LocalContext.current

    val ingredientes by db
        .ingredienteDao()
        .obtenerIngredientesPorReceta(receta.idReceta)
        .collectAsState(initial = emptyList())

    val costeCalculado = ingredientes.sumOf {
        it.precio
    }

    LaunchedEffect(costeCalculado) {
        scope.launch(Dispatchers.IO) {
            db.recetaDao().actualizarCoste(
                receta.idReceta,
                costeCalculado
            )
        }
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        // NUEVO → Imagen grande
        if (receta.imagenUrl.isNotBlank()) {

            AsyncImage(
                model = receta.imagenUrl,
                contentDescription = receta.titulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(text = receta.titulo)

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = receta.descripcion)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Tiempo preparación: ${receta.tiempoPreparacion} min"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Coste total: ${"%.2f".format(costeCalculado)} €"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Ingredientes")

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(ingredientes) { ingrediente ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {

                    Text(text = ingrediente.nombre)

                    Text(
                        text = "Cantidad: ${ingrediente.cantidad} ${ingrediente.unidad}"
                    )

                    Text(
                        text = "Coste estimado: ${"%.2f".format(ingrediente.precio)} €"
                    )

                    Button(
                        onClick = {
                            onEditarIngrediente(ingrediente)
                        }
                    ) {
                        Text("Editar")
                    }

                    Button(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                db.ingredienteDao()
                                    .eliminarIngrediente(ingrediente)
                            }
                        }
                    ) {
                        Text("Eliminar")
                    }

                }

            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAgregarIngrediente
        ) {
            Text("Añadir ingrediente")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onListaCompra
        ) {
            Text("Generar lista de compra")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {

                val archivo = generarPdfReceta(
                    context = context,
                    receta = receta,
                    ingredientes = ingredientes
                )

                Toast.makeText(
                    context,
                    "PDF guardado en: ${archivo.name}",
                    Toast.LENGTH_LONG
                ).show()
            }
        ) {
            Text("Exportar PDF")
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (receta.videoUrl.isNotBlank()) {

            Button(
                onClick = {

                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(receta.videoUrl)
                    )

                    context.startActivity(intent)
                }
            ) {
                Text("▶ Ver vídeo receta")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onVolver
        ) {
            Text("Volver")
        }

    }

}