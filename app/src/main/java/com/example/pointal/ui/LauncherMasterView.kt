package com.example.pointal.ui

// Standard Android & Jetpack Compose imports
import android.content.Context // For HomeAppRepository instantiation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
// import androidx.compose.runtime.rememberCoroutineScope // Only needed if any direct coroutine launches remain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pointal.data.AppInfo // For contextMenuApp type
import com.example.pointal.data.HomeAppRepository // For factory instantiation
import com.example.pointal.ui.components.AppContextMenu
import com.example.pointal.ui.gesture.launcherGestures
// Dependency for collectAsStateWithLifecycle:
// implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Make sure these factory imports are correct based on your file structure
import com.example.pointal.viewmodel.AllAppsViewModelFactory
import com.example.pointal.viewmodel.HomeViewModelFactory
import com.example.pointal.viewmodel.AllAppsViewModel
import com.example.pointal.viewmodel.CurrentViewViewModel
import com.example.pointal.viewmodel.HomeViewModel
// If they are in the same 'ui' package, direct use is fine.

@Composable
fun LauncherMasterView(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current // Used for app.launch and app.openInfo/uninstall
    // --- State remaining in LauncherMasterView (UI Navigation & Context Menu) ---
    val currentViewViewModel: CurrentViewViewModel = viewModel();
    val currentView = currentViewViewModel.currentView;

        when (currentView) {
            LauncherView.HOME -> {
                HomeView(
                    onAppClick = { app -> app.launch(context) }, // app.launch needs Context
                )
            }
            LauncherView.ALL_APPS -> {
                AllAppsView(
                    onAppClick = { app -> app.launch(context) }, // app.launch needs Context
                )
            }
        }

}
