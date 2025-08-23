package com.example.pointal.viewmodel

import android.content.Context
import android.os.UserManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pointal.data.AppInfo
import com.example.pointal.data.HomeAppRepository
import com.example.pointal.ui.theme.Dimensions // Assuming Dimensions is accessible
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val applicationContext: Context, // Use application context
    private val homeAppRepository: HomeAppRepository
) : ViewModel() {

    private val _homeApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val homeApps: StateFlow<List<AppInfo>> = _homeApps.asStateFlow()

    private val _homeCurrentPage = MutableStateFlow(0)
    val homeCurrentPage: StateFlow<Int> = _homeCurrentPage.asStateFlow()

    val maxHomePages: StateFlow<Int> = _homeApps.map { apps ->
        if (apps.isEmpty()) 0
        else (apps.size - 1) / Dimensions.ItemsPerPage
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000), // Keep active 5s after last subscriber
        initialValue = 0
    )

    init {
        refreshHomeApps() // Initial load
    }

    fun refreshHomeApps() {
        viewModelScope.launch {
            _homeApps.value = homeAppRepository.getHomeAppsAsAppInfo(applicationContext)
        }
    }

    fun setHomePage(page: Int) {
        _homeCurrentPage.value = page.coerceIn(0, maxHomePages.value)
    }

    fun addAppToHome(appInfo: AppInfo) {
        viewModelScope.launch {
            val userManager = applicationContext.getSystemService(Context.USER_SERVICE) as UserManager
            val userSerialNumber = userManager.getSerialNumberForUser(appInfo.userHandle)
            homeAppRepository.addAppToHome(appInfo.packageName, userSerialNumber)
            refreshHomeApps() // Refresh the list
        }
    }

    fun removeAppFromHome(appInfo: AppInfo) {
        viewModelScope.launch {
            val userManager = applicationContext.getSystemService(Context.USER_SERVICE) as UserManager
            val userSerialNumber = userManager.getSerialNumberForUser(appInfo.userHandle)
            homeAppRepository.removeAppFromHome(appInfo.packageName, userSerialNumber)
            refreshHomeApps() // Refresh the list
        }
    }

    // This function can also be called before uninstalling an app
    fun ensureRemovedFromHome(appInfo: AppInfo) {
        viewModelScope.launch {
            val userManager = applicationContext.getSystemService(Context.USER_SERVICE) as UserManager
            val userSerialNumber = userManager.getSerialNumberForUser(appInfo.userHandle)
            // It's safe to call remove even if the app is not there
            homeAppRepository.removeAppFromHome(appInfo.packageName, userSerialNumber)
            refreshHomeApps() // Refresh the list
        }
    }
}
