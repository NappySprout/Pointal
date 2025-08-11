# Pointal Launcher - Development Task List

## Overview
Super minimal Android launcher with only HomeView and AllAppsView. Each view shows 6 apps in vertical list with custom scrolling (no animations). Swipe gestures for navigation.

---

## Phase 1: Foundation Setup

### ✅ Task 1.1: Dependencies Setup
- [x] Add Room database dependencies to `gradle/libs.versions.toml`
- [x] Add navigation-compose and lifecycle-viewmodel dependencies  
- [x] Update `app/build.gradle.kts` with new dependencies
- [x] Add kotlin-kapt plugin
- **Verification**: Project builds successfully

### ✅ Task 1.2: Permissions Setup
- [x] Add launcher permissions to `AndroidManifest.xml`
- [x] Add query permissions for installed packages
- [x] Set app as launcher/home app
- **Verification**: App can be installed and set as default launcher

---

## Phase 2: Data Layer

### ✅ Task 2.1: Create Data Models
- [x] Create `AppInfo` data class for representing installed apps
- [x] Create `HomeAppEntity` Room entity for home screen apps
- **Verification**: Data classes compile without errors

#### Task 2.1.1: AppInfo Data Class Design
- [x] Define core fields: packageName, appName, icon, launchIntent, isSystemApp
- [x] Implement data class with proper equals/hashCode
- [x] Add extension functions: launch(), openAppInfo(), uninstall()
- [x] Implement Comparable interface for alphabetical sorting
- [x] Add proper null safety for optional fields
- **Verification**: AppInfo compiles and supports all required operations

#### Task 2.1.2: HomeAppEntity Room Entity Design
- [x] Define entity with composite primary key (packageName + position)
- [x] Add fields: packageName, position, addedTimestamp
- [x] Configure Room annotations (@Entity, @PrimaryKey)
- [x] Ensure position is 0-based integer for ordering
- **Verification**: Room entity generates without build errors

### ✅ Task 2.2: Database Setup
- [x] Create `HomeAppDao` with CRUD operations
- [x] Create `AppDatabase` Room database
- [x] Add database singleton pattern
- **Verification**: Database initializes without crashes

#### Task 2.2.1: HomeAppDao Implementation
- [x] Create interface with @Dao annotation
- [x] Implement getAllHomeApps() query ordered by position
- [x] Implement getHomeApp(packageName) for single app lookup
- [x] Implement addHomeApp() with conflict resolution
- [x] Implement removeHomeApp() and removeHomeAppByPackage()
- [x] Add decrementPositionsAfter() for position management
- [x] Add getMaxPosition() and getHomeAppCount() utility queries
- **Verification**: All DAO methods compile and return correct types

#### Task 2.2.2: AppDatabase Room Setup
- [x] Create abstract class extending RoomDatabase
- [x] Add @Database annotation with entities and version
- [x] Define abstract homeAppDao() method
- [x] Implement database singleton with proper synchronization
- [x] Add fallbackToDestructiveMigration for development
- **Verification**: Database builds and initializes without crashes

### ✅ Task 2.3: App Discovery Function
- [x] Create `getAllLaunchableApps()` function to fetch launchable apps
- [x] Use `queryIntentActivities()` for efficient app discovery
- [x] Add sorting by app name (alphabetical, case-insensitive)
- [x] Direct filtering via ACTION_MAIN + CATEGORY_LAUNCHER
- **Verification**: Can retrieve and display list of launchable apps

#### Task 2.3.1: Function Design & Implementation
- [x] Create simple suspend function with Context parameter
- [x] Use `queryIntentActivities()` instead of `getInstalledPackages()`
- [x] Direct `AppInfo` creation from `ResolveInfo` objects
- [x] Execute on background thread with `withContext(Dispatchers.IO)`
- **Verification**: Function compiles and executes efficiently

#### Task 2.3.2: Optimized PackageManager Integration
- [x] Use proper launcher intent query (ACTION_MAIN + CATEGORY_LAUNCHER)
- [x] Direct data extraction from ResolveInfo (no extra PackageManager calls)
- [x] Simplified app creation without unnecessary abstractions
- [x] Trust Android API contracts (no defensive programming)
- **Verification**: Efficient querying with minimal API calls

#### Task 2.3.3: Simplified Logic
- [x] Remove complex filtering - rely on Android's intent system
- [x] No system app detection needed (intent-based filtering)
- [x] No whitelist management required
- [x] Clean, trust-based approach
- **Verification**: All returned apps are guaranteed launchable

#### Task 2.3.4: Clean Implementation
- [x] Inline alphabetical sorting (case-insensitive)
- [x] No caching at service level (belongs in ViewModel)
- [x] Stateless function design
- [x] No unnecessary abstractions or interfaces
- **Verification**: Simple, efficient, and maintainable code

---

## Phase 3: Core Components

### ✅ Task 3.1: Basic App Item Component
- [ ] Create `AppItem` composable with icon and name
- [ ] Use minimal styling (no Material UI, plain text)
- [ ] Icon on left, name on right layout
- **Verification**: Single app displays correctly

