package com.example.pointal.data

import android.content.Context
import android.os.UserManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository for managing home screen apps
 * Handles all database operations and business logic for home app management
 */
class HomeAppRepository(
    private val dao: HomeAppDao,
) {
    /**
     * Get all home apps as AppInfo objects (UI-ready)
     * Filters out uninstalled apps automatically
     */
    suspend fun getHomeAppsAsAppInfo(context: Context): List<AppInfo> =
        withContext(Dispatchers.IO) {
            val homeEntities = dao.getAllHomeApps()
            val packageManager = context.packageManager
            val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager

            // Convert to AppInfo and filter out uninstalled apps
            homeEntities.mapNotNull { entity ->
                try {
                    val appInfo = packageManager.getApplicationInfo(entity.packageName, 0)
                    val appName = packageManager.getApplicationLabel(appInfo).toString()
                    val icon = packageManager.getApplicationIcon(appInfo)
                    val userHandle = userManager.getUserForSerialNumber(entity.userSerialNumber)

                    AppInfo(
                        packageName = entity.packageName,
                        appName = appName,
                        icon = icon,
                        userHandle = userHandle,
                    )
                } catch (e: Exception) {
                    // App was uninstalled - skip it
                    null
                }
            }
        }

    /**
     * Add an app to home screen
     * Database unique constraint on (packageName, userSerialNumber) prevents duplicates
     * @param packageName The package name of the app to add
     * @param userSerialNumber The user profile serial number
     * @return true if successful, false if already exists or error
     */
    suspend fun addAppToHome(
        packageName: String,
        userSerialNumber: Long,
    ): Boolean =
        withContext(Dispatchers.IO) {
            try {
                // Get next position (append to end)
                val maxPosition = dao.getMaxPosition() ?: -1
                val newPosition = maxPosition + 1

                // Create and insert new home app - let database handle duplicates!
                val homeApp =
                    HomeAppEntity(
                        packageName = packageName,
                        position = newPosition,
                        userSerialNumber = userSerialNumber,
                        addedTimestamp = System.currentTimeMillis(),
                    )

                dao.addHomeApp(homeApp) // Will throw if packageName already exists
                true
            } catch (e: Exception) {
                false // Either duplicate or other error - both are failures
            }
        }

    /**
     * Remove an app from home screen
     * @param packageName The package name of the app to remove
     * @param userSerialNumber The user profile serial number
     * @return true if successful, false if not found or error
     */
    suspend fun removeAppFromHome(
        packageName: String,
        userSerialNumber: Long,
    ): Boolean =
        withContext(Dispatchers.IO) {
            try {
                // Get the app to find its position
                val appToRemove =
                    dao.getHomeApp(packageName, userSerialNumber)
                        ?: return@withContext false // App not in home

                // Remove the app
                dao.removeHomeAppByPackage(packageName, userSerialNumber)

                // Shift all apps after this position down by 1
                dao.decrementPositionsAfter(appToRemove.position)

                true
            } catch (e: Exception) {
                false
            }
        }

    companion object {
        /**
         * Create repository instance with database
         */
        fun create(context: Context): HomeAppRepository {
            val database = AppDatabase.getDatabase(context)
            return HomeAppRepository(database.homeAppDao())
        }
    }
}
