package com.example.smartrecetario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smartrecetario.data.RecetaRepository

@Suppress("UNCHECKED_CAST")
class RecetaViewModelFactory(
    private val repository: RecetaRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RecetaViewModel(repository) as T
    }
}