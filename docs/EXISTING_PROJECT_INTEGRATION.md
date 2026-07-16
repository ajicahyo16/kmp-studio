# Integrating KMP UI Studio into an existing project

UI Studio is split into a reusable Desktop engine and a project-owned launcher. Production Android/iOS code does not depend on the engine.

## 1. Copy and include the modules

Copy `ui-studio-core` and `ui-studio-app`, then add:

```kotlin
include(":ui-studio-core")
include(":ui-studio-app")
```

In `ui-studio-app/build.gradle.kts`, replace `:composeApp` when the shared UI module has another name:

```kotlin
implementation(project(":ui-studio-core"))
implementation(project(":composeApp"))
```

## 2. Create deterministic preview states

```kotlin
val states = listOf(
    studioState("default", "Default", ProfileUiState(username = "darlin")),
    studioState("loading", "Loading", ProfileUiState(isLoading = true)),
)
```

## 3. Register project screens

```kotlin
val registry = StudioRegistry(
    listOf(
        studioScreen("profile", "Profile", states, category = "Account") { state ->
            ProfileScreen(state = state, onAction = ::emitEvent)
        },
    ),
)
```

Use the stable imports from `studio.core.api`. IDs must be unique and every preview requires at least one state.

## 4. Adapt project CompositionLocals

`ProjectPreviewHost` receives `StudioPreviewEnvironment` and maps viewport, safe-area insets, animation, runtime simulation, scenario action, and color scheme into the project's own CompositionLocals. Projects without custom locals can use the default host.

## 5. Launch

```kotlin
UiStudioApp(registry = registry, previewHost = ProjectPreviewHost)
```

Run:

```bash
./gradlew :ui-studio-app:run
```

The example registry, preview data, and sandbox registrations live only in `ui-studio-app` and are safe to replace. `ui-studio-core` must never depend on the shared application module.