### ✅ Task 3.2: Custom Scrolling Logic
- [ ] Create `ScrollableAppList` component
- [ ] Implement 6-items-at-a-time display logic
- [ ] Add swipe up/down for pagination (no scroll animation)
- [ ] Handle edge cases (less than 6 items, end of list)
- **Verification**: Can navigate through app list 6 items at a time

### ✅ Task 3.3: App Launch Functionality
- [ ] Implement app launching on tap
- [ ] Add error handling for failed launches
- [ ] Add intent resolution
- **Verification**: Tapping an app launches it successfully

---

## Phase 4: Home Screen

### ✅ Task 4.1: Basic Home View
- [ ] Create `HomeView` composable
- [ ] Display home apps using `ScrollableAppList`
- [ ] Show empty state when no apps added
- [ ] Apply minimal styling
- **Verification**: Empty home screen displays correctly

### ✅ Task 4.2: Home App Management
- [ ] Implement add app to home functionality
- [ ] Implement remove app from home functionality
- [ ] Handle position management (decrement after removal)
- [ ] Limit to reasonable number of home apps
- **Verification**: Can add/remove apps, positions update correctly

### ✅ Task 4.3: Home Navigation Gestures
- [ ] Add swipe left gesture to go to AllApps
- [ ] Implement gesture detection
- **Verification**: Swipe left navigates to AllApps view

---

## Phase 5: All Apps Screen

### ✅ Task 5.1: Basic All Apps View
- [ ] Create `AllAppsView` composable
- [ ] Display all installed apps using `ScrollableAppList`
- [ ] Apply alphabetical sorting
- **Verification**: All apps display in alphabetical order

### ✅ Task 5.2: Minimal Search Bar
- [ ] Create simple search input (plain box, no icons/placeholders)
- [ ] Implement 2-second debounce for filtering
- [ ] Filter apps by name (case-insensitive)
- [ ] Handle empty search results
- **Verification**: Search filters apps after 2-second delay

### ✅ Task 5.3: AllApps Navigation Gestures
- [ ] Add swipe right gesture to go to Home
- [ ] Implement gesture detection
- **Verification**: Swipe right navigates back to Home

---

## Phase 6: Context Menus

### ✅ Task 6.1: Long Press Detection
- [ ] Implement long-press gesture detection
- [ ] Create reusable context menu component
- [ ] Add simple popup/dialog for options
- **Verification**: Long press is detected and shows placeholder menu

### ✅ Task 6.2: Home Context Menu
- [ ] Add "App Info" and "Remove from Home" options
- [ ] Implement app info intent (Android settings)
- [ ] Implement remove from home functionality
- **Verification**: Context menu works on home screen

### ✅ Task 6.3: AllApps Context Menu  
- [ ] Add "App Info", "Delete", and "Add to Home" options
- [ ] Implement app uninstall intent
- [ ] Implement add to home functionality
- [ ] Check if app already in home (disable option)
- **Verification**: Context menu works on all apps screen

---

## Phase 7: Navigation & Integration

### ✅ Task 7.1: Navigation Setup
- [ ] Create navigation between HomeView and AllAppsView
- [ ] Handle back button behavior (exit app from home)
- [ ] Set up proper navigation state management
- **Verification**: Navigation works smoothly between views

### ✅ Task 7.2: Repository Pattern
- [ ] Create repository to manage data operations
- [ ] Integrate Room database with UI
- [ ] Add proper coroutine scoping
- [ ] Handle database operations on background thread
- **Verification**: Data persists between app restarts

---

## Phase 8: Final Polish

### ✅ Task 8.1: Edge Cases
- [ ] Handle app uninstallation (remove from home if needed)
- [ ] Handle empty search results gracefully
- [ ] Handle database migration if needed
- [ ] Handle orientation changes
- [ ] Add proper error handling throughout
- **Verification**: App handles edge cases gracefully

### ✅ Task 8.2: Performance & Testing
- [ ] Test with large number of apps (100+)
- [ ] Verify memory usage is reasonable
- [ ] Test gesture responsiveness
- [ ] Test on different screen sizes
- [ ] Verify launcher behavior (home button, etc.)
- **Verification**: App performs well with many installed apps

---

## Key Technical Requirements

### Scrolling Behavior
- No scroll animations - instant pagination
- Always show exactly 6 items (or less if at end)
- Swipe up = next 6 items
- Swipe down = previous 6 items

### Styling Requirements
- No Material UI components
- No animations anywhere
- Minimal design - just icons and text
- Icon on left, app name on right
- Plain search box (no decorations)

### Data Management
- SQLite/Room for home apps storage
- Primary key: packageName + position
- Auto-decrement positions on removal
- Alphabetical sorting for all apps

### Navigation
- Home ↔ AllApps via swipe gestures
- Back button exits app when on Home
- No navigation animations

---

## Verification Checkpoints

After each phase, the app should be:
1. **Buildable** - No compilation errors
2. **Runnable** - App launches without crashes  
3. **Testable** - Specific functionality works as expected
4. **Verifiable** - Can manually test the implemented features

Each task completion should result in a working increment that can be tested independently.
