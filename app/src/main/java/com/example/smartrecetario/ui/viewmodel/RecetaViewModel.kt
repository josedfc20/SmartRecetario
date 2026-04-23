package com.example.smartrecetario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartrecetario.data.RecetaRepository
import com.example.smartrecetario.data.local.entity.Receta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RecetaViewModel(
    private val repository: RecetaRepository
) : ViewModel() {

    val recetas: Flow<List<Receta>> =
        repository.obtenerTodas()

    fun insertarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.insertarReceta(receta)
        }
    }

    fun eliminarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.eliminarReceta(receta)
        }
    }

    fun actualizarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.actualizarReceta(receta)
        }
    }
}

class RecetaViewModelFactory(
    private val repository: RecetaRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                RecetaViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return RecetaViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}