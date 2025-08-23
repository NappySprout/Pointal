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
import com.example.pointal.viewmodel.HomeViewModel
// If they are in the same 'ui' package, direct use is fine.

@Composable
fun LauncherMasterView(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current // Used for app.launch and app.openInfo/uninstall
    val applicationContext = context.applicationContext

    val homeAppRepository = remember<HomeAppRepository> { // Remember the repository
        HomeAppRepository.create(applicationContext)
    }
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            applicationContext,
            homeAppRepository
        )
    )
    val allAppsViewModel: AllAppsViewModel = viewModel(
        factory = AllAppsViewModelFactory(applicationContext)
    )

    // --- State remaining in LauncherMasterView (UI Navigation & Context Menu) ---
    var currentView by remember { mutableStateOf(LauncherView.ALL_APPS) }
    var contextMenuVisible by remember { mutableStateOf(false) }
    var contextMenuApp by remember { mutableStateOf<AppInfo?>(null) }

    fun showContextMenu(app: AppInfo) {
        contextMenuApp = app
        contextMenuVisible = true
    }

    fun hideContextMenu() {
        contextMenuVisible = false
        contextMenuApp = null // Important to clear the app
    }

    // --- Collect State from ViewModels ---
    val homeApps by homeViewModel.homeApps.collectAsStateWithLifecycle()
    val homeCurrentPage by homeViewModel.homeCurrentPage.collectAsStateWithLifecycle()
    val maxHomePages by homeViewModel.maxHomePages.collectAsStateWithLifecycle()

    val filteredAllApps by allAppsViewModel.filteredApps.collectAsStateWithLifecycle() // Renamed for clarity
    val allAppsCurrentPage by allAppsViewModel.allAppsCurrentPage.collectAsStateWithLifecycle()
    val maxAllAppsPages by allAppsViewModel.maxAllAppsPages.collectAsStateWithLifecycle()
    val searchQuery by allAppsViewModel.searchQuery.collectAsStateWithLifecycle()

    // === Lifecycle-Based App Refresh (Calls ViewModel methods) ===
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, homeViewModel, allAppsViewModel) { // Keys ensure effect restarts if these change
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                homeViewModel.refreshHomeApps()
                allAppsViewModel.refreshAllApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White) // Assuming Color.White is desired
            .then(
                if (!contextMenuVisible) {
                    Modifier.launcherGestures(
                        onPageUp = {
                            when (currentView) {
                                LauncherView.HOME -> homeViewModel.setHomePage(homeCurrentPage - 1)
                                LauncherView.ALL_APPS -> allAppsViewModel.setAllAppsPage(
                                    allAppsCurrentPage - 1
                                )
                            }
                        },
                        onPageDown = {
                            when (currentView) {
                                LauncherView.HOME -> homeViewModel.setHomePage(homeCurrentPage + 1)
                                LauncherView.ALL_APPS -> allAppsViewModel.setAllAppsPage(
                                    allAppsCurrentPage + 1
                                )
                            }
                        },
                        onNavigateLeft = { currentView = LauncherView.HOME },
                        onNavigateRight = { currentView = LauncherView.ALL_APPS }
                    )
                } else {
                    Modifier // Gestures disabled when context menu is visible
                }
            )
    ) {
        // === View Rendering ===
        when (currentView) {
            LauncherView.HOME -> {
                HomeView(
                    apps = homeApps,
                    currentPage = homeCurrentPage,
                    maxPages = maxHomePages,
                    onAppClick = { app -> app.launch(context) }, // app.launch needs Context
                    onAppLongPress = { app -> showContextMenu(app) }
                )
            }
            LauncherView.ALL_APPS -> {
                AllAppsView(
                    apps = filteredAllApps, // Use the collected filtered list
                    currentPage = allAppsCurrentPage,
                    maxPages = maxAllAppsPages,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { query -> allAppsViewModel.onSearchQueryChange(query) },
                    onAppClick = { app -> app.launch(context) }, // app.launch needs Context
                    onAppLongPress = { app -> showContextMenu(app) }
                )
            }
        }

        // === Context Menu Overlay ===
        if (contextMenuVisible && contextMenuApp != null) {
            // Background overlay to handle tap-outside dismissal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)) // Added a semi-transparent background
                    .clickable { hideContextMenu() }
            ) {
                // Context menu positioned at bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clickable(onClick = {}, enabled = true) // Crucial: Prevents click on menu from dismissing it
                ) {
                    AppContextMenu(
                        app = contextMenuApp!!, // contextMenuApp is guaranteed non-null here
                        actions = when (currentView) {
                            LauncherView.HOME -> listOf("App Info", "Remove from Home")
                            LauncherView.ALL_APPS -> listOf("App Info", "Add to Home", "Uninstall")
                        },
                        onAction = { action ->
                            val appToActOn = contextMenuApp!! // Re-assert non-null for safety, though already checked
                            when (action) {
                                "App Info" -> appToActOn.openAppInfo(context) // Needs Context
                                "Remove from Home" -> homeViewModel.removeAppFromHome(appToActOn)
                                "Add to Home" -> homeViewModel.addAppToHome(appToActOn)
                                "Uninstall" -> {
                                    homeViewModel.ensureRemovedFromHome(appToActOn) // Remove from home data
                                    appToActOn.uninstall(context) // Actual uninstall intent, needs Context
                                }
                            }
                            hideContextMenu() // Dismiss after action
                        }
                    )
                }
            }
        }
    }
}
