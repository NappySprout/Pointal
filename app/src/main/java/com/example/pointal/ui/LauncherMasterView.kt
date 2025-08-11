package com.example.pointal.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.pointal.data.AppInfo
import com.example.pointal.data.getAllLaunchableApps
import com.example.pointal.ui.components.ScrollableAppList
import com.example.pointal.ui.gesture.launcherGestures
import com.example.pointal.ui.theme.Dimensions
import kotlin.math.max
import kotlin.math.min

/**
 * Master container for the entire launcher experience
 * Manages navigation, state, gestures, and lifecycle for Home and AllApps views
 * 
 * Features:
 * - Vertical-first gesture system for pagination and navigation
 * - State persistence per view (Home/AllApps maintain separate page positions)
 * - Lifecycle-aware app refresh (updates when returning from Play Store)
 * - Search functionality with automatic page reset
 */
@Composable
fun LauncherMasterView(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    var currentView by remember { mutableStateOf(LauncherView.HOME) }
    
    // === Pagination States (preserved per view) ===
    var homeCurrentPage by remember { mutableStateOf(0) }
    var allAppsCurrentPage by remember { mutableStateOf(0) }
    
    // === Search State ===
    var searchQuery by remember { mutableStateOf("") }
    
    // === App Data States (refreshable) ===
    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var homeApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    
    // === Derived States ===
    // Filter apps based on search query
    val filteredApps = if (searchQuery.isEmpty()) allApps 
                      else allApps.filter { it.appName.contains(searchQuery, ignoreCase = true) }
    
    // Calculate pagination bounds
    val maxHomePages = if (homeApps.isEmpty()) 0 
                      else (homeApps.size - 1) / Dimensions.ItemsPerPage
    val maxAllAppsPages = if (filteredApps.isEmpty()) 0 
                         else (filteredApps.size - 1) / Dimensions.ItemsPerPage
    
    // === Lifecycle-Based App Refresh ===
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshTrigger by remember { mutableStateOf(0) }
    
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                // Trigger refresh when returning to launcher (e.g., from Play Store)
                refreshTrigger++
            }
        })
    }
    
    // === App Data Loading ===
    LaunchedEffect(refreshTrigger) {
        // Load app lists (triggers on initial load and lifecycle refresh)
        allApps = getAllLaunchableApps(context)
        // TODO: homeApps = getHomeApps() // Will be implemented with database integration
        homeApps = emptyList() // Placeholder until HomeView is implemented
    }
    
    // === Search Reset Logic ===
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotEmpty()) {
            // Reset to first page when search query changes
            allAppsCurrentPage = 0
        }
        // When search is cleared, allAppsCurrentPage retains its previous value
    }
    
    // === Main Gesture Container ===
    Box(
        modifier = modifier
            .fillMaxSize()
            .launcherGestures(
                onPageUp = {
                    // Vertical gesture: previous page
                    when (currentView) {
                        LauncherView.HOME -> {
                            homeCurrentPage = max(homeCurrentPage - 1, 0)
                        }
                        LauncherView.ALL_APPS -> {
                            allAppsCurrentPage = max(allAppsCurrentPage - 1, 0)
                        }
                    }
                },
                onPageDown = {
                    // Vertical gesture: next page
                    when (currentView) {
                        LauncherView.HOME -> {
                            homeCurrentPage = min(homeCurrentPage + 1, maxHomePages)
                        }
                        LauncherView.ALL_APPS -> {
                            allAppsCurrentPage = min(allAppsCurrentPage + 1, maxAllAppsPages)
                        }
                    }
                },
                onNavigateLeft = {
                    currentView = LauncherView.ALL_APPS
                },
                onNavigateRight = {
                    currentView = LauncherView.HOME
                }
            )
    ) {
        // === View Rendering ===
        when (currentView) {
            LauncherView.HOME -> {
                // TODO: Replace with proper HomeView component when implemented
                ScrollableAppList(
                    apps = homeApps,
                    currentPage = homeCurrentPage,
                    onAppClick = { app -> 
                        app.launch(context)
                    },
                    onAppLongPress = { app ->
                        // TODO: Show home context menu (App Info, Remove from Home)
                    }
                )
            }
            LauncherView.ALL_APPS -> {
                // TODO: Replace with proper AllAppsView component when implemented
                // For now, just show ScrollableAppList (search will be added in AllAppsView)
                ScrollableAppList(
                    apps = filteredApps,
                    currentPage = allAppsCurrentPage,
                    onAppClick = { app -> 
                        app.launch(context)
                    },
                    onAppLongPress = { app ->
                        // TODO: Show all apps context menu (App Info, Delete, Add to Home)
                    }
                )
            }
        }
    }
}
