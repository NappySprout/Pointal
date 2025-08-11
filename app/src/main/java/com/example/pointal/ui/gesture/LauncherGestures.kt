package com.example.pointal.ui.gesture

import android.util.Log
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.example.pointal.ui.theme.Dimensions
import kotlin.math.abs

/**
 * Custom gesture modifier for launcher navigation and pagination
 * Implements vertical-first priority system:
 * - Vertical gestures (>GestureThreshold) = pagination (priority #1)
 * - Horizontal gestures (>GestureThreshold) = navigation (priority #2)
 */
fun Modifier.launcherGestures(
    onPageUp: () -> Unit,
    onPageDown: () -> Unit,
    onNavigateLeft: () -> Unit,   // AllApps → Home  
    onNavigateRight: () -> Unit   // Home → AllApps
): Modifier = this.pointerInput(Unit) {
    var totalDragX = 0f
    var totalDragY = 0f
    var gestureTriggered = false
    
    detectDragGestures(
        onDragStart = {
            Log.d("LauncherGestures", "Drag started - resetting accumulation")
            totalDragX = 0f
            totalDragY = 0f
            gestureTriggered = false
        },
        onDragEnd = {
            Log.d("LauncherGestures", "Drag ended - totalX=$totalDragX, totalY=$totalDragY, triggered=$gestureTriggered")
        }
    ) { _, dragAmount ->
        if (!gestureTriggered) {
            // Accumulate total drag distance
            totalDragX += dragAmount.x
            totalDragY += dragAmount.y
            
            val threshold = Dimensions.GestureThreshold.toPx()
            Log.d("LauncherGestures", "Accumulating: totalX=$totalDragX, totalY=$totalDragY, threshold=$threshold")
            
            when {
                // Vertical-first priority: pagination within current view
                abs(totalDragY) > threshold -> {
                    gestureTriggered = true
                    if (totalDragY > 0) {
                        Log.d("LauncherGestures", "VERTICAL: Page Down triggered (one-time)")
                        onPageDown()  // Swipe down = next page
                    } else {
                        Log.d("LauncherGestures", "VERTICAL: Page Up triggered (one-time)")
                        onPageUp()    // Swipe up = previous page
                    }
                }
                // Horizontal navigation: switch between views
                abs(totalDragX) > threshold -> {
                    gestureTriggered = true
                    if (totalDragX > 0) {
                        Log.d("LauncherGestures", "HORIZONTAL: Navigate Left triggered (one-time) (AllApps → Home)")
                        onNavigateLeft()   // Swipe left = AllApps → Home
                    } else {
                        Log.d("LauncherGestures", "HORIZONTAL: Navigate Right triggered (one-time) (Home → AllApps)")
                        onNavigateRight()  // Swipe right = Home → AllApps
                    }
                }
            }
        }
    }
}
