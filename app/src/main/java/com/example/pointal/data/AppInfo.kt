package com.example.pointal.data

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.UserHandle
import android.provider.Settings

data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val userHandle: UserHandle,
) : Comparable<AppInfo> {
    fun launch(context: Context) {
        // Use LauncherApps for all apps (works for both personal and work profiles)
        try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

            // Get the main launcher activity for this package
            val activities = launcherApps.getActivityList(packageName, userHandle)
            if (activities.isNotEmpty()) {
                val componentName = activities.first().componentName
                launcherApps.startMainActivity(componentName, userHandle, null, null)
            } else {
                // No activities found, fallback to regular launch
                val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            // Fallback to regular launch if LauncherApps fails
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
            context.startActivity(intent)
        }
    }

    fun openAppInfo(context: Context): Boolean =
        try {
            val intent =
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }

    fun uninstall(context: Context): Boolean =
        try {
            val intent =
                Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:$packageName")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }

    override fun compareTo(other: AppInfo): Int {
        val nameComparison = appName.lowercase().compareTo(other.appName.lowercase())
        return nameComparison
    }
}
