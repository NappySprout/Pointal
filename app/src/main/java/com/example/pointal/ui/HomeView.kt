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
import com.example.pointal.data.AppInfo
import com.example.pointal.ui.components.ScrollableAppList
import com.example.pointal.ui.theme.Dimensions

/**
 * Home View - displays home screen apps with empty state handling
 * Neo-brutalist design: minimal, functional, no decorations
 * 
 * This is a stateless component - all state is managed by LauncherMasterView
 */
@Composable
fun HomeView(
    apps: List<AppInfo>,
    currentPage: Int,
    maxPages: Int,
    onAppClick: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) {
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
}

// Preview composables for testing
@Preview(showBackground = true)
@Composable
fun HomeViewEmptyPreview() {
    HomeView(
        apps = emptyList(),
        currentPage = 0,
        maxPages = 0,
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun HomeViewWithAppsPreview() {
    val userHandle = Process.myUserHandle()
    val sampleApps = listOf(
        AppInfo("com.example.app1", "Calculator", null, userHandle),
        AppInfo("com.example.app2", "Chrome", null, userHandle),
        AppInfo("com.example.app3", "Gmail", null, userHandle)
    )
    
    HomeView(
        apps = sampleApps,
        currentPage = 0,
        maxPages = 2,
        onAppClick = { /* Preview - no action */ },
        onAppLongPress = { /* Preview - no action */ }
    )
}
