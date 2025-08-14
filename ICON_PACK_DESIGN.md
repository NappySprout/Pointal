# Icon Pack System - High Level Design

## Overview
Minimal icon pack system for Pointal Launcher that supports basic icon pack functionality with dynamic icon application at display time. Focuses on ADW format compatibility and clean architecture.

## Goals
- Support 80% of popular icon packs (ADW format)
- Minimal complexity and maintenance overhead
- Dynamic icon switching without app restart
- Clean separation between original and themed icons
- Fast time-to-market (2-3 days implementation)

## Architecture Overview

### Core Components

```
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│   IconPackManager   │    │     AppInfo         │    │   UI Components     │
│                     │    │                     │    │                     │
│ - detectIconPacks() │    │ - originalIcon      │    │ - AppItem           │
│ - loadIconPack()    │◄───┤ - getDisplayIcon()  │◄───┤ - ScrollableAppList │
│ - getThemedIcon()   │    │ - packageName       │    │ - AllAppsView       │
│ - setActiveIconPack │    │ - userHandle        │    │ - HomeView          │
└─────────────────────┘    └─────────────────────┘    └─────────────────────┘
           │                                                      │
           ▼                                                      ▼
┌─────────────────────┐                              ┌─────────────────────┐
│    IconPack         │                              │  LauncherMasterView │
│                     │                              │                     │
│ - packageName       │                              │ - currentIconPack   │
│ - displayName       │                              │ - refreshUI()       │
│ - appMappings       │                              │ - applyIconPack()   │
│ - getIconFor()      │                              └─────────────────────┘
└─────────────────────┘
```

## Component Specifications

### 1. IconPackManager

**Responsibilities:**
- Detect installed icon packs
- Load and parse icon pack data
- Provide themed icons on demand
- Manage active icon pack state

**Key Methods:**
```kotlin
class IconPackManager(private val context: Context) {
    
    // Detection
    fun getAvailableIconPacks(): List<IconPackInfo>
    
    // Loading
    fun loadIconPack(packageName: String): IconPack?
    
    // Icon Resolution
    fun getThemedIcon(appPackageName: String): Drawable?
    
    // State Management
    fun setActiveIconPack(iconPack: IconPack?)
    fun getActiveIconPack(): IconPack?
    
    // Persistence
    fun saveIconPackPreference(packageName: String)
    fun loadIconPackPreference(): String?
}
```

**Implementation Details:**
- Uses `PackageManager.queryIntentActivities()` for detection
- Parses `appfilter.xml` using Android's XML parser
- Caches parsed mappings in memory
- Stores user preference in SharedPreferences

### 2. IconPack Data Class

**Structure:**
```kotlin
data class IconPack(
    val packageName: String,
    val displayName: String,
    val appMappings: Map<String, String>, // packageName -> iconFileName
    val resources: Resources
) {
    fun getIconFor(appPackageName: String): Drawable? {
        val iconFileName = appMappings[appPackageName] ?: return null
        val iconId = resources.getIdentifier(iconFileName, "drawable", packageName)
        return if (iconId != 0) resources.getDrawable(iconId, null) else null
    }
}

data class IconPackInfo(
    val packageName: String,
    val displayName: String,
    val icon: Drawable?
)
```

### 3. AppInfo Enhancement

**Updated Structure:**
```kotlin
data class AppInfo(
    val packageName: String,
    val appName: String,
    val originalIcon: Drawable?, // Stored once, never changes
    val userHandle: UserHandle
) : Comparable<AppInfo> {
    
    /**
     * Returns the icon to display (themed or original)
     * Called at render time for dynamic icon switching
     */
    fun getDisplayIcon(iconPackManager: IconPackManager): Drawable? {
        return iconPackManager.getThemedIcon(packageName) ?: originalIcon
    }
    
    // Existing methods remain unchanged
    fun launch(context: Context) { ... }
    fun openAppInfo(context: Context): Boolean { ... }
    fun uninstall(context: Context): Boolean { ... }
    override fun compareTo(other: AppInfo): Int { ... }
}
```

