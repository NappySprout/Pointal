package com.example.pointal.ui

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.pointal.data.AppInfo
import com.example.pointal.ui.components.ScrollableAppList
import com.example.pointal.ui.theme.Dimensions

/**
 * All Apps View - displays all installed apps with search functionality
 * Neo-brutalist design: minimal, functional, no decorations
 * 
 * This is a stateless component - all state is managed by LauncherMasterView
 */
@Composable
fun AllAppsView(
    apps: List<AppInfo>,
    currentPage: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Log.d("AllAppsView", "Rendering with ${apps.size} apps, currentPage=$currentPage, searchQuery='$searchQuery'")
    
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
            apps = apps,
            currentPage = currentPage,
            onAppClick = onAppClick,
            onAppLongPress = onAppLongPress
        )
    }
}

// Preview composables for testing
@Preview(showBackground = true)
@Composable
fun AllAppsViewPreview() {
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null),
        AppInfo("com.example.app2", "Chrome", null),
        AppInfo("com.example.app3", "Gmail", null),
        AppInfo("com.example.app4", "WhatsApp", null),
        AppInfo("com.example.app5", "Spotify", null),
        AppInfo("com.example.app6", "Instagram", null)
    )
    
    AllAppsView(
        apps = sampleApps,
        currentPage = 0,
        searchQuery = "",
        onSearchQueryChange = { /* Preview - no action */ },
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun AllAppsViewWithSearchPreview() {
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null),
        AppInfo("com.example.app2", "Chrome", null),
        AppInfo("com.example.app3", "Gmail", null)
    )
    
    AllAppsView(
        apps = sampleApps,
        currentPage = 0,
        searchQuery = "calc",
        onSearchQueryChange = { /* Preview - no action */ },
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}
