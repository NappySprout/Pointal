# Pointal Launcher: Gemini Development Guide

## 1. Project Overview

**Pointal** is a minimal, neo-brutalist Android launcher designed for simplicity and performance, with a focus on an e-ink friendly, high-contrast aesthetic. It provides a streamlined user experience with two primary views:

*   **Home View**: A persistent, user-curated list of favorite apps.
*   **All Apps View**: A searchable, alphabetical list of all installed applications.

The entire user interface is built with Jetpack Compose and follows a strict "no animations, no Material UI" policy. Navigation is handled entirely through swipe gestures for pagination and view switching.

### Core Technologies

*   **Language**: Kotlin
*   **UI**: Jetpack Compose
*   **Database**: Room for storing home screen app layout
*   **Build Tool**: Gradle
*   **Architecture**:
    *   **MVVM-like pattern**: A central `LauncherMasterView` manages all application state (current view, pagination, search queries, context menus).
    *   **Repository Pattern**: A `HomeAppRepository` abstracts data operations and separates database logic from the UI.
    *   **Stateless UI Components**: Composables like `HomeView`, `AllAppsView`, and `ScrollableAppList` are designed to be stateless, receiving all data and callbacks from the `LauncherMasterView`.

### Key Features

*   **Gesture-based Navigation**: Swipe vertically to paginate through app lists (6 items per page) and horizontally to switch between Home and All Apps views.
*   **Persistent Home Screen**: Add and remove apps from the home screen via a long-press context menu. The layout is stored in a Room database.
*   **Debounced App Search**: The All Apps view includes a search bar with a 300ms debounce to ensure smooth filtering without performance hits during typing.
*   **Context Menus**: Long-pressing an app reveals a context menu with actions like "App Info," "Add/Remove from Home," and "Uninstall."
*   **Icon Pack Support (Planned)**: The project includes a detailed design for implementing ADW-compatible icon pack support, which will allow users to customize app icons dynamically.

## 2. Building and Running

### Prerequisites

*   Android Studio (latest stable version recommended)
*   Android SDK 34+

### Build and Install

1.  **Clone the repository.**
2.  **Open the project** in Android Studio.
3.  **Sync Gradle** files.
4.  **Run the app** on an emulator or a physical device with Android 14 (API 34) or higher.

Use the standard Gradle wrapper to build from the command line:

```bash
# Build a debug APK
./gradlew assembleDebug

# Install the debug APK on a connected device
./gradlew installDebug
```

### Running Tests

The project is set up for unit tests, though none are currently implemented. To run tests, use:

```bash
./gradlew testDebugUnitTest
```

## 3. Development Conventions

### Code Style

*   **Kotlin Standard**: Follows the official Kotlin coding conventions.
*   **Stateless Composables**: UI components should be stateless. All state should be hoisted to and managed by the `LauncherMasterView`.
*   **Neo-Brutalist Design**: Adhere to the established aesthetic:
    *   Pure `Color.White` backgrounds and `Color.Black` text.
    *   No animations, shadows, or gradients.
    *   Sharp, rectangular edges.
    *   Use constants from `Dimensions.kt` for consistent sizing and spacing.
*   **E-ink Optimization**: UI changes should be minimal to reduce screen refreshes. High-contrast elements are required.

### State Management

*   All primary UI state (e.g., `currentView`, `homeCurrentPage`, `searchQuery`, `contextMenuVisible`) is managed directly within `LauncherMasterView` using `remember` and `mutableStateOf`.
*   `LaunchedEffect` is used for data loading, debouncing search queries, and reacting to state changes (like resetting pagination when a search query is updated).
*   A `refreshTrigger` state is used with a `DefaultLifecycleObserver` to reload the app list when the app resumes.

### Data Flow

1.  **Data Source**: `HomeAppRepository` interacts with the Room database (`AppDatabase`) and the `PackageManager`.
2.  **State Holder**: `LauncherMasterView` loads data from the repository into its state variables (`homeApps`, `allApps`).
3.  **UI Components**: `HomeView` and `AllAppsView` receive filtered and paginated data as parameters from `LauncherMasterView` and render it using `ScrollableAppList` and `AppItem`.
4.  **User Actions**: UI events (clicks, long-presses, gestures) are passed up as callbacks (e.g., `onAppClick`, `onNavigateLeft`) to `LauncherMasterView`, which updates its state accordingly, triggering a recomposition.

### Contribution Guidelines

*   **Follow the Task List**: The `TASK_LIST.md` provides a detailed breakdown of completed and planned work. Use it as a reference for the project's architecture and history.
*   **Implement New Features Following Existing Patterns**: New features should follow the established architecture (stateless UI, centralized state management, repository pattern).
*   **Update Documentation**: For significant changes, update this `GEMINI.md` file to reflect the new architecture or conventions.
