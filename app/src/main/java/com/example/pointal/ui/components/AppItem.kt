package com.example.pointal.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.drawable.toBitmap
import android.os.Process
import com.example.pointal.data.AppInfo
import com.example.pointal.ui.theme.Dimensions

/**
 * Basic app item component for displaying apps in the launcher
 * Neo-brutalist design: sharp corners, pure black/white contrast
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppItem(
    appInfo: AppInfo,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensions.AppItemHeight)
            .background(Color.White)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(Dimensions.AppItemPadding)
            .semantics {
                contentDescription = "Launch ${appInfo.appName}"
            },
        horizontalArrangement = Arrangement.spacedBy(Dimensions.IconTextGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Icon
        if (appInfo.icon != null) {
            Image(
                bitmap = appInfo.icon.toBitmap(
                    width = Dimensions.AppIconSize.value.toInt(),
                    height = Dimensions.AppIconSize.value.toInt()
                ).asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(Dimensions.AppIconSize)
            )
        } else {
            // Fallback: white square (e-ink friendly, maintains layout spacing)
            Box(
                modifier = Modifier.size(Dimensions.AppIconSize)
            )
        }
        
        // App Name
        Text(
            text = appInfo.appName,
            fontSize = Dimensions.AppTextSize,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppItemPreview() {
    val sampleApp = AppInfo(
        packageName = "com.example.calculator",
        appName = "Calculator",
        icon = null, // Will show fallback black square
        userHandle = Process.myUserHandle()
    )
    
    AppItem(
        appInfo = sampleApp,
        onClick = { /* Preview - no action */ },
        onLongPress = { /* Preview - no action */ }
    )
}

@Preview(showBackground = true)
@Composable
fun AppItemLongNamePreview() {
    val sampleApp = AppInfo(
        packageName = "com.example.verylongname",
        appName = "Very Long Application Name That Should Be Truncated",
        icon = null,
        userHandle = Process.myUserHandle()
    )
    
    AppItem(
        appInfo = sampleApp,
        onClick = { /* Preview - no action */ },
        onLongPress = { /* Preview - no action */ }
    )
}
