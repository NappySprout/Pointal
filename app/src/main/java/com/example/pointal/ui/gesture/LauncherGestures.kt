package com.example.pointal.ui.gesture

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Custom gesture modifier for launcher navigation and pagination
 * Implements vertical-first priority system:
 * - Vertical gestures (>100dp) = pagination (priority #1)
 * - Horizontal gestures (>100dp) = navigation (priority #2)
 */
fun Modifier.launcherGestures(
    onPageUp: () -> Unit,
    onPageDown: () -> Unit,
    onNavigateLeft: () -> Unit,   // Home → AllApps
    onNavigateRight: () -> Unit   // AllApps → Home
): Modifier = this.pointerInput(Unit) {
    detectDragGestures { _, dragAmount ->
        when {
            // Vertical-first priority: pagination within current view
            abs(dragAmount.y) > 100.dp.toPx() -> {
                if (dragAmount.y > 0) {
                    onPageDown()  // Swipe down = next page
                } else {
                    onPageUp()    // Swipe up = previous page
                }
            }
            // Horizontal navigation: switch between views
            abs(dragAmount.x) > 100.dp.toPx() -> {
                if (dragAmount.x > 0) {
                    onNavigateLeft()   // Swipe left = Home → AllApps
                } else {
                    onNavigateRight()  // Swipe right = AllApps → Home
                }
            }
            // Small movements ignored (< 100dp threshold)
        }
    }
}
