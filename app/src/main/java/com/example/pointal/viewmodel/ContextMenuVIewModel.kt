package com.example.pointal.viewmodel // Or your preferred ViewModel package

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pointal.data.AppInfo // Make sure this import is correct

class ContextMenuViewModel : ViewModel() {
    var isVisible: Boolean by mutableStateOf(false)
        private set // The setter is private to this ViewModel, getter is public

    var app: AppInfo? by mutableStateOf<AppInfo?>(null)
        private set // The setter is private to this ViewModel, getter is public

    fun showContextMenu(selectedApp: AppInfo) {
        app = selectedApp
        isVisible = true
    }

    fun hideContextMenu() {
        isVisible = false
        app = null // Important to clear the app
    }
}
