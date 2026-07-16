# Integrating KMP UI Studio into an existing project

KMP UI Studio renders composables from the existing project's shared Compose module. The Studio engine receives a project-owned `StudioRegistry`, so screens do not need to be added to engine internals.

## 1. Add the modules

Copy `ui-studio` into the repository, include it from `settings.gradle.kts`, then point its desktop source set at the module containing the shared UI:

```kotlin
include(":ui-studio")
```

```kotlin
// ui-studio/build.gradle.kts
desktopMain.dependencies {
    implementation(project(":composeApp")) // replace with your shared UI module
}
```

## 2. Define deterministic preview data

Keep this data in `ui-studio`; production code remains free of preview-only fixtures.

```kotlin
object ProfilePreviewData {
    val states = listOf(
        studioState("default", "Default", ProfileUiState(username = "darlin")),
        studioState("loading", "Loading", ProfileUiState(isLoading = true)),
        studioState("error", "Error", ProfileUiState(errorMessage = "Unable to load profile")),
    )
}
```

## 3. Register screens

```kotlin
val projectRegistry = StudioRegistry(
    previews = listOf(
        studioScreen(
            id = "profile",
            name = "Profile",
            category = "Account",
            states = ProfilePreviewData.states,
        ) { state ->
            ProfileScreen(
                state = state,
                onAction = ::emitEvent,
            )
        },
    ),
)
```

`emitEvent` is available inside the render block and sends actions to Studio's event inspector. Local interactive state may use `remember(state)` just like a normal composable.

## 4. Start Studio with the project registry

```kotlin
fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "My App UI Studio") {
        UiStudioApp(registry = projectRegistry)
    }
}
```

Run `./gradlew :ui-studio:run`. Screen IDs and state IDs must be unique. Every screen requires at least one deterministic state.

