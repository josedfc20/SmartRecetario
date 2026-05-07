package com.example.smartrecetario.data.local

import androidx.room.*
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {

    // INSERTAR
    @Insert
    suspend fun insertarReceta(receta: Receta): Long

    // OBTENER TODAS (flow para UI)
    @Query("SELECT * FROM recetas")
    fun obtenerRecetas(): Flow<List<Receta>>

    @Query("SELECT COUNT(*) FROM recetas")
    suspend fun contarRecetas(): Int

    // FILTRO POR PRESUPUESTO
    @Query("SELECT * FROM recetas WHERE costeTotal <= :presupuesto")
    suspend fun obtenerRecetasPorPresupuesto(
        presupuesto: Double
    ): List<Receta>

    // FAVORITAS
    @Query("SELECT * FROM recetas WHERE esFavorita = 1")
    suspend fun obtenerFavoritas(): List<Receta>

    // ACTUALIZAR COSTE
    @Query("UPDATE recetas SET costeTotal = :coste WHERE idReceta = :id")
    suspend fun actualizarCoste(
        id: Int,
        coste: Double
    )

    // ELIMINAR
    @Delete
    suspend fun eliminarReceta(receta: Receta)

    // ACTUALIZAR
    @Update
    suspend fun actualizarReceta(receta: Receta)
}