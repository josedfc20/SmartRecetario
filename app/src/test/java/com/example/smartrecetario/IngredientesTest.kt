package com.example.smartrecetario

import com.example.smartrecetario.utils.coincideIngrediente
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class IngredientesTest {

    @Test
    fun coincideIngrediente_true() {

        val receta = listOf("arroz", "pollo")
        val usuario = listOf("pollo")

        val resultado = coincideIngrediente(receta, usuario)

        assertTrue(resultado)
    }

    @Test
    fun coincideIngrediente_false() {

        val receta = listOf("arroz", "pollo")
        val usuario = listOf("pescado")

        val resultado = coincideIngrediente(receta, usuario)

        assertFalse(resultado)
    }
}