package com.example.pointal.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pointal.data.AppInfo
import com.example.pointal.data.getAllLaunchableApps // Assuming this is accessible
import com.example.pointal.ui.theme.Dimensions // Assuming Dimensions is accessible
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AllAppsViewModel(
    private val applicationContext: Context // Use application context
) : ViewModel() {

    private val _rawAllApps = MutableStateFlow<List<AppInfo>>(emptyList()) // Original full list

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Debounced query for internal use, triggers page reset and filtering
    private val debouncedQuery: StateFlow<String> = _searchQuery
        .debounce(Dimensions.SearchDebounceMillis)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    val filteredApps: StateFlow<List<AppInfo>> =
        combine(_rawAllApps, debouncedQuery) { apps, query ->
            if (query.isEmpty()) {
                apps
            } else {
                apps.filter { it.appName.contains(query, ignoreCase = true) }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _allAppsCurrentPage = MutableStateFlow(0)
    val allAppsCurrentPage: StateFlow<Int> = _allAppsCurrentPage.asStateFlow()

    val maxAllAppsPages: StateFlow<Int> = filteredApps.map { apps ->
        if (apps.isEmpty()) 0
        else (apps.size - 1) / Dimensions.ItemsPerPage
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    init {
        refreshAllApps() // Initial load

        // Observe debouncedQuery to reset page
        debouncedQuery.onEach {
            _allAppsCurrentPage.value = 0 // Reset page when debounced query changes
        }.launchIn(viewModelScope)
    }

    fun refreshAllApps() {
        viewModelScope.launch {
            _rawAllApps.value = getAllLaunchableApps(applicationContext)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun setAllAppsPage(page: Int) {
        _allAppsCurrentPage.value = page.coerceIn(0, maxAllAppsPages.value)
    }
}

