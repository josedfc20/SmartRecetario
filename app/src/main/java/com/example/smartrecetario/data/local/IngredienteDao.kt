package com.example.smartrecetario.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.OnConflictStrategy
import com.example.smartrecetario.data.local.entity.Ingrediente
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredienteDao {

    @Query("SELECT * FROM ingredientes WHERE idReceta = :recetaId")
    fun obtenerIngredientesPorReceta(recetaId: Int): Flow<List<Ingrediente>>

    // 👇 NUEVO (IMPORTANTE)
    @Query("SELECT * FROM ingredientes WHERE idReceta = :recetaId")
    fun obtenerIngredientesPorRecetaSync(recetaId: Int): List<Ingrediente>

    @Query("SELECT * FROM ingredientes")
    suspend fun obtenerTodosLosIngredientes(): List<Ingrediente>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarIngrediente(ingrediente: Ingrediente)

    @Insert
    suspend fun insertarLista(
        ingredientes: List<Ingrediente>
    )

    @Delete
    suspend fun eliminarIngrediente(ingrediente: Ingrediente)
}