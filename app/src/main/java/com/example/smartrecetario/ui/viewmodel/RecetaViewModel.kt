package com.example.smartrecetario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartrecetario.data.RecetaRepository
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RecetaViewModel(
    private val repository: RecetaRepository
) : ViewModel() {

    val recetas: Flow<List<Receta>> = repository.obtenerRecetas()

    fun eliminarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.eliminarReceta(receta)
        }
    }

    fun insertarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.insertarReceta(receta)
        }
    }

    fun actualizarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.actualizarReceta(receta)
        }
    }
}