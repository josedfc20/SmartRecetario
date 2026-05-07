package com.example.smartrecetario

import com.example.smartrecetario.utils.calcularCosteTotal
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculoCosteTest {

    @Test
    fun calcularCosteTotal_correcto() {

        val ingredientes = listOf(
            2.0 to 0.5,  // 1.0
            4.0 to 0.25, // 1.0
            3.0 to 0.5   // 1.5
        )

        val resultado = calcularCosteTotal(ingredientes)

        assertEquals(3.5, resultado, 0.01)
    }
}