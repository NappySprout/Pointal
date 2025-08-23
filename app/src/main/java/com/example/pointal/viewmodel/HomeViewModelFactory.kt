// File: HomeViewModelFactory.kt
package com.example.pointal.viewmodel // Or the package where your HomeViewModel is

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pointal.data.HomeAppRepository // Ensure this import is correct
import com.example.pointal.viewmodel.HomeViewModel     // << ENSURE THIS IMPORT IS CORRECT (points to your HomeViewModel.kt)

@Suppress("UNCHECKED_CAST")
class HomeViewModelFactory(
    private val applicationContext: Context,
    private val repository: HomeAppRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(applicationContext, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
