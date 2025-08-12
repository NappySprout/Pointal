package com.example.pointal.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design constants for the Pointal launcher
 * Neo-brutalist aesthetic - sharp corners, geometric precision
 */
object Dimensions {
    // App Item Component
    val AppItemHeight = 56.dp
    val AppIconSize = 32.dp
    val AppItemPadding = 16.dp
    val IconTextGap = 12.dp
    val AppTextSize = 16.sp
    
    // ScrollableAppList Component
    const val ItemsPerPage = 8
    
    // Gesture Thresholds
    val GestureThreshold = 50.dp
    
    // Search Debounce
    const val SearchDebounceMillis = 300L // 0.3 seconds
    
    // Context Menu
    val ContextMenuOptionHeight = 56.dp
    val ContextMenuPadding = 16.dp
    
    // Pagination Indicator
    val PaginationTextSize = 14.sp
    val PaginationPadding = 8.dp
}
