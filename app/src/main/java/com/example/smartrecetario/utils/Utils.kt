package com.example.smartrecetario.utils

import com.example.smartrecetario.data.local.entity.Receta

fun calcularCosteTotal(
    ingredientes: List<Pair<Double, Double>>
): Double {

    return ingredientes.sumOf {
        it.first * it.second
    }
}

fun filtrarPorPresupuesto(
    recetas: List<Receta>,
    presupuesto: Double
): List<Receta> {

    return recetas.filter {
        it.costeTotal <= presupuesto
    }
}

fun coincideIngrediente(
    ingredientesReceta: List<String>,
    ingredientesUsuario: List<String>
): Boolean {

    return ingredientesReceta.any { ingrediente ->
        ingredientesUsuario.any { palabra ->
            ingrediente.lowercase().contains(
                palabra.lowercase()
            )
        }
    }
}