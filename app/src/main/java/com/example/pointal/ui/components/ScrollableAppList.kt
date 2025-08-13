package com.example.pointal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.os.Process
import com.example.pointal.data.AppInfo
import com.example.pointal.ui.theme.Dimensions

/**
 * Scrollable app list component that displays a paginated view of apps
 * Neo-brutalist design: clean, functional, no animations
 * 
 * This is a "dumb" component - parent handles all gesture detection and state management
 */
@Composable
fun ScrollableAppList(
    apps: List<AppInfo>,
    currentPage: Int,
    onAppClick: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    // Calculate the current page's apps
    val startIndex = currentPage * Dimensions.ItemsPerPage
    val currentPageApps = apps.drop(startIndex).take(Dimensions.ItemsPerPage)
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        currentPageApps.forEach { app ->
            AppItem(
                appInfo = app,
                onClick = { onAppClick(app) },
                onLongPress = { onAppLongPress(app) }
            )
        }
    }
}



// Preview composables for testing
@Preview(showBackground = true)
@Composable
fun ScrollableAppListPreview() {
    val userHandle = Process.myUserHandle()
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null, userHandle),
        AppInfo("com.example.app2", "Chrome", null, userHandle),
        AppInfo("com.example.app3", "Gmail", null, userHandle),
        AppInfo("com.example.app4", "WhatsApp", null, userHandle),
        AppInfo("com.example.app5", "Spotify", null, userHandle),
        AppInfo("com.example.app6", "Instagram", null, userHandle)
    )
    
    ScrollableAppList(
        apps = sampleApps,
        currentPage = 0,
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun ScrollableAppListSecondPagePreview() {
    val userHandle = Process.myUserHandle()
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null, userHandle),
        AppInfo("com.example.app2", "Chrome", null, userHandle),
        AppInfo("com.example.app3", "Gmail", null, userHandle),
        AppInfo("com.example.app4", "WhatsApp", null, userHandle),
        AppInfo("com.example.app5", "Spotify", null, userHandle),
        AppInfo("com.example.app6", "Instagram", null, userHandle),
        AppInfo("com.example.app7", "YouTube", null, userHandle)  // 7th app
    )
    
    ScrollableAppList(
        apps = sampleApps,
        currentPage = 1,  // Second page - should show only YouTube
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun ScrollableAppListEmptyPreview() {
    ScrollableAppList(
        apps = emptyList(),
        currentPage = 0,
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}
