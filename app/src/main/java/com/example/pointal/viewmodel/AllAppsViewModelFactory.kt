// File: AllAppsViewModelFactory.kt
package com.example.pointal.viewmodel // Or the package where your AllAppsViewModel is

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pointal.viewmodel.AllAppsViewModel    // << ENSURE THIS IMPORT IS CORRECT (points to your AllAppsViewModel.kt)

@Suppress("UNCHECKED_CAST")
class AllAppsViewModelFactory(
    private val applicationContext: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AllAppsViewModel::class.java)) {
            return AllAppsViewModel(applicationContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}