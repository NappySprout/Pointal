package com.example.pointal.ui.gesture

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
            totalDragX = 0f
            totalDragY = 0f
            gestureTriggered = false
        },
        onDragEnd = { }
    ) { _, dragAmount ->
        if (!gestureTriggered) {
            // Accumulate total drag distance
            totalDragX += dragAmount.x
            totalDragY += dragAmount.y
            
            val threshold = Dimensions.GestureThreshold.toPx()
            
            when {
                // Vertical-first priority: pagination within current view
                abs(totalDragY) > threshold -> {
                    gestureTriggered = true
                    if (totalDragY > 0) {
                        onPageUp()    // Swipe down = previous page
                    } else {
                        onPageDown()  // Swipe up = next page
                    }
                }
                // Horizontal navigation: switch between views
                abs(totalDragX) > threshold -> {
                    gestureTriggered = true
                    if (totalDragX > 0) {
                        onNavigateLeft()   // Swipe left = AllApps → Home
                    } else {
                        onNavigateRight()  // Swipe right = Home → AllApps
                    }
                }
            }
        }
    }
}