### 4. UI Component Updates

**AppItem Component:**
```kotlin
@Composable
fun AppItem(
    appInfo: AppInfo,
    iconPackManager: IconPackManager, // New parameter
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayIcon = appInfo.getDisplayIcon(iconPackManager)
    
    // Rest of component unchanged, uses displayIcon instead of appInfo.icon
}
```

**LauncherMasterView Integration:**
```kotlin
@Composable
fun LauncherMasterView(modifier: Modifier = Modifier) {
    val iconPackManager = remember { IconPackManager(context) }
    
    // Pass iconPackManager to all UI components that display icons
    when (currentView) {
        LauncherView.HOME -> {
            HomeView(
                apps = homeApps,
                iconPackManager = iconPackManager,
                // ... other parameters
            )
        }
        LauncherView.ALL_APPS -> {
            AllAppsView(
                apps = filteredApps,
                iconPackManager = iconPackManager,
                // ... other parameters
            )
        }
    }
}
```

## Icon Pack Detection & Loading

### Detection Process

**Supported Format:**
- ADW Launcher format (most common)
- Intent filter: `org.adw.launcher.THEMES`
- Category: `android.intent.category.DEFAULT`

**Detection Implementation:**
```kotlin
fun getAvailableIconPacks(): List<IconPackInfo> {
    val intent = Intent("org.adw.launcher.THEMES")
    intent.addCategory(Intent.CATEGORY_DEFAULT)
    
    return packageManager.queryIntentActivities(intent, 0).map { resolveInfo ->
        IconPackInfo(
            packageName = resolveInfo.activityInfo.packageName,
            displayName = resolveInfo.loadLabel(packageManager).toString(),
            icon = resolveInfo.loadIcon(packageManager)
        )
    }
}
```

### AppFilter XML Parsing

**Expected Format:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <item component="ComponentInfo{com.whatsapp/com.whatsapp.HomeActivity}" drawable="whatsapp"/>
    <item component="ComponentInfo{com.spotify.music/com.spotify.music.MainActivity}" drawable="spotify"/>
    <!-- ... more mappings ... -->
</resources>
```

**Parsing Logic:**
```kotlin
fun parseAppFilter(iconPackPackage: String): Map<String, String> {
    val iconPackResources = packageManager.getResourcesForApplication(iconPackPackage)
    val appFilterId = iconPackResources.getIdentifier("appfilter", "xml", iconPackPackage)
    
    if (appFilterId == 0) return emptyMap()
    
    val parser = iconPackResources.getXml(appFilterId)
    val mappings = mutableMapOf<String, String>()
    
    while (parser.eventType != XmlPullParser.END_DOCUMENT) {
        if (parser.eventType == XmlPullParser.START_TAG && parser.name == "item") {
            val component = parser.getAttributeValue(null, "component")
            val drawable = parser.getAttributeValue(null, "drawable")
            
            if (component != null && drawable != null) {
                val packageName = extractPackageFromComponent(component)
                if (packageName != null) {
                    mappings[packageName] = drawable
                }
            }
        }
        parser.next()
    }
    
    return mappings
}

private fun extractPackageFromComponent(component: String): String? {
    // Extract package from "ComponentInfo{com.whatsapp/com.whatsapp.HomeActivity}"
    return component.substringAfter("{").substringBefore("/").takeIf { it.isNotEmpty() }
}
```

## User Interface Integration

### Icon Pack Selection

**Simple Selection UI:**
- Settings screen with dropdown/list of available icon packs
- "None" option to use original icons
- Preview showing before/after for a few sample apps

**Settings Integration:**
```kotlin
// In settings or context menu
fun showIconPackSelector() {
    val availablePacks = iconPackManager.getAvailableIconPacks()
    // Show selection dialog/screen
}

