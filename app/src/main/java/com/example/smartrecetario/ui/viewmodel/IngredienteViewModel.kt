package com.example.smartrecetario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartrecetario.data.IngredienteRepository
import com.example.smartrecetario.data.local.entity.Ingrediente
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class IngredienteViewModel(
    private val repository: IngredienteRepository
) : ViewModel() {

    fun obtenerIngredientesPorReceta(
        recetaId: Int
    ): Flow<List<Ingrediente>> {
        return repository.obtenerIngredientesPorReceta(recetaId)
    }

    fun insertarIngrediente(
        ingrediente: Ingrediente
    ) {
        viewModelScope.launch {
            repository.insertarIngrediente(ingrediente)
        }
    }

    fun eliminarIngrediente(
        ingrediente: Ingrediente
    ) {
        viewModelScope.launch {
            repository.eliminarIngrediente(ingrediente)
        }
    }

    suspend fun obtenerTodosLosIngredientes(): List<Ingrediente> {
        return repository.obtenerTodosLosIngredientes()
    }
}

class IngredienteViewModelFactory(
    private val repository: IngredienteRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                IngredienteViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return IngredienteViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}