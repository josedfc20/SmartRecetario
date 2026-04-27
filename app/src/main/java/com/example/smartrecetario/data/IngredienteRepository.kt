package com.example.smartrecetario.data

import com.example.smartrecetario.data.local.IngredienteDao
import com.example.smartrecetario.data.local.entity.Ingrediente
import kotlinx.coroutines.flow.Flow

class IngredienteRepository(
    private val ingredienteDao: IngredienteDao
) {

    fun obtenerIngredientesPorReceta(
        recetaId: Int
    ): Flow<List<Ingrediente>> {
        return ingredienteDao.obtenerIngredientesPorReceta(recetaId)
    }

    suspend fun obtenerTodosLosIngredientes(): List<Ingrediente> {
        return ingredienteDao.obtenerTodosLosIngredientes()
    }

    suspend fun insertarIngrediente(
        ingrediente: Ingrediente
    ) {
        ingredienteDao.insertarIngrediente(ingrediente)
    }

    suspend fun insertarLista(
        ingredientes: List<Ingrediente>
    ) {
        ingredienteDao.insertarLista(ingredientes)
    }

    suspend fun eliminarIngrediente(
        ingrediente: Ingrediente
    ) {
        ingredienteDao.eliminarIngrediente(ingrediente)
    }
}