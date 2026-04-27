package com.example.smartrecetario.data

import com.example.smartrecetario.data.local.RecetaDao
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.flow.Flow

class RecetaRepository(
    private val recetaDao: RecetaDao
) {

    fun obtenerTodas(): Flow<List<Receta>> {
        return recetaDao.obtenerTodas()
    }

    suspend fun insertarReceta(receta: Receta) {
        recetaDao.insertarReceta(receta)
    }

    suspend fun eliminarReceta(receta: Receta) {
        recetaDao.eliminar(receta)
    }

    suspend fun actualizarReceta(receta: Receta) {
        recetaDao.actualizar(receta)
    }

    suspend fun obtenerPorPresupuesto(
        presupuesto: Double
    ): List<Receta> {
        return recetaDao.obtenerRecetasPorPresupuesto(
            presupuesto
        )
    }

    suspend fun actualizarCoste(
        id: Int,
        coste: Double
    ) {
        recetaDao.actualizarCoste(id, coste)
    }

    suspend fun obtenerFavoritas(): List<Receta> {
        return recetaDao.obtenerFavoritas()
    }
}