fun applyIconPack(iconPackInfo: IconPackInfo) {
    val iconPack = iconPackManager.loadIconPack(iconPackInfo.packageName)
    iconPackManager.setActiveIconPack(iconPack)
    iconPackManager.saveIconPackPreference(iconPackInfo.packageName)
    // UI automatically updates due to getDisplayIcon() calls
}
```

### Performance Considerations

**Lazy Loading:**
- Icons loaded on-demand during UI rendering
- No bulk icon replacement operations
- Memory efficient approach

**Caching Strategy:**
```kotlin
class IconPackManager {
    private val iconCache = mutableMapOf<String, Drawable?>()
    
    fun getThemedIcon(appPackageName: String): Drawable? {
        return iconCache.getOrPut(appPackageName) {
            activeIconPack?.getIconFor(appPackageName)
        }
    }
    
    fun clearCache() {
        iconCache.clear()
    }
}
```

## Implementation Phases

### Phase 1: Core Infrastructure (Day 1)
- [ ] Create `IconPackManager` class
- [ ] Implement icon pack detection
- [ ] Basic XML parsing for appfilter.xml
- [ ] Create `IconPack` data structures

### Phase 2: AppInfo Integration (Day 2)
- [ ] Update `AppInfo` with `originalIcon` field
- [ ] Implement `getDisplayIcon()` method
- [ ] Update `AppDiscovery` to store original icons
- [ ] Test icon resolution logic

### Phase 3: UI Integration (Day 3)
- [ ] Update `AppItem` to use `getDisplayIcon()`
- [ ] Pass `IconPackManager` through component hierarchy
- [ ] Add simple icon pack selection UI
- [ ] Implement persistence of user choice
- [ ] End-to-end testing

### Phase 4: Polish & Testing (Optional)
- [ ] Error handling for corrupted icon packs
- [ ] Performance optimization
- [ ] Icon pack preview functionality
- [ ] Support for additional icon pack formats

## Testing Strategy

### Manual Testing
1. **Install popular icon packs:** Arcticons, Lawnicons, LineageOS icons
2. **Test detection:** Verify icon packs appear in selection
3. **Test application:** Verify icons change when pack is applied
4. **Test persistence:** Verify selection persists across app restarts
5. **Test fallbacks:** Verify original icons show for unmapped apps

### Edge Cases
- Icon pack with malformed XML
- Icon pack with missing drawable resources
- Icon pack uninstalled while active
- Apps with missing original icons

## File Structure

```
app/src/main/java/com/example/pointal/
├── icons/
│   ├── IconPackManager.kt
│   ├── IconPack.kt
│   └── IconPackInfo.kt
├── data/
│   └── AppInfo.kt (updated)
├── ui/
│   ├── settings/
│   │   └── IconPackSettings.kt
│   └── components/
│       ├── AppItem.kt (updated)
│       └── ... (other components updated)
└── MainActivity.kt
```

## Dependencies

**No new external dependencies required** - uses only Android framework APIs:
- `PackageManager` for icon pack detection
- `XmlPullParser` for XML parsing
- `Resources` for drawable loading
- `SharedPreferences` for persistence

## Limitations & Future Enhancements

**Current Limitations:**
- Only supports ADW format
- No adaptive icon support
- No icon pack preview
- No bulk icon caching optimization

**Future Enhancements:**
- Nova Launcher format support
- Adaptive icon theming
- Icon pack creation tools
- Custom icon assignment per app
- Icon shape customization

## Success Metrics

- **Compatibility:** Works with 80%+ of popular icon packs
- **Performance:** No noticeable UI lag when switching icon packs
- **Reliability:** Graceful handling of edge cases and errors
- **User Experience:** Simple, intuitive icon pack selection

---

*This design prioritizes simplicity and maintainability while providing core icon pack functionality for Pointal Launcher.*
