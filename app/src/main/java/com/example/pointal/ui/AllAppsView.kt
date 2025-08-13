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
    maxPages: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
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
            onAppLongPress = onAppLongPress,
            modifier = Modifier.weight(1f)
        )
        
        // Pagination indicator - only show if more than 1 page
        if (maxPages > 0) {
            Text(
                text = "${currentPage + 1} / ${maxPages + 1}",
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

// Preview composables for testing
@Preview(showBackground = true)
@Composable
fun AllAppsViewPreview() {
    val userHandle = Process.myUserHandle()
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null, userHandle),
        AppInfo("com.example.app2", "Chrome", null, userHandle),
        AppInfo("com.example.app3", "Gmail", null, userHandle),
        AppInfo("com.example.app4", "WhatsApp", null, userHandle),
        AppInfo("com.example.app5", "Spotify", null, userHandle),
        AppInfo("com.example.app6", "Instagram", null, userHandle)
    )
    
    AllAppsView(
        apps = sampleApps,
        currentPage = 0,
        maxPages = 2,
        searchQuery = "",
        onSearchQueryChange = { /* Preview - no action */ },
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun AllAppsViewWithSearchPreview() {
    val userHandle = Process.myUserHandle()
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null, userHandle),
        AppInfo("com.example.app2", "Chrome", null, userHandle),
        AppInfo("com.example.app3", "Gmail", null, userHandle)
    )
    
    AllAppsView(
        apps = sampleApps,
        currentPage = 0,
        maxPages = 1,
        searchQuery = "calc",
        onSearchQueryChange = { /* Preview - no action */ },
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}
