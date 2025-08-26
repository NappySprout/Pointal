package com.example.pointal.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import android.os.Process
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pointal.data.AppInfo
import com.example.pointal.data.HomeAppRepository
import com.example.pointal.ui.components.AppContextMenu
import com.example.pointal.ui.components.ScrollableAppList
import com.example.pointal.ui.gesture.launcherGestures
import com.example.pointal.ui.theme.Dimensions
import com.example.pointal.viewmodel.AllAppsViewModel
import com.example.pointal.viewmodel.AllAppsViewModelFactory
import com.example.pointal.viewmodel.ContextMenuViewModel
import com.example.pointal.viewmodel.CurrentViewViewModel
import com.example.pointal.viewmodel.HomeViewModel
import com.example.pointal.viewmodel.HomeViewModelFactory

/**
 * All Apps View - displays all installed apps with search functionality
 * Neo-brutalist design: minimal, functional, no decorations
 * 
 * This is a stateless component - all state is managed by LauncherMasterView
 */
@Composable
fun AllAppsView(
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current // Used for app.launch and app.openInfo/uninstall
    val applicationContext = context.applicationContext

    val allAppsViewModel: AllAppsViewModel = viewModel(
        factory = AllAppsViewModelFactory(applicationContext)
    )

    val filteredAllApps by allAppsViewModel.filteredApps.collectAsStateWithLifecycle() // Renamed for clarity
    val allAppsCurrentPage by allAppsViewModel.allAppsCurrentPage.collectAsStateWithLifecycle()
    val maxAllAppsPages by allAppsViewModel.maxAllAppsPages.collectAsStateWithLifecycle()
    val searchQuery by allAppsViewModel.searchQuery.collectAsStateWithLifecycle()

    // === Lifecycle-Based App Refresh (Calls ViewModel methods) ===
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, allAppsViewModel) { // Keys ensure effect restarts if these change
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                allAppsViewModel.refreshAllApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val onSearchQueryChange = { query: String -> allAppsViewModel.onSearchQueryChange(query) }

    val contextMenuViewModel: ContextMenuViewModel = viewModel();
    val contextMenuVisible = contextMenuViewModel.isVisible;
    val contextMenuApp = contextMenuViewModel.app;
    val hideContextMenu = contextMenuViewModel::hideContextMenu;
    val showContextMenu = contextMenuViewModel::showContextMenu;

    val currentViewViewModel: CurrentViewViewModel = viewModel();
    val currentView = currentViewViewModel.currentView;
    val onNavigateToHome = {currentViewViewModel.navigateTo(LauncherView.HOME)};

    val onAppLongPress = { app: AppInfo -> showContextMenu(app) }

    val homeAppRepository = remember<HomeAppRepository> { // Remember the repository
        HomeAppRepository.create(applicationContext)
    }
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            applicationContext,
            homeAppRepository
        )
    )


    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White) // Assuming Color.White is desired
            .then(
                Modifier.launcherGestures(
                    onPageUp = {
                        allAppsViewModel.setAllAppsPage(allAppsCurrentPage - 1)
                    },
                    onPageDown = {
                        allAppsViewModel.setAllAppsPage(allAppsCurrentPage + 1)
                    },
                    onNavigateLeft = { onNavigateToHome() },
                    onNavigateRight = {},
                )
            )
    ){
        Column(
            modifier = modifier.fillMaxWidth()
        ) {
            // Search TextField - minimal styling
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimensions.AppItemPadding),
                textStyle = TextStyle(
                    fontSize = Dimensions.AppTextSize,
                    color = Color.Black
                ),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            // App List
            ScrollableAppList(
                apps = filteredAllApps,
                currentPage = allAppsCurrentPage,
                onAppClick = onAppClick,
                onAppLongPress = onAppLongPress,
                modifier = Modifier.weight(1f)
            )

            // Pagination indicator - only show if more than 1 page
            if (maxAllAppsPages > 0) {
                Text(
                    text = "${allAppsCurrentPage + 1} / ${maxAllAppsPages + 1}",
                    fontSize = Dimensions.PaginationTextSize,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimensions.PaginationPadding)
                )
            }
        }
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
                        app = contextMenuApp, // contextMenuApp is guaranteed non-null here
                        actions = listOf("App Info", "Add to Home", "Uninstall"),
                        onAction = { action ->
                            val appToActOn = contextMenuApp // Re-assert non-null for safety, though already checked
                            when (action) {
                                "App Info" -> appToActOn.openAppInfo(context) // Needs Context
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