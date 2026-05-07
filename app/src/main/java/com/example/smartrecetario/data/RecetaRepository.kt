package com.example.smartrecetario.data

import com.example.smartrecetario.data.local.RecetaDao
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.flow.Flow

class RecetaRepository(
    private val recetaDao: RecetaDao
) {

    fun obtenerRecetas(): Flow<List<Receta>> {
        return recetaDao.obtenerRecetas()
    }

    suspend fun eliminarReceta(receta: Receta) {
        recetaDao.eliminarReceta(receta)
    }

    suspend fun actualizarReceta(receta: Receta) {
        recetaDao.actualizarReceta(receta)
    }

    suspend fun insertarReceta(receta: Receta) {
        recetaDao.insertarReceta(receta)
    }
}