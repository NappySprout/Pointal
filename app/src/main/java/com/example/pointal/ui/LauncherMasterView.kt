package com.example.pointal.ui

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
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
import com.example.pointal.ui.AllAppsView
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
    
    var currentView by remember { mutableStateOf(LauncherView.ALL_APPS) }
    
    // === Pagination States (preserved per view) ===
    var homeCurrentPage by remember { mutableStateOf(0) }
    var allAppsCurrentPage by remember { mutableStateOf(0) }
    
    // === Search State ===
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    
    // === App Data States (refreshable) ===
    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var homeApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    
    // === Derived States ===
    // Filter apps based on debounced search query
    val filteredApps by remember {
        derivedStateOf {
            if (debouncedQuery.isEmpty()) allApps 
            else allApps.filter { it.appName.contains(debouncedQuery, ignoreCase = true) }
        }
    }
    
    // Calculate pagination bounds
    val maxHomePages by remember {
        derivedStateOf {
            if (homeApps.isEmpty()) 0 
            else (homeApps.size - 1) / Dimensions.ItemsPerPage
        }
    }
    val maxAllAppsPages by remember {
        derivedStateOf {
            if (filteredApps.isEmpty()) 0 
            else (filteredApps.size - 1) / Dimensions.ItemsPerPage
        }
    }
    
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
    
    // === Search Debounce Logic ===
    LaunchedEffect(searchQuery) {
        delay(Dimensions.SearchDebounceMillis) // 0.3-second debounce
        debouncedQuery = searchQuery
    }
    
    // === Search Reset Logic ===
    LaunchedEffect(debouncedQuery) {
        allAppsCurrentPage = 0
    }
    
    // === Main Gesture Container ===
    Box(
        modifier = modifier
            .fillMaxSize()
            .launcherGestures(
                onPageUp = {
                    Log.d("LauncherMasterView", "onPageUp callback triggered, currentView=$currentView")
                    // Vertical gesture: previous page
                    when (currentView) {
                        LauncherView.HOME -> {
                            val oldPage = homeCurrentPage
                            homeCurrentPage = max(homeCurrentPage - 1, 0)
                            Log.d("LauncherMasterView", "HOME: Page changed from $oldPage to $homeCurrentPage")
                        }
                        LauncherView.ALL_APPS -> {
                            val oldPage = allAppsCurrentPage
                            allAppsCurrentPage = max(allAppsCurrentPage - 1, 0)
                            Log.d("LauncherMasterView", "ALL_APPS: Page changed from $oldPage to $allAppsCurrentPage")
                        }
                    }
                },
                onPageDown = {
                    Log.d("LauncherMasterView", "onPageDown callback triggered, currentView=$currentView")
                    // Vertical gesture: next page
                    when (currentView) {
                        LauncherView.HOME -> {
                            val oldPage = homeCurrentPage
                            homeCurrentPage = min(homeCurrentPage + 1, maxHomePages)
                            Log.d("LauncherMasterView", "HOME: Page changed from $oldPage to $homeCurrentPage (maxPages=$maxHomePages)")
                        }
                        LauncherView.ALL_APPS -> {
                            val oldPage = allAppsCurrentPage
                            allAppsCurrentPage = min(allAppsCurrentPage + 1, maxAllAppsPages)
                            Log.d("LauncherMasterView", "ALL_APPS: Page changed from $oldPage to $allAppsCurrentPage (maxPages=$maxAllAppsPages)")
                        }
                    }
                },
                onNavigateLeft = {
                    Log.d("LauncherMasterView", "onNavigateLeft callback triggered, changing to HOME")
                    currentView = LauncherView.HOME
                },
                onNavigateRight = {
                    Log.d("LauncherMasterView", "onNavigateRight callback triggered, changing to ALL_APPS")
                    currentView = LauncherView.ALL_APPS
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
                AllAppsView(
                    apps = filteredApps,
                    currentPage = allAppsCurrentPage,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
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
