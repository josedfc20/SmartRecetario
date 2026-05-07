package com.example.smartrecetario.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import com.example.smartrecetario.utils.generarPdfReceta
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
    val context = LocalContext.current

    val ingredientes by db
        .ingredienteDao()
        .obtenerIngredientesPorReceta(receta.idReceta)
        .collectAsState(initial = emptyList())

    val costeCalculado = ingredientes.sumOf {
        it.precio * it.cantidad
    }

    // ACTUALIZAR COSTE AUTOMÁTICAMENTE
    LaunchedEffect(costeCalculado) {
        scope.launch(Dispatchers.IO) {
            db.recetaDao().actualizarCoste(
                receta.idReceta,
                costeCalculado
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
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
                    text = receta.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 25.sp,
                )
            }
        }

        // IMAGEN
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Box {

                    if (receta.imagenUrl.isNotBlank()) {
                        AsyncImage(
                            model = receta.imagenUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.3f)
                                    )
                                )
                            )
                    )

                    if (receta.videoUrl.isNotBlank()) {
                        FilledIconButton(
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    receta.videoUrl.toUri()
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                        }
                    }
                }
            }
        }

        // INFO
        item {
            Column {

                Text(
                    text = receta.descripcion,
                    fontSize = 20.sp,
                    fontStyle = FontStyle.Italic
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "⏱ ${receta.tiempoPreparacion} min",
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "💰 ${"%.2f".format(receta.costeTotal)} €",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF6D4C41),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Coste calculado automáticamente",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // BOTONES
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                FilledTonalIconButton(onClick = onAgregarIngrediente) {
                    Icon(Icons.Default.Add, null)
                }

                FilledTonalIconButton(onClick = onListaCompra) {
                    Icon(Icons.Default.ShoppingCart, null)
                }

                FilledTonalIconButton(
                    onClick = {
                        generarPdfReceta(
                            receta = receta,
                            ingredientes = ingredientes
                        )

                        Toast.makeText(
                            context,
                            "PDF guardado",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Icon(Icons.Default.PictureAsPdf, null)
                }
            }
        }

        // TÍTULO
        item {
            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            Text(
                text = "Ingredientes",
                style = MaterialTheme.typography.titleLarge,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // GRID MANUAL 4 COLUMNAS
        items(ingredientes.chunked(4)) { fila ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                fila.forEach { ingrediente ->

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(10.dp)
                        ) {

                            Text(
                                text = ingrediente.nombre,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text("${ingrediente.cantidad} ${ingrediente.unidad}")
                            Text("€ ${"%.2f".format(ingrediente.precio)}")

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                IconButton(
                                    onClick = { onEditarIngrediente(ingrediente) }
                                ) {
                                    Icon(Icons.Default.Edit, null)
                                }

                                IconButton(
                                    onClick = {
                                        scope.launch(Dispatchers.IO) {
                                            db.ingredienteDao()
                                                .eliminarIngrediente(ingrediente)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, null)
                                }
                            }
                        }
                    }
                }

                repeat(4 - fila.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}