package com.example.smartrecetario

import com.example.smartrecetario.data.local.entity.Receta
import com.example.smartrecetario.utils.filtrarPorPresupuesto
import org.junit.Assert.assertEquals
import org.junit.Test

class FiltroPresupuestoTest {

    @Test
    fun filtrarRecetas_porPresupuesto() {

        val recetas = listOf(

            Receta(
                idReceta = 1,
                titulo = "Pasta",
                descripcion = "",
                tiempoPreparacion = 20,
                costeTotal = 3.0,
                esFavorita = false,
                imagenUrl = "",
                videoUrl = "",
                idCategoria = 1
            ),

            Receta(
                idReceta = 2,
                titulo = "Carne",
                descripcion = "",
                tiempoPreparacion = 40,
                costeTotal = 10.0,
                esFavorita = false,
                imagenUrl = "",
                videoUrl = "",
                idCategoria = 1
            ),

            Receta(
                idReceta = 3,
                titulo = "Ensalada",
                descripcion = "",
                tiempoPreparacion = 15,
                costeTotal = 2.0,
                esFavorita = false,
                imagenUrl = "",
                videoUrl = "",
                idCategoria = 1
            )
        )

        val resultado = filtrarPorPresupuesto(recetas, 5.0)

        assertEquals(2, resultado.size)
    }
}