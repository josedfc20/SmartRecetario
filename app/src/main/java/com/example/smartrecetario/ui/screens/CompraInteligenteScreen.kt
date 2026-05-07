package com.example.smartrecetario.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CompraInteligenteScreen(
    ingredientesFaltantes: List<String>,
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    // Lista limpia
    val lista = ingredientesFaltantes
        .distinct()
        .sorted()

    // Estado checkboxes
    val estados = remember {
        mutableStateMapOf<String, Boolean>()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // 🔝 HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }

            Text(
                text = "🛒 Compra inteligente",
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (lista.isEmpty()) {

            Text("✅ No necesitas comprar nada")

        } else {

            Text("Total: ${lista.size} ingredientes")

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN COMPARTIR (CORREGIDO)
            Button(
                onClick = {

                    val seleccionados = lista.filter {
                        estados[it] == true
                    }

                    if (seleccionados.isEmpty()) {
                        println("Selecciona al menos un ingrediente")
                    } else {
                        compartirLista(context, seleccionados)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📤 Compartir lista")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🛒 LISTA
            LazyColumn {

                items(lista) { ingrediente ->

                    val checked = estados[ingrediente] ?: false

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Row {

                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    estados[ingrediente] = it
                                }
                            )

                            Text(
                                text = ingrediente,
                                textDecoration = if (checked)
                                    TextDecoration.LineThrough
                                else
                                    TextDecoration.None
                            )
                        }
                    }
                }
            }
        }
    }
}

// FUNCIÓN COMPARTIR
fun compartirLista(context: Context, lista: List<String>) {

    val texto = buildString {
        append("🛒 Lista de la compra:\n\n")
        lista.forEach {
            append("• $it\n")
        }
    }

    val intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, texto)
        type = "text/plain"
    }

    context.startActivity(
        Intent.createChooser(intent, "Compartir lista")
    )
}