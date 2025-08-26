package com.example.pointal.viewmodel // Or your preferred ViewModel package

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pointal.ui.LauncherView // Assuming LauncherView is in this package

class CurrentViewViewModel : ViewModel() {
    var currentView: LauncherView by mutableStateOf(LauncherView.ALL_APPS) // Default view
        private set // Setter is private, only changeable via method

    fun navigateTo(view: LauncherView) {
        currentView = view
    }
}