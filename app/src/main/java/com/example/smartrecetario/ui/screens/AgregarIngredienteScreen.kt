package com.example.smartrecetario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartrecetario.data.local.entity.Ingrediente

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarIngredienteScreen(
    idReceta: Int,
    ingredienteExistente: Ingrediente? = null,
    onGuardar: (Ingrediente) -> Unit,
    onVolver: () -> Unit
) {

    var nombre by remember {
        mutableStateOf(ingredienteExistente?.nombre ?: "")
    }

    var cantidad by remember {
        mutableStateOf(ingredienteExistente?.cantidad?.toString() ?: "")
    }

    var unidad by remember {
        mutableStateOf(ingredienteExistente?.unidad ?: "kg")
    }

    var precio by remember {
        mutableStateOf(ingredienteExistente?.precio?.toString() ?: "")
    }

    // 🔥 errores
    var error by remember {
        mutableStateOf<String?>(null)
    }

    // 🔥 dropdown
    var expanded by remember {
        mutableStateOf(false)
    }

    val unidades = listOf("kg", "l", "ud")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {

        // 🔥 HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver"
                )
            }

            Text(
                text = if (ingredienteExistente == null)
                    "Añadir ingrediente"
                else
                    "Editar ingrediente",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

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

                    // 🔥 NOMBRE
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            error = null
                        },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 🔥 CANTIDAD
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = {
                            cantidad = it
                            error = null
                        },
                        label = { Text("Cantidad") },
                        placeholder = { Text("Ej: 0.5") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 🔥 UNIDAD DESPLEGABLE
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = {
                            expanded = !expanded
                        }
                    ) {

                        OutlinedTextField(
                            value = unidad,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unidad") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                            },
                            modifier = Modifier
                                .menuAnchor(
                                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                    enabled = true
                                )
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            unidades.forEach { opcion ->

                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        unidad = opcion
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 🔥 PRECIO
                    OutlinedTextField(
                        value = precio,
                        onValueChange = {
                            precio = it
                            error = null
                        },
                        label = { Text("Precio (€)") },
                        placeholder = { Text("Ej: 2.50") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 🔥 ERROR
                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔥 BOTONES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                TextButton(
                    onClick = onVolver
                ) {
                    Text(
                        "Cancelar",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Button(
                    onClick = {

                        val cantidadDouble =
                            cantidad.toDoubleOrNull()

                        val precioDouble =
                            precio.toDoubleOrNull()

                        when {

                            nombre.isBlank() -> {
                                error = "Introduce un nombre"
                            }

                            cantidadDouble == null -> {
                                error = "Cantidad inválida"
                            }

                            precioDouble == null -> {
                                error = "Precio inválido"
                            }

                            else -> {

                                val ingrediente = Ingrediente(
                                    idIngrediente = ingredienteExistente?.idIngrediente ?: 0,
                                    nombre = nombre,
                                    cantidad = cantidadDouble,
                                    unidad = unidad,
                                    precio = precioDouble,
                                    idReceta = idReceta
                                )

                                onGuardar(ingrediente)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Guardar")
                }
            }
        }
    }
}