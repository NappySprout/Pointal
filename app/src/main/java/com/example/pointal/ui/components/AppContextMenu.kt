package com.example.pointal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.os.Process
import com.example.pointal.data.AppInfo
import com.example.pointal.ui.theme.Dimensions

/**
 * Context menu component for app actions
 * Neo-brutalist design: white background with top border
 * E-ink optimized: minimal pixel changes, no animations, high contrast only
 */
@Composable
fun AppContextMenu(
    app: AppInfo,
    actions: List<String>,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Top border for definition
        HorizontalDivider(
            color = Color.Black,
            thickness = 2.dp
        )
        
        // Menu content with white background
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(Dimensions.ContextMenuPadding)
        ) {
            // App name for context
            Text(
                text = app.appName,
                color = Color.Black,
                fontSize = Dimensions.AppTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimensions.ContextMenuPadding)
            )
        
        // Action buttons
        actions.forEachIndexed { index, action ->
                // Add divider before each action (except first)
                if (index > 0) {
                    HorizontalDivider(
                        color = Color.Black,
                        thickness = 1.dp
                    )
                }
            
            // Action button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimensions.ContextMenuOptionHeight)
                    .clickable { onAction(action) }
                    .padding(horizontal = Dimensions.ContextMenuPadding),
                contentAlignment = Alignment.CenterStart
            ) {
                    Text(
                        text = action,
                        color = Color.Black,
                        fontSize = Dimensions.AppTextSize
                    )
            }
        }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppContextMenuHomePreview() {
    val sampleApp = AppInfo(
        packageName = "com.example.calculator",
        appName = "Calculator",
        icon = null,
        userHandle = Process.myUserHandle()
    )
    
    AppContextMenu(
        app = sampleApp,
        actions = listOf("App Info", "Remove from Home", "Cancel"),
        onAction = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun AppContextMenuAllAppsPreview() {
    val sampleApp = AppInfo(
        packageName = "com.example.calculator",
        appName = "Calculator",
        icon = null,
        userHandle = Process.myUserHandle()
    )
    
    AppContextMenu(
        app = sampleApp,
        actions = listOf("App Info", "Add to Home", "Uninstall", "Cancel"),
        onAction = { /* Preview - no action */ }
    )
}
