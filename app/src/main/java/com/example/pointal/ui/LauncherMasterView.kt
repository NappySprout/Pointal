package com.example.pointal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import android.content.Context
import android.os.UserManager
import com.example.pointal.data.AppInfo
import com.example.pointal.data.getAllLaunchableApps
import com.example.pointal.data.HomeAppRepository
import com.example.pointal.ui.AllAppsView
import com.example.pointal.ui.HomeView
import com.example.pointal.ui.components.AppContextMenu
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
    
    // === Repository Instance ===
    val homeAppRepository = remember { HomeAppRepository.create(context) }
    val coroutineScope = rememberCoroutineScope()
    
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
    
    // === Context Menu State ===
    var contextMenuVisible by remember { mutableStateOf(false) }
    var contextMenuApp by remember { mutableStateOf<AppInfo?>(null) }
    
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
        homeApps = homeAppRepository.getHomeAppsAsAppInfo(context)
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
    
    // === Context Menu Helper Functions ===
    fun showContextMenu(app: AppInfo) {
        contextMenuApp = app
        contextMenuVisible = true
    }
    
    fun hideContextMenu() {
        contextMenuVisible = false
        contextMenuApp = null
    }
    
    // === Main Gesture Container ===
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.White)
            .then(
                if (!contextMenuVisible) {
                    Modifier.launcherGestures(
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
                    currentView = LauncherView.HOME
                },
                onNavigateRight = {
                    currentView = LauncherView.ALL_APPS
                }
                ) } else {
                    Modifier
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
                    onAppClick = { app -> 
                        app.launch(context)
                    },
                    onAppLongPress = { app ->
                        showContextMenu(app)
                    }
                )
            }
            LauncherView.ALL_APPS -> {
                AllAppsView(
                    apps = filteredApps,
                    currentPage = allAppsCurrentPage,
                    maxPages = maxAllAppsPages,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onAppClick = { app -> 
                        app.launch(context)
                    },
                    onAppLongPress = { app ->
                        showContextMenu(app)
                    }
                )
            }
        }
        
        // === Context Menu Overlay ===
        if (contextMenuVisible && contextMenuApp != null) {
            // Background overlay to handle tap-outside dismissal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { hideContextMenu() }
            ) {
                // Context menu positioned at bottom
                Box(
                    modifier = Modifier
                        .align(androidx.compose.ui.Alignment.BottomCenter)
                        .clickable { /* Prevent dismissal when clicking menu itself */ }
                ) {
                    AppContextMenu(
                        app = contextMenuApp!!,
                        actions = when (currentView) {
                            LauncherView.HOME -> listOf("App Info", "Remove from Home")
                            LauncherView.ALL_APPS -> listOf("App Info", "Add to Home", "Uninstall")
                        },
                        onAction = { action ->
                            when (action) {
                                "App Info" -> {
                                    contextMenuApp?.openAppInfo(context)
                                }
                                "Remove from Home" -> {
                                    contextMenuApp?.let { app ->
                                        coroutineScope.launch {
                                            val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
                                            val userSerialNumber = userManager.getSerialNumberForUser(app.userHandle)
                                            homeAppRepository.removeAppFromHome(app.packageName, userSerialNumber)
                                            // Refresh home apps
                                            homeApps = homeAppRepository.getHomeAppsAsAppInfo(context)
                                        }
                                    }
                                }
                                "Add to Home" -> {
                                    contextMenuApp?.let { app ->
                                        coroutineScope.launch {
                                            val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
                                            val userSerialNumber = userManager.getSerialNumberForUser(app.userHandle)
                                            homeAppRepository.addAppToHome(app.packageName, userSerialNumber)
                                            // Refresh home apps
                                            homeApps = homeAppRepository.getHomeAppsAsAppInfo(context)
                                        }
                                    }
                                }
                                "Uninstall" -> {
                                    contextMenuApp?.let { app ->
                                        coroutineScope.launch {
                                            // Remove from home first (safe even if not in home)
                                            val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
                                            val userSerialNumber = userManager.getSerialNumberForUser(app.userHandle)
                                            homeAppRepository.removeAppFromHome(app.packageName, userSerialNumber)
                                            // Refresh home apps
                                            homeApps = homeAppRepository.getHomeAppsAsAppInfo(context)
                                        }
                                        // Then trigger uninstall intent (immediate)
                                        app.uninstall(context)
                                    }
                                }
                            }
                            hideContextMenu()
                        }
                    )
                }
            }
        }
    }
}
