package com.example.pointal.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import android.os.Process
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.pointal.viewmodel.ContextMenuViewModel
import com.example.pointal.viewmodel.CurrentViewViewModel
import com.example.pointal.viewmodel.HomeViewModel
import com.example.pointal.viewmodel.HomeViewModelFactory

/**
 * Home View - displays home screen apps with empty state handling
 * Neo-brutalist design: minimal, functional, no decorations
 * 
 * This is a stateless component - all state is managed by LauncherMasterView
 */
@Composable
fun HomeView(
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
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

    val homeApps by homeViewModel.homeApps.collectAsStateWithLifecycle()
    val homeCurrentPage by homeViewModel.homeCurrentPage.collectAsStateWithLifecycle()
    val maxHomePages by homeViewModel.maxHomePages.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, homeViewModel) { // Keys ensure effect restarts if these change
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                homeViewModel.refreshHomeApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val contextMenuViewModel: ContextMenuViewModel = viewModel();
    val contextMenuVisible = contextMenuViewModel.isVisible;
    val contextMenuApp = contextMenuViewModel.app;
    val hideContextMenu = contextMenuViewModel::hideContextMenu;
    val showContextMenu = contextMenuViewModel::showContextMenu;

    val currentViewViewModel: CurrentViewViewModel = viewModel();
    val currentView = currentViewViewModel.currentView;
    val onNavigateToAllApps = {currentViewViewModel.navigateTo(LauncherView.ALL_APPS)};

    val onAppLongPress = { app: AppInfo -> showContextMenu(app) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White) // Assuming Color.White is desired
            .then(
                Modifier.launcherGestures(
                    onPageUp = {
                        homeViewModel.setHomePage(homeCurrentPage - 1)
                    },
                    onPageDown = {
                        homeViewModel.setHomePage(homeCurrentPage + 1)
                    },
                    onNavigateLeft = { },
                    onNavigateRight = { onNavigateToAllApps() }
                )
            )
    ){
        if (homeApps.isEmpty()) {
            // Empty state: centered message when no home apps exist
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No apps added to home",
                    fontSize = Dimensions.AppTextSize,
                    color = Color.Black
                )
            }
        } else {
            // Display home apps using ScrollableAppList with pagination
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                ScrollableAppList(
                    apps = homeApps,
                    currentPage = homeCurrentPage,
                    onAppClick = onAppClick,
                    onAppLongPress = onAppLongPress,
                    modifier = Modifier.weight(1f)
                )

                // Pagination indicator - only show if more than 1 page
                if (maxHomePages > 0) {
                    Text(
                        text = "${homeCurrentPage + 1} / ${maxHomePages + 1}",
                        fontSize = Dimensions.PaginationTextSize,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimensions.PaginationPadding)
                    )
                }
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
                        actions = listOf("App Info", "Remove from Home"),
                        onAction = { action ->
                            val appToActOn = contextMenuApp // Re-assert non-null for safety, though already checked
                            when (action) {
                                "App Info" -> appToActOn.openAppInfo(context) // Needs Context
                                "Remove from Home" -> homeViewModel.removeAppFromHome(appToActOn)
                            }
                            hideContextMenu() // Dismiss after action
                        }
                    )
                }
            }
        }

    }
}