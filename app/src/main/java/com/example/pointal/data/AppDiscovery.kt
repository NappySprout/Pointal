package com.example.pointal.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getAllLaunchableApps(context: Context): List<AppInfo> =
    withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager

        // Get all user profiles (personal + work) and transform to AppInfo
        userManager.userProfiles
            .flatMap { userHandle ->
                try {
                    // Get launchable activities for this profile and map to AppInfo
                    launcherApps.getActivityList(null, userHandle).map { launcherActivityInfo ->
                        AppInfo(
                            packageName = launcherActivityInfo.applicationInfo.packageName,
                            appName = launcherActivityInfo.label.toString(),
                            icon = launcherActivityInfo.getBadgedIcon(0), // Includes work badge automatically
                            userHandle = userHandle,
                        )
                    }
                } catch (e: SecurityException) {
                    // Handle case where work profile is disabled/locked
                    emptyList()
                }
            }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.appName })
    }
